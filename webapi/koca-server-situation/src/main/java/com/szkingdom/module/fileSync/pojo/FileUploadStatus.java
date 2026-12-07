package com.szkingdom.module.fileSync.pojo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 文件上传状态
 * 记录整个文件的上传进度和状态
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "单个文件上传进度状态")
public class FileUploadStatus {
    @Schema(description = "文件唯一标识(MD5)", example = "d41d8cd98f00b204e9800998ecf8427e")
    private String fileId;

    @Schema(description = "源文件路径", example = "/data/source/largefile.iso")
    private String sourceFilePath;

    @Schema(description = "目标文件路径", example = "/data/target/largefile.iso")
    private String targetFilePath;

    @Schema(description = "文件总大小(字节)", example = "5368709120")
    private long fileSize;

    @Schema(description = "已上传大小(字节)", example = "2147483648")
    private long uploadedSize;

    @Schema(description = "总分片数", example = "1024")
    private int totalChunks;

    @Schema(description = "已完成分片数", example = "409")
    private int completedChunks;

    @Schema(description = "上传状态: 0-待上传,1-上传中,2-合并中,3-已完成,4-失败",
            example = "1",
            allowableValues = {"0", "1", "2", "3", "4"})
    private int status;

    @Schema(description = "任务创建时间", example = "2024-05-1 10:30:00")
    private LocalDateTime createTime;

    @Schema(description = "状态最后更新时间", example = "2024-05-15 10:32:15")
    private LocalDateTime updateTime;
}