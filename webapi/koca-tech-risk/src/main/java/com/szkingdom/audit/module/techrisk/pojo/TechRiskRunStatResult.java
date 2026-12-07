/*
 * <p>文件名称: TechRiskRunStatResult.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import lombok.Data;

import java.math.BigDecimal;
import java.sql.Timestamp;

/** 批次统计指标在机构、辖区或行业层级的汇总结果。 */
@Data
public class TechRiskRunStatResult {
    private String id;
    private String tenantId;
    private String batchId;
    /** 批次汇总策略快照主键；旧批次为空。 */
    private String summaryStrategyId;
    /** 批次汇总分组快照主键；旧批次为空。 */
    private String summaryGroupId;
    private String modelMetricId;
    private String metricCode;
    private String metricName;
    private String aggregationType;
    private String scopeType;
    private String scopeCode;
    private String scopeName;
    private BigDecimal resultValue;
    private BigDecimal numeratorValue;
    private BigDecimal denominatorValue;
    private String displayUnit;
    private Integer decimalScale;
    private Integer sortNo;
    private String resultStatus;
    private String errorMessage;
    private Timestamp gmtCreated;

    //ManualAddContentB
    //ManualAddContentE
}
