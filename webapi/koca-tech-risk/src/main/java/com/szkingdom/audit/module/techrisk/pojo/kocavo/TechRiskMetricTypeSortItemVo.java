package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
@ApiModel("科技风险指标分类排序项")
public class TechRiskMetricTypeSortItemVo {
    @NotBlank(message = "指标分类主键不能为空")
    @ApiModelProperty(value = "指标分类主键", required = true)
    private String id;

    @NotNull(message = "乐观锁版本不能为空")
    @ApiModelProperty(value = "指标分类乐观锁版本", required = true)
    private Integer revision;

    @NotNull(message = "排序号不能为空")
    @Min(value = 1, message = "排序号必须大于0")
    @ApiModelProperty(value = "排序号", required = true)
    private Integer sortNo;
}
