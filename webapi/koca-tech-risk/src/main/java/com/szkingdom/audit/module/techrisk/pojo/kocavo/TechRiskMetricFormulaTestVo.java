/*
 * <p>文件名称: TechRiskMetricFormulaTestVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import javax.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.util.List;

/** 公式试算入参。 */
@ApiModel("科技风险指标公式试算入参")
public class TechRiskMetricFormulaTestVo {

    @NotBlank(message = "领域主键不能为空")
    @ApiModelProperty(value = "领域主键", required = true)
    private String domainId;

    @NotBlank(message = "指标编码不能为空")
    @Size(max = 100, message = "指标编码不能超过100个字符")
    @ApiModelProperty(value = "当前指标编码", required = true)
    private String metricCode;

    @ApiModelProperty(value = "指标用途：1参与评分、2参与统计", required = true)
    private Integer metricUsage;

    @NotBlank(message = "运算公式不能为空")
    @Size(max = 4000, message = "运算公式不能超过4000个字符")
    @ApiModelProperty(value = "待试算公式", required = true)
    private String formulaContent;

    @Valid
    @NotNull(message = "试算变量列表不能为空")
    @Size(max = 100, message = "试算变量不能超过100个")
    @ApiModelProperty(value = "试算变量", required = true)
    private List<TechRiskMetricFormulaVariableVo> variables;

    /** @return 领域主键。 */
    public String getDomainId() { return domainId; }
    /** @param domainId 领域主键。 */
    public void setDomainId(String domainId) { this.domainId = domainId; }
    /** @return 当前指标编码。 */
    public String getMetricCode() { return metricCode; }
    /** @param metricCode 当前指标编码。 */
    public void setMetricCode(String metricCode) { this.metricCode = metricCode; }
    /** @return 指标用途。 */
    public Integer getMetricUsage() { return metricUsage; }
    /** @param metricUsage 指标用途。 */
    public void setMetricUsage(Integer metricUsage) { this.metricUsage = metricUsage; }
    /** @return 待试算公式。 */
    public String getFormulaContent() { return formulaContent; }
    /** @param formulaContent 待试算公式。 */
    public void setFormulaContent(String formulaContent) { this.formulaContent = formulaContent; }
    /** @return 试算变量。 */
    public List<TechRiskMetricFormulaVariableVo> getVariables() { return variables; }
    /** @param variables 试算变量。 */
    public void setVariables(List<TechRiskMetricFormulaVariableVo> variables) {
        this.variables = variables;
    }
}
