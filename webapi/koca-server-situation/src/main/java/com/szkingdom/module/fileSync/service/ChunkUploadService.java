package com.szkingdom.module.fileSync.service;

import java.io.File;

/**
 * 分片上传 Service 接口
 * 实现大文件分片、断点续传、并行上传和带宽限流
 *
 * @author 
 * @date 2025
 */
public interface ChunkUploadService {

    /**
     * 上传文件
     * @param sourceFile 源文件
     * @param targetPath 目标路径
     * @return 传输的字节数
     * @throws Exception 上传异常
     */
    long uploadFile(File sourceFile, String targetPath) throws Exception;

}