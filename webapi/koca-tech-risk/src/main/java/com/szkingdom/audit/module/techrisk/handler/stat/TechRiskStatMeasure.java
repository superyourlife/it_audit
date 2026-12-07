/*
 * <p>文件名称: TechRiskStatMeasure.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.handler.stat;

import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/** 统计处理器返回的单机构、单指标强类型度量。 */
@Data
public class TechRiskStatMeasure {
    private String objectId;
    private String metricCode;
    private String rawValue;
    private BigDecimal numericValue;
    private Boolean matchedFlag;
    private BigDecimal numeratorValue;
    private BigDecimal denominatorValue;
    /**
     * 机构内按内容去重的原始集合。DISTINCT_COUNT 汇总时按机构计数后累加；
     * DISTINCT_SET 处理器配 UNION_DISTINCT 汇总时跨机构合并去重。
     */
    private List<String> distinctValues;
    private String resultStatus;
    private String errorMessage;
}
