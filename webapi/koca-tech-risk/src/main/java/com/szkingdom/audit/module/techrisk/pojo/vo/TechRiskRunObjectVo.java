/*
 * <p>文件名称: TechRiskRunObjectVo.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import lombok.Data;

import java.math.BigDecimal;
/** 批次对象评分结果。 */
@Data public class TechRiskRunObjectVo {
    private String id; private String objectId; private String objectName; private String objectCode;
    private BigDecimal rawWeightedScore; private BigDecimal finalScore; private String rating; private String gradeColor;
    private Boolean vetoFlag;
}
