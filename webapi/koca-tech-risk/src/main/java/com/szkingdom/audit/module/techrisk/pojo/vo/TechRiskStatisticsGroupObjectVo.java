package com.szkingdom.audit.module.techrisk.pojo.vo;

import lombok.Data;

import java.math.BigDecimal;

/** 汇总分组下钻对象及其已持久化统计明细。 */
@Data
public class TechRiskStatisticsGroupObjectVo {
    private String summaryGroupId;
    private String runObjectId;
    private String objectId;
    private String objectCode;
    private String objectName;
    private String categoryCode;
    private String categoryName;
    private String regionCode;
    private String regionName;
    private String modelMetricId;
    private String metricCode;
    private String metricName;
    private String rawValue;
    private BigDecimal numericValue;
    private BigDecimal numeratorValue;
    private BigDecimal denominatorValue;
    private String resultStatus;
    private String errorMessage;
}
