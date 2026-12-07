/*
 * <p>文件名称: TechRiskObjectSyncVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Data
@ApiModel("科技风险对象同步入参")
public class TechRiskObjectSyncVo {

    @NotBlank(message = "领域主键不能为空")
    @ApiModelProperty(value = "领域主键", required = true)
    private String domainId;

    @NotBlank(message = "同步处理类不能为空")
    @Size(max = 100, message = "同步处理类不能超过100个字符")
    @ApiModelProperty(value = "Spring IoC Bean 名称", required = true)
    private String handlerCode;

}
