/*
 * <p>文件名称: TechRiskRunSummaryStrategy.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import lombok.Data;

import java.sql.Timestamp;

/** 批次执行时固化的汇总策略快照。 */
@Data
public class TechRiskRunSummaryStrategy {
    private String id;
    private String tenantId;
    private String batchId;
    private String sourceStrategyId;
    private String strategyName;
    private String handlerCode;
    private Integer sortNo;
    private String resultStatus;
    private String errorMessage;
    private Timestamp gmtCreated;

    //ManualAddContentB
    //ManualAddContentE
}
