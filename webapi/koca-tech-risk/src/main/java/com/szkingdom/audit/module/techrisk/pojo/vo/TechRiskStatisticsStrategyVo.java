package com.szkingdom.audit.module.techrisk.pojo.vo;

import lombok.Data;

/** 批次中已固化的汇总策略快照。 */
@Data
public class TechRiskStatisticsStrategyVo {
    private String id;
    private String batchId;
    private String sourceStrategyId;
    private String strategyName;
    private String handlerCode;
    private Integer sortNo;
    private String resultStatus;
    private String errorMessage;
}
