/*
 * <p>文件名称: TechRiskRatingSegmentQueryVo.java</p>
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
@ApiModel("查询科技风险评级分段入参")
public class TechRiskRatingSegmentQueryVo {

    @NotBlank(message = "评级标准主键不能为空")
    @ApiModelProperty(value = "评级标准主键", required = true)
    private String standardId;

    @Size(max = 30, message = "评级名称不能超过30个字符")
    @ApiModelProperty("评级名称")
    private String gradeName;

}
