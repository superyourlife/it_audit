package com.szkingdom.module.warningnotice.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WarningNoticeAttachment {

    private String attachmentId;
    private String tenantId;
    private String bizId;
    private String bizType;
    private String fileId;
    private String fileName;
    private String fileType;
    private Long fileSize;
    private String fileUrl;
    private LocalDateTime createTime;
}
