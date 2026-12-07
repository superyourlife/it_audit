package com.szkingdom.module.fileSync.service.impl;

import com.szkingdom.module.fileSync.pojo.FileUploadStatus;
import com.szkingdom.module.fileSync.service.AsyncMergeService;
import com.szkingdom.module.fileSync.util.FileTransferClient;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * 异步合并服务
 * 处理超大文件的异步合并，避免接口超时
 */
@Slf4j
@Service
public class AsyncMergeServiceImpl implements AsyncMergeService {
    @Autowired
    private FileTransferClient fileTransferClient;

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    private static final String UPLOAD_STATUS_KEY_PREFIX = "file_sync:upload:";

    @Value("${file-sync.merge-thread-pool-size:2}")
    private int mergeThreadPoolSize;


    @Autowired
    @Qualifier("mergeExecutor")
    private ThreadPoolTaskExecutor mergeExecutor;


    /**
     * 异步合并文件分片
     *
     * @param fileId       文件唯一标识
     * @param targetPath   目标文件路径
     * @param fileSize     文件总大小
     * @param totalChunks  分片总数
     * @param chunkFutures 所有分片上传的future列表
     */
    @Override
    public void mergeChunksAsync(
            String fileId,
            String targetPath,
            long fileSize,
            int totalChunks,
            List<CompletableFuture<Void>> chunkFutures
    ) {
        CompletableFuture.runAsync(() -> {
            try {
                log.info("等待所有分片上传完成: fileId={}, 分片数={}", fileId, totalChunks);

                // ==========================================
                // 核心：等待所有分片上传完成！！！
                // ==========================================
                if (!chunkFutures.isEmpty()) {
                    CompletableFuture.allOf(chunkFutures.toArray(new CompletableFuture[0])).join();
                }

                log.info("所有分片上传完成，开始合并文件: fileId={}, targetPath={}", fileId, targetPath);

                // 更新状态为合并中
                updateUploadStatus(fileId, 2); // 合并中

                // 调用目标服务器合并接口
                boolean mergeSuccess = fileTransferClient.mergeChunks(fileId, targetPath, fileSize, totalChunks);

                if (!mergeSuccess) {
                    throw new Exception("文件合并失败，目标服务器返回false");
                }

                // 校验合并后的文件大小
                long mergedFileSize = fileTransferClient.getFileSize(targetPath);
                if (mergedFileSize != fileSize) {
                    throw new Exception("合并后文件大小不一致: 预期=" + fileSize + ", 实际=" + mergedFileSize);
                }

                // 更新状态为已完成
                updateUploadStatus(fileId, 3); // 已完成
                log.info("文件合并成功: fileId={}, targetPath={}, size={}", fileId, targetPath, mergedFileSize);

            } catch (Exception e) {
                log.error("文件合并失败: fileId={}, targetPath={}", fileId, targetPath, e);
                updateUploadStatus(fileId, 4); // 失败
            }
        }, mergeExecutor);
    }

    /**
     * 更新上传状态
     */
    private void updateUploadStatus(String fileId, int status) {
        FileUploadStatus uploadStatus = (FileUploadStatus) redisTemplate.opsForValue()
                .get(UPLOAD_STATUS_KEY_PREFIX + fileId);

        if (uploadStatus != null) {
            uploadStatus.setStatus(status);
            uploadStatus.setUpdateTime(LocalDateTime.now());
            redisTemplate.opsForValue().set(UPLOAD_STATUS_KEY_PREFIX + fileId, uploadStatus,
                    java.time.Duration.ofHours(24));
        }
    }
}