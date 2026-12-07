package com.szkingdom.module.warningnotice.vo.request;

import lombok.Data;

@Data
public class AuditSubmitRequest {

    private String feedbackId;
    private String auditResult;
    private String auditOpinion;
    private String activityId;
    private String taskId;
    private String rollbackActivityId;
}
