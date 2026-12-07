package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.util.List;

@Data
@ApiModel("科技风险指标分类批量排序入参")
public class TechRiskMetricTypeSortVo {
    @NotBlank(message = "领域主键不能为空")
    @ApiModelProperty(value = "领域主键", required = true)
    private String domainId;

    @NotNull(message = "指标分类用途不能为空")
    @Min(value = 1, message = "指标分类用途不合法")
    @Max(value = 2, message = "指标分类用途不合法")
    @ApiModelProperty(value = "指标分类用途：1评分，2统计", required = true)
    private Integer typeUsage;

    @ApiModelProperty("同级分类的父级主键；顶级分类为空")
    private String parentId;

    @Valid
    @NotEmpty(message = "指标分类排序项不能为空")
    @ApiModelProperty(value = "同级分类排序项", required = true)
    private List<TechRiskMetricTypeSortItemVo> items;
}
