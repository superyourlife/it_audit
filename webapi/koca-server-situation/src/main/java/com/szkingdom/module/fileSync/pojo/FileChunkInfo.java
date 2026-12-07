package com.szkingdom.module.fileSync.pojo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文件分片信息
 * 记录单个文件分片的元数据和传输状态
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "文件分片传输信息")
public class FileChunkInfo {
    /**
     * 文件唯一标识 (MD5)
     */
    @Schema(description = "文件唯一标识(MD5)", example = "d41d8cd98f00b204e9800998ecf8427e")
    private String fileId;

    /**
     * 源文件路径
     */
    @Schema(description = "源文件路径")
    private String sourceFilePath;

    /**
     * 目标文件路径
     */
    @Schema(description = "目标文件路径")
    private String targetFilePath;

    /**
     * 文件总大小
     */
    @Schema(description = "文件总大小")
    private long fileSize;

    /**
     * 分片总数
     */
    @Schema(description = "文件总大小")
    private int totalChunks;

    /**
     * 当前分片序号 (从0开始)
     */
    @Schema(description = "文件总大小")
    private int chunkNumber;

    /**
     * 当前分片大小
     */
    @Schema(description = "文件总大小")
    private long chunkSize;

    /**
     * 分片在文件中的起始偏移量
     */
    @Schema(description = "文件总大小")
    private long offset;

    /**
     * 分片MD5值
     */
    @Schema(description = "分片MD5校验值", example = "a1b2c3d4e5f67890abcdef1234567890")
    private String chunkMd5;

    /**
     * 分分片状态: 0-未上传,1-上传中,2-已上传,3-上传失败
     */
    @Schema(description = "分片状态: 0-未上传,1-上传中,2-已上传,3-上传失败",
            example = "2",
            allowableValues = {"0", "1", "2", "3"})
    private int status;


    /**
     * 已重试次数
     */
    @Schema(description = "已重试次数", example = "0")
    private int retryCount = 0;
}