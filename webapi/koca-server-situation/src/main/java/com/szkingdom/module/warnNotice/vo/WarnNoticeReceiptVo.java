package com.szkingdom.module.warnNotice.vo;

import com.szkingdom.module.warnNotice.util.WarnNoticeRules;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

/** 机构回执 */
@Data
public class WarnNoticeReceiptVo {

    private String receiptId;
    private String noticeId;
    private String noticeNo;
    private String title;
    private String noticeType;
    private String urgencyLevel;
    private String noticeStatus;
    private String importantFlag;
    private String longTermFlag;
    private String feedbackRequired;
    private String feedbackAuditRequired;
    /** 是否带在线表单。 */
    private Boolean customTask;
    private String publisherUnit;
    private LocalDateTime publishTime;
    private LocalDateTime deadlineTime;
    private String orgCode;
    private String orgName;
    private String orgType;
    private String csrcRegionName;
    private String audience;
    private LocalDateTime readTime;
    private String readUserName;
    private String readUserPhone;
    /** 办理状态：PENDING/OVERDUE/REVIEW/REJECT/DONE/ARCHIVED。 */
    private String feedbackStatus;
    private LocalDateTime lastUrgeTime;
    private LocalDateTime submitTime;
    private LocalDateTime doneTime;
    private String disposeConclusion;
    private LocalDateTime finishTime;
    private String contactName;
    private String contactPhone;
    private String feedbackContent;
    private String incidentContact;
    private String incidentTimePlace;
    private String incidentSummary;
    private String customRowsJson;
    private String draftJson;
    private Integer customRevision;
    /** 最近一次审核意见。 */
    private String auditOpinion;
    /** 最近一次提交或审核的时间，只在反馈记录列表返回。 */
    private LocalDateTime updateTime;
    private List<WarnNoticeAttachmentVo> attachments;

    public String getPublisherName() {
        return WarnNoticeRules.unitName(publisherUnit);
    }
}
