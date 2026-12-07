/*
 * <p>文件名称: TechRiskSceneObjectVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;

@Data
@ApiModel("科技风险场景关联对象返回对象")
public class TechRiskSceneObjectVo {

    @ApiModelProperty("对象主键")
    @NotBlank(message = "对象主键不能为空")
    private String id;

    @ApiModelProperty("对象名称")
    @NotBlank(message = "对象名称不能为空")
    private String objectName;

    @ApiModelProperty("对象编码")
    @NotBlank(message = "对象编码不能为空")
    private String objectCode;

    @ApiModelProperty("对象分类主键")
    @NotBlank(message = "对象分类主键不能为空")
    private String categoryId;

    @ApiModelProperty("对象分类名称")
    private String categoryName;

}
