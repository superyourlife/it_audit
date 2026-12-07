package com.szkingdom.module.workNotice.vo.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WorkNoticeOrgVo {

    // 主键ID
    private String id;
    // 通知ID
    private String noticeId;
    // 机构代码
    private String orgCode;
    // 机构简称
    private String orgName;
    // 机构全称
    private String orgFullName;
    // 机构类型
    private String orgType;
    // 辖区编码
    private String regionCode;
    // 辖区名称
    private String regionName;
    // 阅读时间
    private LocalDateTime readTime;
    // 最近催办时间
    private LocalDateTime lastUrgeTime;
    // 创建时间
    private LocalDateTime createdAt;
    // 更新时间
    private LocalDateTime updatedAt;
    // 报送年度
    private String reportYear;
}
