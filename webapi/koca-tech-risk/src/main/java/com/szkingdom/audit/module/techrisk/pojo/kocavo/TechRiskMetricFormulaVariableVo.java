/*
 * <p>文件名称: TechRiskMetricFormulaVariableVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** 公式试算变量入参。 */
@ApiModel("科技风险指标公式试算变量")
public class TechRiskMetricFormulaVariableVo {

    @NotBlank(message = "试算变量编码不能为空")
    @Size(max = 100, message = "试算变量编码不能超过100个字符")
    @ApiModelProperty(value = "指标编码", required = true)
    private String metricCode;

    @NotBlank(message = "试算变量数据类型不能为空")
    @Pattern(regexp = "NUMBER|STRING|BOOLEAN", message = "试算变量数据类型不合法")
    @ApiModelProperty(value = "数据类型：NUMBER、STRING、BOOLEAN", required = true)
    private String dataType;

    @ApiModelProperty("数值测试值")
    private BigDecimal numberValue;

    @Size(max = 4000, message = "字符串测试值不能超过4000个字符")
    @ApiModelProperty("字符串测试值")
    private String stringValue;

    @ApiModelProperty("布尔测试值")
    private Boolean booleanValue;

    /** @return 指标编码。 */
    public String getMetricCode() { return metricCode; }
    /** @param metricCode 指标编码。 */
    public void setMetricCode(String metricCode) { this.metricCode = metricCode; }
    /** @return 数据类型。 */
    public String getDataType() { return dataType; }
    /** @param dataType 数据类型。 */
    public void setDataType(String dataType) { this.dataType = dataType; }
    /** @return 数值测试值。 */
    public BigDecimal getNumberValue() { return numberValue; }
    /** @param numberValue 数值测试值。 */
    public void setNumberValue(BigDecimal numberValue) { this.numberValue = numberValue; }
    /** @return 字符串测试值。 */
    public String getStringValue() { return stringValue; }
    /** @param stringValue 字符串测试值。 */
    public void setStringValue(String stringValue) { this.stringValue = stringValue; }
    /** @return 布尔测试值。 */
    public Boolean getBooleanValue() { return booleanValue; }
    /** @param booleanValue 布尔测试值。 */
    public void setBooleanValue(Boolean booleanValue) { this.booleanValue = booleanValue; }
}
