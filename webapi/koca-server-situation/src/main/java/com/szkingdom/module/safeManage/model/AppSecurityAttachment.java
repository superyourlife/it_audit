package com.szkingdom.module.safeManage.model;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
public class AppSecurityAttachment {
    private String attachmentId;
    @Schema(description = "文件服务返回的文件标识，下载及预览通过原文件服务")
    private String fileId;
    private String fileName;
    private String fileType;
    private Long fileSize;
}
