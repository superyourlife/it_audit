/*
 * <p>文件名称: TechRiskObjectAddVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

@Data
@ApiModel("新增科技风险对象入参")
public class TechRiskObjectAddVo {
    @NotBlank(message = "领域主键不能为空")
    @ApiModelProperty(value = "领域主键", required = true)
    private String domainId;
    @NotBlank(message = "对象分类主键不能为空")
    @ApiModelProperty(value = "对象分类主键", required = true)
    private String categoryId;
    @NotBlank(message = "对象名称不能为空")
    @Size(max = 200, message = "对象名称不能超过200个字符")
    @ApiModelProperty(value = "对象名称", required = true)
    private String objectName;
    @NotBlank(message = "对象编码不能为空")
    @Size(max = 100, message = "对象编码不能超过100个字符")
    @ApiModelProperty(value = "对象编码", required = true)
    private String objectCode;
    @NotBlank(message = "来源类型不能为空")
    @Pattern(regexp = "MANUAL|SYNC", message = "来源类型不合法")
    @ApiModelProperty(value = "来源类型", required = true)
    private String sourceType;
    @ApiModelProperty("来源标识")
    @Size(max = 100, message = "来源标识不能超过100个字符")
    private String sourceId;
    @ApiModelProperty("对象说明")
    @Size(max = 500, message = "对象说明不能超过500个字符")
    private String objectDesc;
    @ApiModelProperty("状态：1启用，0停用")
    @Pattern(regexp = "[01]", message = "状态只能是0或1")
    private String state;

}
