package com.szkingdom.module.fileSync.service.impl;

import com.alibaba.nacos.shaded.com.google.common.util.concurrent.RateLimiter;
import com.szkingdom.module.fileSync.pojo.FileChunkInfo;
import com.szkingdom.module.fileSync.pojo.FileUploadStatus;
import com.szkingdom.module.fileSync.util.FileTransferClient;
import com.szkingdom.module.fileSync.util.FileUtils;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.io.File;
import java.io.RandomAccessFile;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;


/**
 * 分片上传服务
 * 实现大文件分片、断点续传、并行上传和带宽限流
 */
@Slf4j
@Service
public class ChunkUploadUtil {
    private static final String UPLOAD_STATUS_KEY_PREFIX = "file_sync:upload:";
    private static final String CHUNK_STATUS_KEY_PREFIX = "file_sync:chunk:";

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private FileTransferClient fileTransferClient;

    @Autowired
    @Qualifier("chunkUploadExecutor")
    private ThreadPoolTaskExecutor chunkUploadExecutor;

    @Value("${file-sync.chunk-size:5242880}") // 5MB
    private long chunkSize;

    @Value("${file-sync.chunk-threshold:20971520}") // 20MB
    private long chunkThreshold;

    @Value("${file-sync.max-retry-times:3}")
    private int maxRetryTimes;

    @Value("${file-sync.bandwidth-limit:10.0}") // MB/s
    private double bandwidthLimit;

    private final RateLimiter rateLimiter;

    public ChunkUploadUtil(@Value("${file-sync.bandwidth-limit:10.0}") double bandwidthLimit) {
        // 转换为字节/秒
        this.rateLimiter = RateLimiter.create(bandwidthLimit * 1024 * 1024);
    }
    /**
     * 上传文件（支持本地和远程源）
     */
    public long uploadFile(String sourceFilePath, String targetPath, String sourceServerUrl) throws Exception {
        if (sourceServerUrl == null || sourceServerUrl.isBlank()) {
            // 本地文件上传
            return uploadFile(new File(sourceFilePath), targetPath);
        } else {
            // 远程文件上传
            return uploadRemoteFile(sourceServerUrl, sourceFilePath, targetPath);
        }
    }

    /**
     * 远程文件分片上传
     */
    private long uploadRemoteFile(String sourceServerUrl, String sourceFilePath, String targetPath) throws Exception {
        // 获取远程文件大小
        long fileSize = fileTransferClient.getRemoteFileSize(sourceServerUrl, sourceFilePath);

        // 空文件特殊处理
        if (fileSize == 0) {
            log.debug("上传远程空文件: {} -> {}", sourceFilePath, targetPath);
            fileTransferClient.createEmptyFile(targetPath);
            return 0;
        }

        // 计算文件MD5（这里用文件路径+大小+修改时间作为唯一标识）
        long lastModified = fileTransferClient.getRemoteLastModified(sourceServerUrl, sourceFilePath);
        String fileId = FileUtils.calculateStringMd5(sourceFilePath + "_" + fileSize + "_" + lastModified);

        // 检查是否需要分片上传
        if (fileSize <= chunkThreshold) {
            // 小文件直接下载再上传
            return uploadSmallRemoteFile(sourceServerUrl, sourceFilePath, targetPath, fileId);
        }

        // 大文件分片下载+分片上传
        return uploadLargeRemoteFile(sourceServerUrl, sourceFilePath, targetPath, fileId, fileSize);
    }

    /**
     * 小远程文件直接上传
     */
    private long uploadSmallRemoteFile(String sourceServerUrl, String sourceFilePath, String targetPath, String fileId) throws Exception {
        log.debug("开始小远程文件上传: {} -> {}, 大小: {}字节",
                sourceFilePath, targetPath, fileTransferClient.getRemoteFileSize(sourceServerUrl, sourceFilePath));

        // 下载整个文件
        byte[] fileContent = fileTransferClient.downloadChunk(sourceServerUrl, sourceFilePath, 0,
                fileTransferClient.getRemoteFileSize(sourceServerUrl, sourceFilePath));
        rateLimiter.acquire(fileContent.length);

        // 上传到目标服务器
        fileTransferClient.uploadFile(fileContent, targetPath, fileId);
        return fileContent.length;
    }

    /**
     * 大远程文件分片上传
     */
    private long uploadLargeRemoteFile(String sourceServerUrl, String sourceFilePath, String targetPath, String fileId, long fileSize) throws Exception {
        log.debug("开始大远程文件分片上传: {} -> {}, 大小: {}字节",
                sourceFilePath, targetPath, fileSize);

        int totalChunks = (int) Math.ceil((double) fileSize / chunkSize);

        // 检查是否已有上传记录（断点续传）
        FileUploadStatus existingStatus = (FileUploadStatus) redisTemplate.opsForValue()
                .get(UPLOAD_STATUS_KEY_PREFIX + fileId);

        if (existingStatus != null && existingStatus.getCompletedChunks() == 0) {
            log.info("发现无效的上传记录，删除并重新开始: {}", fileId);
            redisTemplate.delete(UPLOAD_STATUS_KEY_PREFIX + fileId);
            redisTemplate.delete(CHUNK_STATUS_KEY_PREFIX + fileId + ":*");
            existingStatus = null;
        }

        if (existingStatus != null && existingStatus.getStatus() == 1) {
            log.info("发现未完成的上传任务，继续上传: {}, 已完成: {}/{} 分片",
                    fileId, existingStatus.getCompletedChunks(), totalChunks);
        } else {
            FileUploadStatus uploadStatus = FileUploadStatus.builder()
                    .fileId(fileId)
                    .sourceFilePath(sourceFilePath)
                    .targetFilePath(targetPath)
                    .fileSize(fileSize)
                    .uploadedSize(0)
                    .totalChunks(totalChunks)
                    .completedChunks(0)
                    .status(1)
                    .createTime(LocalDateTime.now())
                    .updateTime(LocalDateTime.now())
                    .build();

            redisTemplate.opsForValue().set(UPLOAD_STATUS_KEY_PREFIX + fileId, uploadStatus,
                    java.time.Duration.ofHours(24));
        }

        // 准备所有分片
        List<FileChunkInfo> chunks = new ArrayList<>();
        int uploadedChunksCount = 0;

        for (int i = 0; i < totalChunks; i++) {
            String chunkKey = CHUNK_STATUS_KEY_PREFIX + fileId + ":" + i;
            FileChunkInfo existingChunk = (FileChunkInfo) redisTemplate.opsForValue().get(chunkKey);

            if (existingChunk != null && existingChunk.getStatus() == 2) {
                boolean chunkExists = fileTransferClient.chunkExists(fileId, i);
                if (chunkExists) {
                    log.debug("分片已上传，跳过: 文件={}, 分片={}", fileId, i);
                    uploadedChunksCount++;
                    continue;
                } else {
                    log.warn("Redis标记分片已上传，但实际不存在，重新上传: 文件={}, 分片={}", fileId, i);
                    redisTemplate.delete(chunkKey);
                }
            }

            long offset = i * chunkSize;
            long currentChunkSize = Math.min(chunkSize, fileSize - offset);

            FileChunkInfo chunk = FileChunkInfo.builder()
                    .fileId(fileId)
                    .sourceFilePath(sourceFilePath)
                    .targetFilePath(targetPath)
                    .fileSize(fileSize)
                    .totalChunks(totalChunks)
                    .chunkNumber(i)
                    .chunkSize(currentChunkSize)
                    .offset(offset)
                    .status(0)
                    .retryCount(0)
                    .build();

            chunks.add(chunk);
        }

        if (uploadedChunksCount == totalChunks) {
            log.info("所有分片已上传，直接合并: {}", fileId);
            boolean mergeSuccess = fileTransferClient.mergeChunks(fileId, targetPath, fileSize, totalChunks);
            if (!mergeSuccess) {
                throw new Exception("文件合并失败");
            }
            return fileSize;
        }

        log.info("需要上传 {} 个分片，已完成 {} 个", chunks.size(), uploadedChunksCount);

        // 并行下载+上传分片
        List<CompletableFuture<Void>> futures = new ArrayList<>();

        for (FileChunkInfo chunk : chunks) {
            CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                try {
                    uploadRemoteChunkWithRetry(sourceServerUrl, chunk);
                } catch (Exception e) {
                    log.error("分片上传最终失败: 文件={}, 分片={}", fileId, chunk.getChunkNumber(), e);
                    throw new RuntimeException("分片上传失败", e);
                }
            }, chunkUploadExecutor);

            futures.add(future);
        }

        // 等待所有分片上传完成
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        log.info("所有分片上传完毕，开始同步合并文件: {}", fileId);

        // 合并文件
        boolean mergeSuccess = fileTransferClient.mergeChunks(fileId, targetPath, fileSize, totalChunks);
        if (!mergeSuccess) {
            throw new Exception("文件合并失败");
        }

        // 校验文件大小
        long mergedSize = fileTransferClient.getFileSize(targetPath);
        if (mergedSize != fileSize) {
            throw new Exception("合并后文件大小不一致: 预期=" + fileSize + ", 实际=" + mergedSize);
        }

        log.info("远程文件上传并合并成功: {} -> {}", sourceFilePath, targetPath);
        return fileSize;
    }

    /**
     * 上传远程分片，失败自动重试
     */
    private void uploadRemoteChunkWithRetry(String sourceServerUrl, FileChunkInfo chunk) throws Exception {
        while (chunk.getRetryCount() < maxRetryTimes) {
            try {
                uploadRemoteChunk(sourceServerUrl, chunk);
                chunk.setStatus(2);
                redisTemplate.opsForValue().set(CHUNK_STATUS_KEY_PREFIX + chunk.getFileId() + ":" + chunk.getChunkNumber(),
                        chunk, java.time.Duration.ofHours(24));
                updateUploadStatus(chunk.getFileId(), chunk.getChunkSize());
                return;
            } catch (Exception e) {
                chunk.setRetryCount(chunk.getRetryCount() + 1);
                log.warn("远程分片上传失败，重试 {}/{}: 文件={}, 分片={}",
                        chunk.getRetryCount(), maxRetryTimes, chunk.getFileId(), chunk.getChunkNumber(), e);
                if (chunk.getRetryCount() >= maxRetryTimes) {
                    chunk.setStatus(3);
                    redisTemplate.opsForValue().set(CHUNK_STATUS_KEY_PREFIX + chunk.getFileId() + ":" + chunk.getChunkNumber(),
                            chunk, java.time.Duration.ofHours(24));
                    throw e;
                }
                TimeUnit.SECONDS.sleep(1);
            }
        }
    }

    /**
     * 上传单个远程分片
     */
    private void uploadRemoteChunk(String sourceServerUrl, FileChunkInfo chunk) throws Exception {
        // 从源服务器下载分片
        byte[] chunkData = fileTransferClient.downloadChunk(sourceServerUrl, chunk.getSourceFilePath(),
                chunk.getOffset(), chunk.getChunkSize());

        // 计算分片MD5
        String chunkMd5 = FileUtils.calculateByteArrayMd5(chunkData);
        chunk.setChunkMd5(chunkMd5);

        // 带宽限流
        rateLimiter.acquire(chunkData.length);

        // 上传到目标服务器
        fileTransferClient.uploadChunk(chunkData, chunk.getFileId(), chunk.getChunkNumber(),
                chunk.getTotalChunks(), chunk.getChunkSize(), chunk.getOffset(), chunkMd5);
    }

    /**
     * 上传文件
     *
     * @param sourceFile 源文件
     * @param targetPath 目标路径
     * @return 传输的字节数
     */
    public long uploadFile(File sourceFile, String targetPath) throws Exception {
        long fileSize = sourceFile.length();

        // 空文件特殊处理
        if (fileSize == 0) {
            log.debug("上传空文件: {} -> {}", sourceFile.getAbsolutePath(), targetPath);
            fileTransferClient.createEmptyFile(targetPath);
            return 0;
        }

        String fileId = FileUtils.calculateFileMd5(sourceFile);

        // 检查是否需要分片上传
        if (fileSize <= chunkThreshold) {
            // 小文件直接上传
            return uploadSmallFile(sourceFile, targetPath, fileId);
        }

        // 大文件分片上传
        return uploadLargeFile(sourceFile, targetPath, fileId, fileSize);
    }

    /**
     * 小文件直接上传
     */
    private long uploadSmallFile(File sourceFile, String targetPath, String fileId) throws Exception {
        log.debug("开始小文件上传: {} -> {}, 大小: {}字节",
                sourceFile.getAbsolutePath(), targetPath, sourceFile.length());

        byte[] fileContent = java.nio.file.Files.readAllBytes(sourceFile.toPath());
        // 带宽限流
        rateLimiter.acquire(fileContent.length);

        fileTransferClient.uploadFile(fileContent, targetPath, fileId);
        return sourceFile.length();
    }

    /**
     * 大文件分片上传
     */
    private long uploadLargeFile(File sourceFile, String targetPath, String fileId, long fileSize) throws Exception {
        log.debug("开始大文件分片上传: {} -> {}, 大小: {}字节",
                sourceFile.getAbsolutePath(), targetPath, fileSize);

        int totalChunks = (int) Math.ceil((double) fileSize / chunkSize);

        // 检查是否已有上传记录（断点续传）
        FileUploadStatus existingStatus = (FileUploadStatus) redisTemplate.opsForValue()
                .get(UPLOAD_STATUS_KEY_PREFIX + fileId);

        // ==========================================
        // 修复：如果已完成分片数为0，直接删除旧状态，重新开始
        // ==========================================
        if (existingStatus != null && existingStatus.getCompletedChunks() == 0) {
            log.info("发现无效的上传记录（已完成0个分片），删除并重新开始: {}", fileId);
            redisTemplate.delete(UPLOAD_STATUS_KEY_PREFIX + fileId);
            redisTemplate.delete(CHUNK_STATUS_KEY_PREFIX + fileId + ":*");
            existingStatus = null;
        }

        // 上传中
        if (existingStatus != null && existingStatus.getStatus() == 1) {
            log.info("发现未完成的上传任务，继续上传: {}, 已完成: {}/{} 分片",
                    fileId, existingStatus.getCompletedChunks(), totalChunks);
        } else {
            // 初始化新的上传状态
            FileUploadStatus uploadStatus = FileUploadStatus.builder()
                    .fileId(fileId)
                    .sourceFilePath(sourceFile.getAbsolutePath())
                    .targetFilePath(targetPath)
                    .fileSize(fileSize)
                    .uploadedSize(0)
                    .totalChunks(totalChunks)
                    .completedChunks(0)
                    .status(1) // 上传中
                    .createTime(LocalDateTime.now())
                    .updateTime(LocalDateTime.now())
                    .build();

            redisTemplate.opsForValue().set(UPLOAD_STATUS_KEY_PREFIX + fileId, uploadStatus,
                    java.time.Duration.ofHours(24));
        }

        // 准备所有分片，跳过已上传的分片
        List<FileChunkInfo> chunks = new ArrayList<>();
        // 统计实际已上传的分片数
        int uploadedChunksCount = 0;

        for (int i = 0; i < totalChunks; i++) {
            // 检查分片是否已上传
            String chunkKey = CHUNK_STATUS_KEY_PREFIX + fileId + ":" + i;
            FileChunkInfo existingChunk = (FileChunkInfo) redisTemplate.opsForValue().get(chunkKey);
            // 已上传
            if (existingChunk != null && existingChunk.getStatus() == 2) {
                // ==========================================
                // 修复：双重校验磁盘上的分片是否真的存在
                // ==========================================
                boolean chunkExists = false;
                try {
                    chunkExists = fileTransferClient.chunkExists(fileId, i);
                } catch (Exception e) {
                    log.warn("检查分片存在性失败: 文件={}, 分片={}", fileId, i, e);
                }

                if (chunkExists) {
                    log.debug("分片已上传，跳过: 文件={}, 分片={}", fileId, i);
                    uploadedChunksCount++;
                    continue;
                } else {
                    log.warn("Redis标记分片已上传，但实际不存在，重新上传: 文件={}, 分片={}", fileId, i);
                    redisTemplate.delete(chunkKey);
                }
            }

            long offset = i * chunkSize;
            long currentChunkSize = Math.min(chunkSize, fileSize - offset);

            FileChunkInfo chunk = FileChunkInfo.builder()
                    .fileId(fileId)
                    .sourceFilePath(sourceFile.getAbsolutePath())
                    .targetFilePath(targetPath)
                    .fileSize(fileSize)
                    .totalChunks(totalChunks)
                    .chunkNumber(i)
                    .chunkSize(currentChunkSize)
                    .offset(offset)
                    .status(0) // 未上传
                    .retryCount(0)
                    .build();

            chunks.add(chunk);
        }

        // ==========================================
        // 修复：只有当实际已上传的分片数等于总分片数时，才直接合并
        // ==========================================
        if (uploadedChunksCount == totalChunks) {
            log.info("所有分片已上传，直接合并: {}", fileId);
            boolean mergeSuccess = fileTransferClient.mergeChunks(fileId, targetPath, fileSize, totalChunks);
            if (!mergeSuccess) {
                throw new Exception("文件合并失败");
            }
            return fileSize;
        }

        log.info("需要上传 {} 个分片，已完成 {} 个", chunks.size(), uploadedChunksCount);

        // 并行上传剩余分片
        List<CompletableFuture<Void>> futures = new ArrayList<>();

        for (FileChunkInfo chunk : chunks) {
            CompletableFuture<Void> future = CompletableFuture.runAsync(() -> {
                try {
                    uploadChunkWithRetry(sourceFile, chunk);
                } catch (Exception e) {
                    log.error("分片上传最终失败: 文件={}, 分片={}", fileId, chunk.getChunkNumber(), e);
                    throw new RuntimeException("分片上传失败", e);
                }
            }, chunkUploadExecutor);

            futures.add(future);
        }

        // 同步等待所有分片上传完成
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();

        log.info("所有分片上传完毕，开始同步合并文件: {}", fileId);

        // 同步调用合并接口，等待合并完成
        boolean mergeSuccess = fileTransferClient.mergeChunks(fileId, targetPath, fileSize, totalChunks);
        if (!mergeSuccess) {
            throw new Exception("文件合并失败");
        }

        // 校验合并后的文件大小
        long mergedSize = fileTransferClient.getFileSize(targetPath);
        if (mergedSize != fileSize) {
            throw new Exception("合并后文件大小不一致: 预期=" + fileSize + ", 实际=" + mergedSize);
        }

        log.info("文件上传并合并成功: {} -> {}", sourceFile.getAbsolutePath(), targetPath);
        return fileSize;
    }

    /**
     * 上传单个分片，失败自动重试
     */
    private void uploadChunkWithRetry(File sourceFile, FileChunkInfo chunk) throws Exception {
        while (chunk.getRetryCount() < maxRetryTimes) {
            try {
                uploadChunk(sourceFile, chunk);
                // 更新分片状态- 已上传
                chunk.setStatus(2);
                redisTemplate.opsForValue().set(CHUNK_STATUS_KEY_PREFIX + chunk.getFileId() + ":" + chunk.getChunkNumber(),
                        chunk, java.time.Duration.ofHours(24));

                // 更新上传状态
                updateUploadStatus(chunk.getFileId(), chunk.getChunkSize());
                return;

            } catch (Exception e) {
                chunk.setRetryCount(chunk.getRetryCount() + 1);
                log.warn("分片上传失败，重试 {}/{}: 文件={}, 分片={}",
                        chunk.getRetryCount(), maxRetryTimes, chunk.getFileId(), chunk.getChunkNumber(), e);

                if (chunk.getRetryCount() >= maxRetryTimes) {
                    // 上传失败
                    chunk.setStatus(3);
                    redisTemplate.opsForValue().set(CHUNK_STATUS_KEY_PREFIX + chunk.getFileId() + ":" + chunk.getChunkNumber(),
                            chunk, java.time.Duration.ofHours(24));
                    throw e;
                }

                // 重试前等待1秒
                TimeUnit.SECONDS.sleep(1);
            }
        }
    }

    /**
     * 上传单个分片
     */
    private void uploadChunk(File sourceFile, FileChunkInfo chunk) throws Exception {
        // 读取分片数据
        byte[] chunkData = new byte[(int) chunk.getChunkSize()];
        try (RandomAccessFile raf = new RandomAccessFile(sourceFile, "r")) {
            raf.seek(chunk.getOffset());
            raf.readFully(chunkData);
        }

        // 计算分片MD5
        String chunkMd5 = FileUtils.calculateByteArrayMd5(chunkData);
        chunk.setChunkMd5(chunkMd5);

        // 带宽限流
        rateLimiter.acquire(chunkData.length);

        // 上传分片
        fileTransferClient.uploadChunk(chunkData, chunk.getFileId(), chunk.getChunkNumber(),
                chunk.getTotalChunks(), chunk.getChunkSize(), chunk.getOffset(), chunkMd5);
    }

    /**
     * 更新上传状态
     */
    private synchronized void updateUploadStatus(String fileId, long chunkSize) {
        FileUploadStatus status = (FileUploadStatus) redisTemplate.opsForValue().get(UPLOAD_STATUS_KEY_PREFIX + fileId);
        if (status != null) {
            status.setUploadedSize(status.getUploadedSize() + chunkSize);
            status.setCompletedChunks(status.getCompletedChunks() + 1);
            status.setUpdateTime(LocalDateTime.now());
            redisTemplate.opsForValue().set(UPLOAD_STATUS_KEY_PREFIX + fileId, status,
                    java.time.Duration.ofHours(24));
        }
    }
}