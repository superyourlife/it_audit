/*
 * <p>文件名称: TechRiskModelAddVo.java</p>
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

/**
 * 新增科技风险模型入参。
 */
@Data
@ApiModel("新增科技风险模型")
public class TechRiskModelAddVo {
    @NotBlank(message = "所属领域不能为空")
    @ApiModelProperty(required = true)
    private String domainId;
    @NotBlank(message = "模型名称不能为空")
    @Size(max = 200)
    @ApiModelProperty(required = true)
    private String modelName;
    @NotBlank(message = "模型编码不能为空")
    @Size(max = 100)
    @ApiModelProperty(required = true)
    private String modelCode;
    @Size(max = 1000)
    @ApiModelProperty("模型说明")
    private String modelDesc;
}
