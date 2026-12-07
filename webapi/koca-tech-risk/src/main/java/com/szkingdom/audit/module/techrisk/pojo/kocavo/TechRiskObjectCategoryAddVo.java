/*
 * <p>文件名称: TechRiskObjectCategoryAddVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Data
@ApiModel("新增科技风险对象分类入参")
public class TechRiskObjectCategoryAddVo {

    @NotBlank(message = "领域主键不能为空")
    @ApiModelProperty(value = "领域主键", required = true)
    private String domainId;

    @ApiModelProperty("父级分类主键")
    private String parentId;

    @NotBlank(message = "对象分类名称不能为空")
    @Size(max = 100, message = "对象分类名称不能超过100个字符")
    @ApiModelProperty(value = "对象分类名称", required = true)
    private String categoryName;

    @Size(max = 64, message = "对象分类编码不能超过64个字符")
    @ApiModelProperty("对象分类编码；不填时按上级编码和分类名称自动生成")
    private String categoryCode;

    @ApiModelProperty("排序号")
    @Min(value = 0, message = "排序号不能小于0")
    private Integer sortNo;

    @ApiModelProperty("状态：1启用，0停用")
    @Pattern(regexp = "[01]", message = "状态只能是0或1")
    private String state;

}
