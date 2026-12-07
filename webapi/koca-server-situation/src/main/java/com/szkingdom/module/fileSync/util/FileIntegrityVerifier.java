package com.szkingdom.module.fileSync.util;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.io.File;

/**
 * 文件完整性校验器
 * 校验同步后文件的完整性
 */
@Slf4j
@Service
public class FileIntegrityVerifier {
    @Autowired
    private FileTransferClient fileTransferClient;
    
    /**
     * 校验单个文件完整性
     * @param sourceFile 源文件
     * @param targetPath 目标文件路径
     * @return 校验是否通过
     */
    public boolean verifyFileIntegrity(File sourceFile, String targetPath) {
        try {
            // 校验文件大小
            long sourceSize = sourceFile.length();
            long targetSize = fileTransferClient.getFileSize(targetPath);
            
            if (sourceSize != targetSize) {
                log.error("文件大小不一致: 源={}, 目标={}", sourceSize, targetSize);
                return false;
            }
            
            // 校验文件MD5
            String sourceMd5 = FileUtils.calculateFileMd5(sourceFile);
            String targetMd5 = fileTransferClient.getFileMd5(targetPath);
            
            if (!sourceMd5.equals(targetMd5)) {
                log.error("文件MD5不一致: 源={}, 目标={}", sourceMd5, targetMd5);
                return false;
            }
            
            return true;
            
        } catch (Exception e) {
            log.error("文件完整性校验失败: {}", targetPath, e);
            return false;
        }
    }
}