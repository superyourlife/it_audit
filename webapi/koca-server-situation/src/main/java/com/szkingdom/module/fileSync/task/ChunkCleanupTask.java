package com.szkingdom.module.fileSync.task;

import com.szkingdom.module.fileSync.pojo.FileSyncProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.io.File;

/**
 * 分片清理定时任务
 * 上传失败或中断的分片文件会永久留在磁盘上，占用空间
 * @author wenyiwu
 */
@Slf4j
@Service
public class ChunkCleanupTask {
    @Autowired
    private FileSyncProperties properties;

    @Value("${file-sync.chunk-expire-hours:2}")
    private int chunkExpireHours;

    /**
     * 每天凌晨2点清理超过2小时的分片
     */
    @Scheduled(cron = "0 0 2 * * ?")
    public void cleanupExpiredChunks() {
        log.info("开始清理过期分片文件");

        File chunkStorageDir = new File(properties.getChunkStoragePath());
        if (!chunkStorageDir.exists() || !chunkStorageDir.isDirectory()) {
            log.info("分片存储目录不存在，无需清理");
            return;
        }

        File[] fileDirs = chunkStorageDir.listFiles();
        if (fileDirs == null) {
            return;
        }

        long cutoffTime = System.currentTimeMillis() - (long) chunkExpireHours * 60 * 60 * 1000;
        int cleanedDirs = 0;

        for (File fileDir : fileDirs) {
            if (fileDir.isDirectory() && fileDir.lastModified() < cutoffTime) {
                try {
                    org.apache.commons.io.FileUtils.deleteDirectory(fileDir);
                    cleanedDirs++;
                    log.debug("清理过期分片目录: {}", fileDir.getAbsolutePath());
                } catch (Exception e) {
                    log.error("清理分片目录失败: {}", fileDir.getAbsolutePath(), e);
                }
            }
        }

        log.info("过期分片清理完成，共清理 {} 个目录", cleanedDirs);
    }
}