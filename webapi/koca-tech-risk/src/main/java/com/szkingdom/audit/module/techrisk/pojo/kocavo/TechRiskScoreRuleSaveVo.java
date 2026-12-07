/*
 * <p>文件名称: TechRiskScoreRuleSaveVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;

/** 模型评分规则保存入参。 */
@Data
public class TechRiskScoreRuleSaveVo {
    @NotBlank private String ruleType;
    private String operatorCode;
    private String matchValue;
    private BigDecimal lowerValue;
    private String lowerExpression;
    private Boolean lowerInclusive;
    private BigDecimal upperValue;
    private String upperExpression;
    private Boolean upperInclusive;
    @NotNull private BigDecimal scoreValue;
    @NotNull private Boolean vetoFlag;
    @NotNull private Integer sortNo;
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "规则颜色必须为六位十六进制色值")
    private String colorValue;
}
