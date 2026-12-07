package com.szkingdom.module.fileSync.service;

import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Set;

/**
 * 目标服务器文件 Service 接口
 * 实现文件存储、分片管理和合并功能
 */
public interface TargetFileService {

    /**
     * 创建目录
     */
    void createDirectoryIfNotExists(String path);

    /**
     * 检查文件是否存在
     */
    boolean fileExists(String path);

    /**
     * 获取文件最后修改时间
     */
    long getLastModified(String path);

    /**
     * 获取文件MD5
     */
    String getFileMd5(String path) throws IOException;

    /**
     * 获取文件大小
     */
    long getFileSize(String path);

    /**
     * 保存小文件
     */
    void saveFile(MultipartFile file, String targetPath, String fileId) throws IOException;

    /**
     * 保存文件分片
     */
    void saveChunk(MultipartFile chunk, String fileId, int chunkNumber, String chunkMd5) throws IOException;

    /**
     * 合并文件分片
     */
    boolean mergeChunks(String fileId, String targetPath, long fileSize, int totalChunks) throws IOException;

    /**
     * 删除文件或目录
     */
    void deleteFile(String path) throws IOException;

    /**
     * 列出所有文件
     */
    Set<String> listAllFiles(String rootPath);

    /**
     * 创建空文件
     */
    void createEmptyFile(String path) throws IOException;

    /**
     * 检查分片是否存在
     */
    boolean chunkExists(String fileId, int chunkNumber);
}