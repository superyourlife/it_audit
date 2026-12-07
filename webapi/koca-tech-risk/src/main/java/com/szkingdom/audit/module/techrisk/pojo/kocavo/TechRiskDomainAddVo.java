/*
 * <p>文件名称: TechRiskDomainAddVo.java</p>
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
@ApiModel("新增科技风险领域入参")
public class TechRiskDomainAddVo {
    @NotBlank(message = "领域名称不能为空")
    @Size(max = 100, message = "领域名称不能超过100个字符")
    @ApiModelProperty(value = "领域名称", required = true)
    private String domainName;
    @NotBlank(message = "领域编码不能为空")
    @Size(max = 64, message = "领域编码不能超过64个字符")
    @ApiModelProperty(value = "领域编码", required = true)
    private String domainCode;
    @ApiModelProperty("领域说明")
    @Size(max = 500, message = "领域说明不能超过500个字符")
    private String domainDesc;

    @ApiModelProperty("状态：1启用，0停用")
    @Pattern(regexp = "[01]", message = "状态只能是0或1")
    private String state;

}
