package com.szkingdom.module.fileSync.service;

import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * 文件异步合并 Service 接口
 * 处理超大文件分片的异步合并业务
 *
 * @author 
 * @date 2025
 */
public interface AsyncMergeService {

    /**
     * 异步合并文件分片
     * @param fileId 文件唯一标识
     * @param targetPath 目标文件路径
     * @param fileSize 文件总大小
     * @param totalChunks 分片总数
     * @param chunkFutures 所有分片上传的future列表
     */
    void mergeChunksAsync(String fileId, String targetPath, long fileSize, int totalChunks,
                          List<CompletableFuture<Void>> chunkFutures);
}