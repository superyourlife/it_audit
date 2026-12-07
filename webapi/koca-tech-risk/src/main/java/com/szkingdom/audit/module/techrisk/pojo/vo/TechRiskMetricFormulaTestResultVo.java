/*
 * <p>文件名称: TechRiskMetricFormulaTestResultVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetricFormulaEvaluator;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;

import java.math.BigDecimal;

/** 公式试算结果。 */
@ApiModel("科技风险指标公式试算结果")
public class TechRiskMetricFormulaTestResultVo {

    @ApiModelProperty("结果类型：NUMBER、STRING、BOOLEAN、NULL")
    private String resultType;

    @ApiModelProperty("数值结果")
    private BigDecimal numberResult;

    @ApiModelProperty("字符串结果")
    private String stringResult;

    @ApiModelProperty("布尔结果")
    private Boolean booleanResult;

    @ApiModelProperty("变量代入过程")
    private String substitution;

    /** @return 结果类型。 */
    public String getResultType() { return resultType; }
    /** @param resultType 结果类型。 */
    public void setResultType(String resultType) { this.resultType = resultType; }
    /** @return 数值结果。 */
    public BigDecimal getNumberResult() { return numberResult; }
    /** @param numberResult 数值结果。 */
    public void setNumberResult(BigDecimal numberResult) { this.numberResult = numberResult; }
    /** @return 字符串结果。 */
    public String getStringResult() { return stringResult; }
    /** @param stringResult 字符串结果。 */
    public void setStringResult(String stringResult) { this.stringResult = stringResult; }
    /** @return 布尔结果。 */
    public Boolean getBooleanResult() { return booleanResult; }
    /** @param booleanResult 布尔结果。 */
    public void setBooleanResult(Boolean booleanResult) { this.booleanResult = booleanResult; }
    /** @return 变量代入过程。 */
    public String getSubstitution() { return substitution; }
    /** @param substitution 变量代入过程。 */
    public void setSubstitution(String substitution) { this.substitution = substitution; }

    /**
     * 从领域执行结果创建接口结果。
     *
     * @param result 领域执行结果
     * @param substitution 变量代入过程
     * @return 强类型接口结果
     */
    public static TechRiskMetricFormulaTestResultVo from(
        TechRiskMetricFormulaEvaluator.EvaluationResult result, String substitution) {
        TechRiskMetricFormulaTestResultVo resultVo = new TechRiskMetricFormulaTestResultVo();
        resultVo.setResultType(result.getResultType());
        resultVo.setNumberResult(result.getNumberValue());
        resultVo.setStringResult(result.getStringValue());
        resultVo.setBooleanResult(result.getBooleanValue());
        resultVo.setSubstitution(substitution);
        return resultVo;
    }
}
