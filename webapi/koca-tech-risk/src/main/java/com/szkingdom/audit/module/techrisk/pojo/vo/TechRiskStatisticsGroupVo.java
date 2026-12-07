package com.szkingdom.audit.module.techrisk.pojo.vo;

import lombok.Data;

/** 批次中已固化的汇总分组快照。 */
@Data
public class TechRiskStatisticsGroupVo {
    private String id;
    private String batchId;
    private String summaryStrategyId;
    private String groupCode;
    private String groupName;
    private String groupType;
    private Integer memberCount;
    private Integer successCount;
    private String resultStatus;
    private String errorMessage;
}
