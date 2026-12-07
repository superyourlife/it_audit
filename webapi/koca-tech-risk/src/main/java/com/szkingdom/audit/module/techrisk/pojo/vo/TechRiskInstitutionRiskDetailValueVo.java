/*
 * <p>文件名称: TechRiskInstitutionRiskDetailValueVo.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import lombok.Data;

/** 机构风险详情：批次内单个机构单个指标的原始值。 */
@Data
public class TechRiskInstitutionRiskDetailValueVo {
    private String runObjectId;
    private String modelMetricId;
    private String rawValue;
    /** 单机构详情的最小记录值，独立于汇总原始值。 */
    private String singleValue;
    /** SUCCESS 或 FAILED。 */
    private String resultStatus;
}
