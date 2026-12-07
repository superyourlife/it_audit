/*
 * <p>文件名称: TechRiskMetricDataTestResultVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.List;

/** 指标真实数据获取测试结果。 */
@Data
@ApiModel("科技风险指标真实数据测试结果")
public class TechRiskMetricDataTestResultVo {
    @ApiModelProperty("指标主键") private String metricId;
    @ApiModelProperty("指标数据类型") private String dataType;
    @ApiModelProperty("本次真实数据值") private String rawValue;
    @ApiModelProperty("本次真实数据值说明") private String valueDescription;
    @ApiModelProperty("验证状态") private String verifyStatus;
    @ApiModelProperty("更新后的乐观锁版本") private Integer revision;
    @ApiModelProperty("评分与统计用途的独立取值结果")
    private List<TechRiskMetricDataTestPurposeResultVo> purposeResults;
}
