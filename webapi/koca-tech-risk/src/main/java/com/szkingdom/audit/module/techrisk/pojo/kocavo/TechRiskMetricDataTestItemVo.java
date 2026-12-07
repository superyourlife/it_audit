package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

/** 批量指标真实数据测试单项入参。 */
@Data
@ApiModel("批量指标真实数据测试单项入参")
public class TechRiskMetricDataTestItemVo {
    @NotBlank(message = "指标主键不能为空")
    @ApiModelProperty(value = "指标主键", required = true)
    private String metricId;

    @NotNull(message = "乐观锁版本不能为空")
    @ApiModelProperty(value = "指标乐观锁版本", required = true)
    private Integer revision;
}
