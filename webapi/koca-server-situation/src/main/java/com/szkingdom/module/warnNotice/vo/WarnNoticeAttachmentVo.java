package com.szkingdom.module.warnNotice.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WarnNoticeAttachmentVo {

    private String attachmentId;
    private String bizType;
    private String bizId;
    private String fileId;
    private String fileName;
    private String fileType;
    private Long fileSize;
    private String fileUrl;
    private String createdUserName;
    private LocalDateTime createdAt;
}
