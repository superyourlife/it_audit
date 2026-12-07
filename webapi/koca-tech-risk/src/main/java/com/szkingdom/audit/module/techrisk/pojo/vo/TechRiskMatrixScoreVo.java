/*
 * <p>文件名称: TechRiskMatrixScoreVo.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import lombok.Data;

import java.math.BigDecimal;

/** 机构风险矩阵中的单项跑分。 */
@Data
public class TechRiskMatrixScoreVo {
    private String runObjectId;
    private String metricId;
    private BigDecimal score;
    private String colorValue;
}
