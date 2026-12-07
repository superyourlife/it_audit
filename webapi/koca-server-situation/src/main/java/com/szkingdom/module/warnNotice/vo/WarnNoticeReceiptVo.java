package com.szkingdom.module.warnNotice.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WarnNoticeReceiptVo {

    private String customRowsJson;
    private Integer customRevision;
    private Boolean customTask;
    private String receiptId;
    private String noticeId;
    private String noticeNo;
    private String title;
    private String noticeType;
    private String urgencyLevel;
    private String publishTimeLabel;
    private String orgCode;
    private String orgName;
    private String orgType;
    private String orgTypeName;
    private String csrcRegionName;
    private String publisherAgencyName;
    private LocalDateTime readTime;
    private String feedbackStatus;
    private LocalDateTime lastUrgeTime;
    private LocalDateTime publishTime;
    private LocalDateTime deadlineTime;
    private LocalDateTime submitTime;
    private String noticeContent;//通报说明
    private String disposeConclusion;//处置结论
    private String feedbackContent;
    private String isForWard;
}
