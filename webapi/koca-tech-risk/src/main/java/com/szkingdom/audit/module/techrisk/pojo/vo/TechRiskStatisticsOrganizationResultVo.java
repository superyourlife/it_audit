package com.szkingdom.audit.module.techrisk.pojo.vo;

import lombok.Data;

import java.math.BigDecimal;

/** 当前授权范围内可下钻的机构统计结果行。 */
@Data
public class TechRiskStatisticsOrganizationResultVo {
    private String objectCode;
    private String objectName;
    private String categoryCode;
    private String categoryName;
    private String regionCode;
    private String regionName;
    private String modelMetricId;
    private String metricCode;
    private String metricName;
    private BigDecimal resultValue;
    private BigDecimal numeratorValue;
    private BigDecimal denominatorValue;
    private String displayUnit;
    private Integer decimalScale;
    private String resultStatus;
    private String errorMessage;
}
