/*
 * <p>文件名称: TechRiskMetricFormulaValidateVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
@ApiModel("科技风险指标公式校验入参")
public class TechRiskMetricFormulaValidateVo {

    @NotBlank(message = "领域主键不能为空")
    @ApiModelProperty(value = "领域主键", required = true)
    private String domainId;

    @NotBlank(message = "指标编码不能为空")
    @Size(max = 100, message = "指标编码不能超过100个字符")
    @ApiModelProperty(value = "当前指标编码", required = true)
    private String metricCode;

    @ApiModelProperty(value = "指标用途：1参与评分、2参与统计")
    private Integer metricUsage;

    @NotBlank(message = "运算公式不能为空")
    @Size(max = 2000, message = "运算公式不能超过2000个字符")
    @ApiModelProperty(value = "运算公式", required = true)
    private String formulaContent;

}
