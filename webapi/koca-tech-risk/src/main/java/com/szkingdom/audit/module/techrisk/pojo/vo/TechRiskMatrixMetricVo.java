/*
 * <p>文件名称: TechRiskMatrixMetricVo.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import lombok.Data;

/** 机构风险矩阵动态指标列。 */
@Data
public class TechRiskMatrixMetricVo {
    private String metricId;
    private String metricCode;
    private String metricName;
}
