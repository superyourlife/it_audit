package com.szkingdom.audit.module.techrisk.pojo.vo;

import lombok.Data;

import java.math.BigDecimal;

/** 当前授权范围内的单项统计指标结果。 */
@Data
public class TechRiskStatisticsMetricVo {
    private String summaryStrategyId;
    private String summaryGroupId;
    private String modelMetricId;
    private String metricCode;
    private String metricName;
    private String categoryName;
    private Integer categorySortNo;
    private String aggregationType;
    private BigDecimal resultValue;
    private BigDecimal numeratorValue;
    private BigDecimal denominatorValue;
    private String displayUnit;
    private Integer decimalScale;
    private Integer sortNo;
    private String resultStatus;
    private String errorMessage;
}
