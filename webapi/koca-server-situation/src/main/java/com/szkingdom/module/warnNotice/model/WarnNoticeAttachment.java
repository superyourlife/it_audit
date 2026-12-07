package com.szkingdom.module.warnNotice.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WarnNoticeAttachment {

    private String attachmentId;
    private String bizType;
    private String bizId;
    private String fileId;
    private String fileName;
    private String fileType;
    private Long fileSize;
    private String fileUrl;
    private String createdUserId;
    private String createdUserName;
    private LocalDateTime createdAt;
}
