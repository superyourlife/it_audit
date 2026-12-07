package com.szkingdom.module.warningnotice.model;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class WarningNoticeGroup {

    private String groupId;
    private String tenantId;
    private String groupName;
    private String groupTag;
    private String groupDesc;
    private String ownerNo;
    private String ownerName;
    private Integer orgCount;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
