package com.szkingdom.module.workNotice.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WorkNoticeOrgInfo {

    // 主键ID
    private String id;
    // 通知ID
    private String noticeId;
    // 报送年份
    private String reportYear;
    // 机构代码
    private String orgCode;
    // 审批状态
    private String auditStatus;
    // 阅读时间
    private LocalDateTime readTime;
    // 最近催办时间
    private LocalDateTime lastUrgeTime;
    // 审批意见
    private String opinion;
    // 操作人ID
    private String operatorId;
    // 审核意见
    private LocalDateTime reviewedAt;
    // 创建时间
    private LocalDateTime createdAt;
    // 更新时间
    private LocalDateTime updatedAt;
}
