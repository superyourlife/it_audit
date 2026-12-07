package com.szkingdom.module.fileSync.service.impl;

import com.szkingdom.module.fileSync.service.TargetFileService;
import com.szkingdom.module.fileSync.util.FileUtils;
import jakarta.annotation.PostConstruct;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.Duration;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * 目标服务器文件服务
 * 实现文件存储、分片管理和合并功能
 */
@Slf4j
@Service
public class TargetFileServiceImpl implements TargetFileService {
    @Value("${file-sync.chunk-storage-path:/tmp/file-chunks}")
    private String chunkStoragePath;

    @Value("${file-sync.allowed-root-paths:/data}")
    private List<String> allowedRootPaths;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;


    @PostConstruct
    public void init() {
        // 创建分片存储目录
        File chunkDir = new File(chunkStoragePath);
        if (!chunkDir.exists()) {
            chunkDir.mkdirs();
        }
    }

    /**
     * 校验路径是否在允许的根目录下
     * 防止路径遍历攻击
     */
    private void validatePath(String path) {
        if (path == null || path.isBlank()) {
            throw new IllegalArgumentException("路径不能为空");
        }

        Path normalizedPath = Paths.get(path).normalize();
        boolean allowed = false;

        for (String rootPath : allowedRootPaths) {
            Path allowedRoot = Paths.get(rootPath).normalize();
            if (normalizedPath.startsWith(allowedRoot)) {
                allowed = true;
                break;
            }
        }

        if (!allowed) {
            throw new SecurityException("非法路径访问: " + path);
        }
    }

    /**
     * 创建目录
     */
    @Override
    public void createDirectoryIfNotExists(String path) {
        // 添加路径校验
        validatePath(path);
        File dir = new File(path);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    /**
     * 检查文件是否存在
     */
    @Override
    public boolean fileExists(String path) {
        // 添加路径校验
        validatePath(path);
        return new File(path).exists();
    }

    /**
     * 获取文件最后修改时间
     */
    @Override
    public long getLastModified(String path) {
        // 添加路径校验
        validatePath(path);
        return new File(path).lastModified();
    }

    /**
     * 获取文件MD5
     */
    @Override
    public String getFileMd5(String path) throws IOException {
        // 添加路径校验
        validatePath(path);
        return FileUtils.calculateFileMd5(new File(path));
    }

    /**
     * 获取文件大小
     */
    @Override
    public long getFileSize(String path) {
        // 添加路径校验
        validatePath(path);
        return new File(path).length();
    }

    /**
     * 保存小文件
     */
    @Override
    public void saveFile(MultipartFile file, String targetPath, String fileId) throws IOException {
        // 添加路径校验
        validatePath(targetPath);
        File targetFile = new File(targetPath);
        // 创建父目录
        if (!targetFile.getParentFile().exists()) {
            targetFile.getParentFile().mkdirs();
        }
        // 保存文件
        file.transferTo(targetFile);
    }

    /**
     * 保存文件分片
     */
    @Override
    public void saveChunk(MultipartFile chunk, String fileId, int chunkNumber, String chunkMd5) throws IOException {
        // 创建文件分片目录
        File fileChunkDir = new File(chunkStoragePath + File.separator + fileId);

        // 关键：检查目录是否创建成功
        if (!fileChunkDir.exists() && !fileChunkDir.mkdirs()) {
            throw new IOException("无法创建分片目录: " + fileChunkDir.getAbsolutePath());
        }

        // 保存分片
        File chunkFile = new File(fileChunkDir, String.valueOf(chunkNumber));

        // 关键：使用 Files.copy() 代替 transferTo()
        try (InputStream inputStream = chunk.getInputStream()) {
            Files.copy(inputStream, chunkFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }

        // 校验分片MD5
        String actualMd5 = FileUtils.calculateFileMd5(chunkFile);
        if (!actualMd5.equals(chunkMd5)) {
            if (chunkFile.exists()) {
                chunkFile.delete();
            }
            throw new IOException("分片MD5校验失败: 预期=" + chunkMd5 + ", 实际=" + actualMd5);
        }

        log.debug("分片保存成功: fileId={}, chunk={}, 路径={}",
                fileId, chunkNumber, chunkFile.getAbsolutePath());
    }

    /**
     * 合并文件分片
     */
    @Override
    public boolean mergeChunks(String fileId, String targetPath, long fileSize, int totalChunks) throws IOException {
        String lockKey = "file_merge_lock:" + fileId;
        Boolean locked = redisTemplate.opsForValue().setIfAbsent(lockKey, "1", Duration.ofMinutes(10));

        if (Boolean.FALSE.equals(locked)) {
            log.warn("文件正在合并中，跳过重复合并: {}", fileId);
            return true;
        }

        File tempFile = null;
        File fileChunkDir = new File(chunkStoragePath + File.separator + fileId);

        try {
            log.info("开始合并文件分片: fileId={}, targetPath={}, totalChunks={}, expectedSize={}",
                    fileId, targetPath, totalChunks, fileSize);

            // 检查分片目录是否存在
            if (!fileChunkDir.exists() || !fileChunkDir.isDirectory()) {
                log.error("分片目录不存在: {}", fileChunkDir.getAbsolutePath());
                // 列出分片存储目录下的所有内容，方便排查
                File[] files = new File(chunkStoragePath).listFiles();
                if (files != null) {
                    log.error("分片存储目录下的内容:");
                    for (File file : files) {
                        log.error("  - {}", file.getName());
                    }
                }
                throw new IOException("文件分片目录不存在: " + fileChunkDir.getAbsolutePath());
            }

            // 检查所有分片是否存在且完整
            for (int i = 0; i < totalChunks; i++) {
                File chunkFile = new File(fileChunkDir, String.valueOf(i));
                if (!chunkFile.exists()) {
                    log.error("分片不存在: fileId={}, chunk={}, 路径={}", fileId, i, chunkFile.getAbsolutePath());
                    throw new IOException("分片不存在: fileId=" + fileId + ", chunk=" + i);
                }
                if (chunkFile.length() == 0) {
                    log.error("分片文件为空: fileId={}, chunk={}, 路径={}", fileId, i, chunkFile.getAbsolutePath());
                    throw new IOException("分片文件为空: fileId=" + fileId + ", chunk=" + i);
                }
                log.debug("分片存在: fileId={}, chunk={}, 大小={}", fileId, i, chunkFile.length());
            }

            // 创建目标文件父目录
            File targetFile = new File(targetPath);
            File parentDir = targetFile.getParentFile();
            if (!parentDir.exists() && !parentDir.mkdirs()) {
                throw new IOException("无法创建目标文件父目录: " + parentDir.getAbsolutePath());
            }

            // 先合并到临时文件
            tempFile = new File(targetPath + ".tmp." + System.currentTimeMillis());

            // 合并分片
            try (FileOutputStream fos = new FileOutputStream(tempFile);
                 BufferedOutputStream bos = new BufferedOutputStream(fos, 8192 * 1024)) {

                for (int i = 0; i < totalChunks; i++) {
                    File chunkFile = new File(fileChunkDir, String.valueOf(i));
                    Files.copy(chunkFile.toPath(), bos);
                    log.debug("合并分片完成: fileId={}, chunk={}/{}", fileId, i + 1, totalChunks);
                }

                // 强制刷新到磁盘
                bos.flush();
                fos.getFD().sync();
            }

            // 校验临时文件大小
            long mergedSize = tempFile.length();
            if (mergedSize != fileSize) {
                throw new IOException("合并后文件大小不一致: 预期=" + fileSize + ", 实际=" + mergedSize);
            }

            // 如果目标文件已存在，先备份
            if (targetFile.exists()) {
                File backupFile = new File(targetPath + ".bak." + System.currentTimeMillis());
                if (targetFile.renameTo(backupFile)) {
                    log.info("已备份原目标文件: {} -> {}", targetPath, backupFile.getAbsolutePath());
                } else {
                    log.warn("无法备份原目标文件，将直接覆盖: {}", targetPath);
                }
            }

            // 将临时文件重命名为目标文件
            if (!tempFile.renameTo(targetFile)) {
                throw new IOException("无法将临时文件重命名为目标文件: " + tempFile.getAbsolutePath() + " -> " + targetPath);
            }

            // 合并成功，删除所有分片文件和分片目录
            for (int i = 0; i < totalChunks; i++) {
                File chunkFile = new File(fileChunkDir, String.valueOf(i));
                if (chunkFile.exists() && !chunkFile.delete()) {
                    log.warn("删除分片文件失败: {}", chunkFile.getAbsolutePath());
                }
            }

            if (fileChunkDir.exists() && !fileChunkDir.delete()) {
                log.warn("删除分片目录失败: {}", fileChunkDir.getAbsolutePath());
            }

            log.info("文件合并成功: fileId={}, targetPath={}, size={}", fileId, targetPath, mergedSize);
            return true;

        } catch (Exception e) {
            log.error("文件合并失败: fileId={}, targetPath={}", fileId, targetPath, e);

            // 清理临时文件
            if (tempFile != null && tempFile.exists()) {
                if (tempFile.delete()) {
                    log.info("已清理合并失败的临时文件: {}", tempFile.getAbsolutePath());
                } else {
                    log.warn("清理临时文件失败: {}", tempFile.getAbsolutePath());
                }
            }

            throw new IOException("文件合并失败: " + e.getMessage(), e);

        } finally {
            // 释放分布式锁
            try {
                redisTemplate.delete(lockKey);
            } catch (Exception e) {
                log.warn("释放分布式锁失败: lockKey={}", lockKey, e);
            }
        }
    }

    /**
     * 删除文件或目录
     */
    @Override
    public void deleteFile(String path) throws IOException {
        // 添加路径校验
        validatePath(path);
        File file = new File(path);
        if (!file.exists()) {
            log.warn("文件或目录不存在，无需删除: {}", path);
            return;
        }

        if (file.isDirectory()) {
            log.info("开始删除目录: {}", path);
            FileUtils.deleteDirectory(file);
            log.info("目录删除成功: {}", path);
        } else {
            log.info("开始删除文件: {}", path);
            if (!file.delete()) {
                throw new IOException("无法删除文件: " + path);
            }
            log.info("文件删除成功: {}", path);
        }
    }

    /**
     * 列出所有文件
     */
    @Override
    public Set<String> listAllFiles(String rootPath) {
        // 添加路径校验
        validatePath(rootPath);
        Set<String> files = new HashSet<>();
        File rootDir = new File(rootPath);
        if (!rootDir.exists() || !rootDir.isDirectory()) {
            return files;
        }

        listFilesRecursive(rootDir, rootPath, files);
        return files;
    }

    /**
     * 递归列出文件
     */
    private void listFilesRecursive(File currentDir, String rootPath, Set<String> files) {
        File[] listFiles = currentDir.listFiles();
        if (listFiles == null) {
            return;
        }

        for (File file : listFiles) {
            if (file.isDirectory()) {
                listFilesRecursive(file, rootPath, files);
            } else {
                String relativePath = file.getAbsolutePath().substring(rootPath.length() + 1);
                files.add(relativePath);
            }
        }
    }

    /**
     * 创建空文件
     */
    @Override
    public void createEmptyFile(String path) throws IOException {
        // 添加路径校验
        validatePath(path);
        File file = new File(path);
        // 创建父目录
        if (!file.getParentFile().exists()) {
            file.getParentFile().mkdirs();
        }
        // 创建空文件
        file.createNewFile();
    }

    /**
     * 检查分片是否存在
     */
    @Override
    public boolean chunkExists(String fileId, int chunkNumber) {
        File chunkFile = new File(chunkStoragePath + File.separator + fileId, String.valueOf(chunkNumber));
        return chunkFile.exists() && chunkFile.length() > 0;
    }
}