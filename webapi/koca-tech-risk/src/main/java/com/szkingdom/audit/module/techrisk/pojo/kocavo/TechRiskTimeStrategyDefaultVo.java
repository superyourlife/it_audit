/*
 * <p>文件名称: TechRiskTimeStrategyDefaultVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

@Data
@ApiModel("设置科技风险领域默认时间策略入参")
public class TechRiskTimeStrategyDefaultVo {

    @NotBlank(message = "时间策略主键不能为空")
    @ApiModelProperty(value = "时间策略主键", required = true)
    private String id;

}
