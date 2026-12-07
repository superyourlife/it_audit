package com.szkingdom.module.workNotice.vo.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WorkNoticeListVo {

    // 通知ID
    private String noticeId;
    // 报送年度
    private String reportYear;
    /** 报告期开始月份，YYYY-MM；年度任务为空。 */
    private String startMonth;
    /** 报告期结束月份，YYYY-MM；年度任务为空。 */
    private String endMonth;
    // 通知类型
    private String noticeType;
    // 通知标题
    private String title;
    // 通知正文
    private String content;
    // 通知状态
    private String noticeStatus;
    // 二级表单
    private String selectedForm;
    // 开始时间
    private LocalDateTime startTime;
    // 截止时间
    private LocalDateTime deadlineTime;
    // 通知对象
    private String targetScopeName;
    // 创建人ID
    private String createdUserId;
    // 创建时间
    private LocalDateTime createdAt;
    // 更新时间
    private LocalDateTime updatedAt;
    // 通知机构数
    private Integer targetCount;
    // 已读机构数
    private Integer readCount;
    // 最近催办时间
    private LocalDateTime lastUrgeTime;
    //是否已读
    private String readStatus;
    //审批状态
    private String auditStatus;
    //审批意见
    private String opinion;
}
