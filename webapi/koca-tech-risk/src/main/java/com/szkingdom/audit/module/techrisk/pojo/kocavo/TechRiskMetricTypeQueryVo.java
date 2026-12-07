/*
 * <p>文件名称: TechRiskMetricTypeQueryVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

@Data
@ApiModel("科技风险指标分类查询入参")
public class TechRiskMetricTypeQueryVo {

    @ApiModelProperty("所属领域主键")
    private String domainId;

    @NotNull(message = "指标分类用途不能为空")
    @Min(value = 1, message = "指标分类用途不合法")
    @Max(value = 2, message = "指标分类用途不合法")
    @ApiModelProperty(value = "指标分类用途：1评分，2统计", required = true)
    private Integer typeUsage;

    @ApiModelProperty("父级分类主键")
    private String parentId;

    @ApiModelProperty("关键词，匹配分类名称或编码")
    private String keyword;

    @ApiModelProperty("状态：1启用，0停用")
    @Pattern(regexp = "[01]", message = "状态只能是0或1")
    private String state;

}
