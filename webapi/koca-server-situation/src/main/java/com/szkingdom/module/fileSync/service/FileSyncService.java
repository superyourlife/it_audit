package com.szkingdom.module.fileSync.service;

import com.szkingdom.module.fileSync.pojo.FileSyncConfig;
import com.szkingdom.module.fileSync.pojo.FileSyncResult;

/**
 * 文件同步服务接口
 * 定义跨服务器文件同步的核心操作
 */
public interface FileSyncService {
    /**
     * 执行文件同步
     * @param config 同步配置
     * @return 同步结果
     */
    FileSyncResult syncFiles(FileSyncConfig config);
    
    /**
     * 获取同步任务状态
     * @param taskId 任务ID
     * @return 同步结果
     */
    FileSyncResult getSyncStatus(String taskId);
}