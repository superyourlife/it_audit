package com.szkingdom.module.fileSync.service.impl;

import com.szkingdom.module.fileSync.pojo.FileSyncConfig;
import com.szkingdom.module.fileSync.pojo.FileSyncResult;
import com.szkingdom.module.fileSync.service.FileSyncService;
import com.szkingdom.module.fileSync.util.FileIntegrityVerifier;
import com.szkingdom.module.fileSync.util.FileTransferClient;
import jakarta.annotation.Resource;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.io.File;


import java.io.FileNotFoundException;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.*;

/**
 * 文件同步服务实现类
 * 实现目录遍历、文件比较、并行上传和完整性校验
 */


@Slf4j
@Service
public class FileSyncServiceImpl implements FileSyncService {

    private static final String SYNC_STATUS_KEY_PREFIX = "file_sync:task:";

    @Resource
    private RedisTemplate<String, Object> redisTemplate;

    @Autowired
    private ChunkUploadUtil chunkUploadUtil;

    @Autowired
    private FileIntegrityVerifier fileIntegrityVerifier;

    @Autowired
    private FileTransferClient fileTransferClient;

    @Autowired
    @Qualifier("fileSyncExecutor")
    private ThreadPoolTaskExecutor fileSyncExecutor;

    @Value("${server.servlet.context-path}")
    private String contextPath;

    /**
     * 启动文件同步任务
     */
    @Override
    public FileSyncResult syncFiles(FileSyncConfig config) {
        String taskId = UUID.randomUUID().toString();
        LocalDateTime startTime = LocalDateTime.now();

        log.info("开始文件同步任务: {}, 源目录: {}, 目标目录: {}",
                taskId, config.getSourceDir(), config.getTargetDir());

        // 初始化同步结果（所有字段都有默认值）
        FileSyncResult result = FileSyncResult.builder()
                .taskId(taskId)
                .startTime(startTime)
                .build();

        // 保存初始状态到Redis（任务正在执行中）
        redisTemplate.opsForValue().set(SYNC_STATUS_KEY_PREFIX + taskId, result,
                Duration.ofHours(24));

        // 异步执行同步任务
        fileSyncExecutor.submit(() -> {
            try {
                // 构建源服务器URL
                String sourceServerUrl = null;
                if (config.getSourceServerIp() != null && !config.getSourceServerIp().isBlank()) {
                    sourceServerUrl = config.getProtocol() + "://" + config.getSourceServerIp() + ":"
                            + config.getSourceServerPort() + contextPath + "/api/file";
                }

                // 获取源文件列表
                Set<String> sourceFiles;
                if (sourceServerUrl == null) {
                    // 本地目录
                    File sourceDir = new File(config.getSourceDir());
                    if (!sourceDir.exists() || !sourceDir.isDirectory()) {
                        throw new IllegalArgumentException("源目录不存在或不是目录: " + config.getSourceDir());
                    }
                    sourceFiles = listAllFiles(sourceDir);
                } else {
                    // 远程目录
                    sourceFiles = fileTransferClient.listAllFiles(sourceServerUrl, config.getSourceDir());
                }

                log.info("找到 {} 个文件需要同步", sourceFiles.size());
                // 直接赋值总文件数
                result.setTotalFiles(sourceFiles.size());
                // 立即更新Redis状态
                redisTemplate.opsForValue().set(SYNC_STATUS_KEY_PREFIX + taskId, result, Duration.ofHours(24));

                // 创建目标根目录
                fileTransferClient.createDirectoryIfNotExists(config.getTargetDir());

                // 同步所有文件
                for (String filePath : sourceFiles) {
                    // 传入相对路径和sourceServerUrl，不再传入File对象
                    syncFile(filePath, config.getSourceDir(), config.getTargetDir(), config, result, sourceServerUrl);

                    // 每10个文件更新一次Redis进度
                    if ((result.getSuccessFilesNum() + result.getFailedFilesNum() + result.getSkippedFilesNum()) % 10 == 0) {
                        redisTemplate.opsForValue().set(SYNC_STATUS_KEY_PREFIX + taskId, result, Duration.ofHours(24));
                    }
                }

                // 同步删除（如果开启）
                if (config.isSyncDelete()) {
                    syncDelete(config, sourceFiles);
                }

                // 任务成功完成
                result.setSuccess(result.getFailedFilesNum() == 0);
                log.info("文件同步任务完成: {}, 成功: {}, 失败: {}, 跳过: {}, 总传输: {}字节",
                        taskId,
                        result.getSuccessFilesNum(),
                        result.getFailedFilesNum(),
                        result.getSkippedFilesNum(),
                        result.getTotalTransferredSize());
            } catch (Exception e) {
                log.error("文件同步任务失败: {}", taskId, e);
                result.setSuccess(false);
                // 记录任务级别的异常
                result.getFailedFiles().put("TASK_ERROR", e.getMessage());
            } finally {
                // 无论成功失败，都设置结束时间并更新Redis
                result.setEndTime(LocalDateTime.now());
                redisTemplate.opsForValue().set(SYNC_STATUS_KEY_PREFIX + taskId, result, Duration.ofHours(24));
            }
        });

        // 接口立即返回初始状态
        return result;
    }

    /**
     * 查询同步任务状态
     */
    @Override
    public FileSyncResult getSyncStatus(String taskId) {
        return (FileSyncResult) redisTemplate.opsForValue().get(SYNC_STATUS_KEY_PREFIX + taskId);
    }

    /**
     * 递归遍历本地目录，获取所有文件相对路径
     */
    private Set<String> listAllFiles(File rootDir) {
        Set<String> files = new HashSet<>();
        listFilesRecursive(rootDir, rootDir.getAbsolutePath(), files);
        return files;
    }

    /**
     * 递归遍历文件
     */
    private void listFilesRecursive(File currentDir, String rootPath, Set<String> files) {
        File[] fileList = currentDir.listFiles();
        if (fileList == null) {
            return;
        }

        for (File file : fileList) {
            if (file.isDirectory()) {
                listFilesRecursive(file, rootPath, files);
            } else {
                String relativePath = file.getAbsolutePath().substring(rootPath.length() + 1);
                files.add(relativePath);
            }
        }
    }

    /**
     * 同步单个文件（支持本地和远程源）
     */
    /**
     * 同步单个文件
     *
     * @param relativePath    相对于源目录的相对路径（统一使用/分隔）
     * @param sourceBaseDir   源目录根路径
     * @param targetBaseDir   目标目录根路径
     * @param config          同步配置
     * @param result          同步结果对象
     * @param sourceServerUrl 源服务器URL（本地同步为null）
     */
    private void syncFile(String relativePath, String sourceBaseDir, String targetBaseDir,
                          FileSyncConfig config, FileSyncResult result, String sourceServerUrl) {
        // 统一使用/作为路径分隔符，避免跨平台问题
        String sourceFullPath = sourceBaseDir + "/" + relativePath;
        String targetFullPath = targetBaseDir + "/" + relativePath;

        try {
            // 检查目标文件是否存在
            boolean targetExists = fileTransferClient.fileExists(targetFullPath);

            if (targetExists) {
                // 增量对比：大小 + 修改时间
                long sourceSize;
                long sourceLastModified;

                if (sourceServerUrl == null) {
                    // 本地文件
                    File sourceFile = new File(sourceFullPath);
                    if (!sourceFile.exists() || !sourceFile.isFile()) {
                        throw new FileNotFoundException("源文件不存在: " + sourceFullPath);
                    }
                    sourceSize = sourceFile.length();
                    sourceLastModified = sourceFile.lastModified();
                } else {
                    // 远程文件
                    sourceSize = fileTransferClient.getRemoteFileSize(sourceServerUrl, sourceFullPath);
                    sourceLastModified = fileTransferClient.getRemoteLastModified(sourceServerUrl, sourceFullPath);
                }

                long targetSize = fileTransferClient.getFileSize(targetFullPath);
                long targetLastModified = fileTransferClient.getLastModified(targetFullPath);

                // 单向同步正确逻辑：源是权威，只同步源更新的文件
                // 1. 大小不同 → 必须同步
                // 2. 源文件比目标文件新超过2秒 → 同步
                // 3. 目标文件比源文件新 → 不同步（记录警告，避免覆盖）
                boolean needSync = sourceSize == -1
                        || targetSize == -1
                        || sourceSize != targetSize
                        || sourceLastModified > targetLastModified + 2000;

                // 可选：如果目标文件比源文件新，记录警告日志
                if (targetLastModified > sourceLastModified + 2000) {
                    log.warn("目标文件比源文件新，跳过同步（可能被意外修改）: {}", targetFullPath);
                    result.setSkippedFilesNum(result.getSkippedFilesNum() + 1);
                    return;
                }

                if (!needSync) {
                    log.debug("目标文件已存在且未变化，跳过: {}", targetFullPath);
                    // 新增：统计跳过的文件
                    result.setSkippedFilesNum(result.getSkippedFilesNum() + 1);
                    return;
                }

                log.info("目标文件已存在但已过期，重新上传: {} -> {}", sourceFullPath, targetFullPath);
            }

            // 修复：根目录不需要创建父目录
            String targetDir = new File(targetFullPath).getParent();
            if (targetDir != null) {
                fileTransferClient.createDirectoryIfNotExists(targetDir);
            }

            // 上传文件
            long transferred;
            if (sourceServerUrl == null) {
                transferred = chunkUploadUtil.uploadFile(new File(sourceFullPath), targetFullPath);
            } else {
                transferred = chunkUploadUtil.uploadFile(sourceFullPath, targetFullPath, sourceServerUrl);
            }

            // 完整性校验
            boolean integrityOk = true;
            if (config.isVerifyIntegrity()) {
                if (sourceServerUrl == null) {
                    integrityOk = fileIntegrityVerifier.verifyFileIntegrity(new File(sourceFullPath), targetFullPath);
                } else {
                    long sourceSize = fileTransferClient.getRemoteFileSize(sourceServerUrl, sourceFullPath);
                    long targetSize = fileTransferClient.getFileSize(targetFullPath);
                    String sourceMd5 = fileTransferClient.getRemoteFileMd5(sourceServerUrl, sourceFullPath);
                    String targetMd5 = fileTransferClient.getFileMd5(targetFullPath);
                    integrityOk = sourceSize == targetSize && sourceMd5.equals(targetMd5);
                }

                if (!integrityOk) {
                    log.error("文件完整性校验失败: {} -> {}", sourceFullPath, targetFullPath);
                    throw new RuntimeException("文件完整性校验失败");
                }
            }

            // 修复：只有校验通过才算成功
            result.setSuccessFilesNum(result.getSuccessFilesNum() + 1);
            result.setTotalTransferredSize(result.getTotalTransferredSize() + transferred);

        } catch (Exception e) {
            log.error("文件同步失败: {}", sourceFullPath, e);
            result.setFailedFilesNum(result.getFailedFilesNum() + 1);
            // 修复：异常信息为null时使用默认值
            String errorMsg = e.getMessage() != null ? e.getMessage() : "未知异常";
            result.getFailedFiles().put(sourceFullPath, errorMsg);
        }
    }

    /**
     * 同步删除目标端不存在的文件
     */
    private void syncDelete(FileSyncConfig config, Set<String> sourceFiles) {
        try {
            log.info("开始同步删除目标端不存在的文件");

            // 获取目标端所有文件
            Set<String> targetFiles = fileTransferClient.listAllFiles(config.getTargetDir());

            // 找出目标端存在但源端不存在的文件
            Set<String> filesToDelete = new HashSet<>(targetFiles);
            filesToDelete.removeAll(sourceFiles);

            for (String filePath : filesToDelete) {
                String targetPath = config.getTargetDir() + File.separator + filePath;
                try {
                    fileTransferClient.deleteFile(targetPath);
                    log.info("已删除目标端不存在的文件: {}", targetPath);
                } catch (Exception e) {
                    log.error("删除文件失败: {}", targetPath, e);
                }
            }

            log.info("同步删除完成，共删除 {} 个文件", filesToDelete.size());

        } catch (Exception e) {
            log.error("同步删除失败", e);
        }
    }
}