/*
 * <p>文件名称: TechRiskRunSummaryGroup.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import lombok.Data;

import java.sql.Timestamp;

/** 批次汇总策略下的具体分组快照。 */
@Data
public class TechRiskRunSummaryGroup {
    private String id;
    private String tenantId;
    private String batchId;
    private String summaryStrategyId;
    private String groupCode;
    private String groupName;
    private String groupType;
    private Integer memberCount;
    private Integer successCount;
    private String resultStatus;
    private String errorMessage;
    private Timestamp gmtCreated;

    //ManualAddContentB
    //ManualAddContentE
}
