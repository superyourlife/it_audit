package com.szkingdom.module.warnNotice.vo;

import com.szkingdom.module.warnNotice.util.WarnNoticeRules;
import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WarnNoticeListVo {

    private String noticeId;
    private String noticeNo;
    private String title;
    private String noticeType;
    private String urgencyLevel;
    private String feedbackRequired;
    private String feedbackAuditRequired;
    private String longTermFlag;
    private String techAuditRequired;
    private String noticeStatus;
    private String importantFlag;
    private LocalDateTime publishTime;
    private LocalDateTime deadlineTime;
    private LocalDateTime completedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private String publisherUnit;
    private String sourceType;
    private String sourceNoticeId;
    private String dataSource;
    private String createdUserName;
    private Integer targetOrgCount;
    private Integer readCount;
    private Integer feedbackCount;
    private Integer reviewCount;
    private Integer doneCount;
    private Integer overdueCount;
    /** 抄送查收列表使用。 */
    private String ccId;
    private String readStatus;

    public String getPublisherName() {
        return WarnNoticeRules.unitName(publisherUnit);
    }
}
