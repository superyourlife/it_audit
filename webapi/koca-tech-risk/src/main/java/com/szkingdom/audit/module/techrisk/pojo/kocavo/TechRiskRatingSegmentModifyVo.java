/*
 * <p>文件名称: TechRiskRatingSegmentModifyVo.java</p>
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

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("修改科技风险评级分段入参")
public class TechRiskRatingSegmentModifyVo extends TechRiskRatingSegmentAddVo {

    @NotBlank(message = "评级分段主键不能为空")
    @ApiModelProperty(value = "评级分段主键", required = true)
    private String id;

}
