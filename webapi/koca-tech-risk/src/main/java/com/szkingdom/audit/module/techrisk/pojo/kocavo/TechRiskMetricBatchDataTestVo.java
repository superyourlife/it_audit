package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;

/** 指标真实数据批量测试入参。 */
@Data
@ApiModel("科技风险指标真实数据批量测试入参")
public class TechRiskMetricBatchDataTestVo {
    @NotBlank(message = "领域主键不能为空")
    @ApiModelProperty(value = "所属领域主键", required = true)
    private String domainId;

    @NotBlank(message = "对象主键不能为空")
    @ApiModelProperty(value = "领域对象主键", required = true)
    private String objectId;

    @NotBlank(message = "时间策略主键不能为空")
    @ApiModelProperty(value = "时间策略主键", required = true)
    private String timeStrategyId;

    @Valid
    @NotEmpty(message = "测试指标不能为空")
    @Size(max = 100, message = "单次最多测试100个指标")
    @ApiModelProperty(value = "待测试指标", required = true)
    private List<TechRiskMetricDataTestItemVo> metrics;
}
