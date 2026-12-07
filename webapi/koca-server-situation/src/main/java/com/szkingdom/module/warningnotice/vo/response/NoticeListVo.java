package com.szkingdom.module.warningnotice.vo.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class NoticeListVo {

    private String noticeId;
    private String noticeNo;
    private String title;
    private String noticeType;
    private String urgencyLevel;
    private String feedbackRequired;
    private String status;
    private String importantFlag;
    private Integer targetOrgCount;
    private Integer feedbackCount;
    private Integer auditPendingCount;
    private Integer overdueCount;
    private LocalDateTime publishTime;
    private LocalDateTime deadlineTime;
    private String creatorName;
}
