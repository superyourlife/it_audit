/*
 * <p>文件名称: TechRiskIdVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/** 按主键查询的通用入参。 */
@Data
@ApiModel("科技风险主键查询入参")
public class TechRiskIdVo {

    @NotBlank(message = "主键不能为空")
    @ApiModelProperty(value = "主键", required = true)
    private String id;

}
