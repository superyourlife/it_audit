/*
 * <p>文件名称: TechRiskMetricDataTestPurposeResultVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.math.BigDecimal;

/** 指标真实数据测试中单个用途的取值结果。 */
@Data
@ApiModel("指标真实数据测试用途结果")
public class TechRiskMetricDataTestPurposeResultVo {
    @ApiModelProperty("用途：SCORE评分、STAT统计") private String purpose;
    @ApiModelProperty("取值处理类 Spring Bean Code") private String handlerCode;
    @ApiModelProperty("原始展示值") private String rawValue;
    @ApiModelProperty("原始值说明") private String valueDescription;
    @ApiModelProperty("统计度量类型：NUMBER、MATCH、RATIO、AVERAGE") private String measureType;
    @ApiModelProperty("统计数值") private BigDecimal numericValue;
    @ApiModelProperty("统计匹配标志") private Boolean matchedFlag;
    @ApiModelProperty("统计比例分子") private BigDecimal numeratorValue;
    @ApiModelProperty("统计比例分母") private BigDecimal denominatorValue;
    @ApiModelProperty("当前用途是否测试通过") private boolean success;
    @ApiModelProperty("当前用途失败原因") private String errorMessage;
}
