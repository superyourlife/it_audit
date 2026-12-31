package com.szkingdom.module.warnNotice.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WarnNotice {

    private String customFormJson;
    private String noticeId;
    private String noticeNo;
    private String title;
    private String noticeType;
    private String urgencyLevel;
    private String feedbackRequired;
    private String longTermFlag;
    private LocalDateTime deadlineTime;
    private String techAuditRequired;
    private String noticeStatus;
    private String importantFlag;
    private String remindNodes;
    private String customRemindType;
    private Integer customRemindValue;
    private String customRemindUnit;
    private String customRemindContent;
    private String content;
    private String targetScopeDesc;
    private Integer targetOrgCount;
    private String publisherRoleType;
    private String publisherAgencyCode;
    private String publisherAgencyName;
    private LocalDateTime publishTime;
    private String createdUserId;
    private String createdUserName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    /** 下发单位：KJS、ZZJS、ZJJ_辖区。 */
    private String publisherUnit;
    private String feedbackAuditRequired;
    /** 下发对象、抄送对象名单（WarnNoticeOrgDto 数组）。草稿和待审核时只有名单，实际下发时才生成回执。 */
    private String targetJson;
    private String ccJson;
    /** 草稿上的定时设置（WarnScheduleSetting）。 */
    private String scheduleJson;
    private String sourceNoticeId;
    private String sourceType;
    private String scheduleId;
    private Integer deadlineMinutes;
    private String dataSource;
    private LocalDateTime completedAt;
    private LocalDateTime archivedAt;
    private String archiveType;
    private String archivedBy;
}
