package com.szkingdom.module.dataReport.model;

import lombok.Data;

import java.time.LocalDateTime;

/** 数据报送导入批次，记录预检发起人、待确认内容、有效期和首次确认结果。 */
@Data
public class ReportImportBatch {
    private String importId;
    private String orgCode;
    private String versionType;
    private String noticeId;
    private String reportYear;
    private String title;
    private String status;
    private String payloadJson;
    private String checkContextJson;
    private String reportVersion;
    private String createdBy;
    private LocalDateTime createdAt;
    private String confirmedBy;
    private LocalDateTime confirmedAt;
    private LocalDateTime expiresAt;
}

