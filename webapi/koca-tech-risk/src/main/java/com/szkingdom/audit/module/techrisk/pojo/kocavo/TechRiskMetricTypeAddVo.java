/*
 * <p>文件名称: TechRiskMetricTypeAddVo.java</p>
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
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Data
@ApiModel("新增科技风险指标分类入参")
public class TechRiskMetricTypeAddVo {

    @NotBlank(message = "领域主键不能为空")
    @ApiModelProperty(value = "领域主键", required = true)
    private String domainId;

    @NotNull(message = "指标分类用途不能为空")
    @Min(value = 1, message = "指标分类用途不合法")
    @Max(value = 2, message = "指标分类用途不合法")
    @ApiModelProperty(value = "指标分类用途：1评分，2统计", required = true)
    private Integer typeUsage;

    @ApiModelProperty("父级分类主键")
    private String parentId;

    @NotBlank(message = "指标分类名称不能为空")
    @Size(max = 100, message = "指标分类名称不能超过100个字符")
    @ApiModelProperty(value = "指标分类名称", required = true)
    private String typeName;

    @Size(max = 64, message = "指标分类编码不能超过64个字符")
    @ApiModelProperty("指标分类编码；原型未填写时由系统自动生成")
    private String typeCode;

    @ApiModelProperty("排序号")
    @Min(value = 0, message = "排序号不能小于0")
    private Integer sortNo;

    @ApiModelProperty("状态：1启用，0停用")
    @Pattern(regexp = "[01]", message = "状态只能是0或1")
    private String state;

}
