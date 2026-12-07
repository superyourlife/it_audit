/*
 * <p>文件名称: TechRiskMetricDataTestVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** 指标真实数据获取测试入参。 */
@Data
@ApiModel("科技风险指标真实数据测试入参")
public class TechRiskMetricDataTestVo {
    @NotBlank(message = "指标主键不能为空")
    @ApiModelProperty(value = "指标主键", required = true)
    private String metricId;

    @NotBlank(message = "对象主键不能为空")
    @ApiModelProperty(value = "领域对象主键", required = true)
    private String objectId;

    @NotBlank(message = "时间策略主键不能为空")
    @ApiModelProperty(value = "时间策略主键", required = true)
    private String timeStrategyId;

    @NotNull(message = "乐观锁版本不能为空")
    @ApiModelProperty(value = "指标乐观锁版本", required = true)
    private Integer revision;
}
