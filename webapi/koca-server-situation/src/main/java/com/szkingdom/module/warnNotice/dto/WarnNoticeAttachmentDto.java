package com.szkingdom.module.warnNotice.dto;

import lombok.Data;

@Data
public class WarnNoticeAttachmentDto {

    private String attachmentId;
    private String fileId;
    private String fileName;
    private String fileType;
    private Long fileSize;
    private String fileUrl;
}
