/*
 * <p>文件名称: TechRiskRunScoreVo.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import lombok.Data;

import java.math.BigDecimal;
/** 单项指标评分展示。 */
@Data public class TechRiskRunScoreVo {
    private String id; private String categoryName; private String metricName; private String metricCode; private String rawValue;
    private BigDecimal score; private BigDecimal weight; private BigDecimal weightedScore; private String ruleDescription;
    private String scoreColor; private Boolean vetoFlag;
    private String resultStatus;
}
