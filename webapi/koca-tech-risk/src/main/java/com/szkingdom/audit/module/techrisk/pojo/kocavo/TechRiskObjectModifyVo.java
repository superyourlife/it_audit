/*
 * <p>文件名称: TechRiskObjectModifyVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("修改科技风险对象入参")
public class TechRiskObjectModifyVo extends TechRiskObjectAddVo {

    @NotBlank(message = "对象主键不能为空")
    @ApiModelProperty(value = "对象主键", required = true)
    private String id;

    @NotNull(message = "乐观锁版本不能为空")
    @ApiModelProperty(value = "乐观锁版本", required = true)
    private Integer revision;

}
