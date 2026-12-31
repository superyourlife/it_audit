package com.szkingdom.module.warnNotice.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WarnNoticeFeedback {

    private String receiptId;
    private Integer revision;
    private String disposeConclusion;
    private String contactName;
    private String contactPhone;
    private String feedbackContent;
    private String incidentContact;
    private String incidentTimePlace;
    private String incidentSummary;
    private String customRowsJson;
    private String submitUserId;
    private String submitUserName;
    private LocalDateTime submitTime;
    /** 提交后的办理状态：REVIEW 或 DONE。 */
    private String feedBackStatus;
    private LocalDateTime doneTime;
}
