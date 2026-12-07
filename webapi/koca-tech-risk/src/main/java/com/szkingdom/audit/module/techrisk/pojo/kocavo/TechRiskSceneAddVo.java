/*
 * <p>文件名称: TechRiskSceneAddVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.List;

@Data
@ApiModel("新增科技风险场景入参")
public class TechRiskSceneAddVo {

    @NotBlank(message = "领域主键不能为空")
    @ApiModelProperty(value = "领域主键", required = true)
    private String domainId;

    @NotBlank(message = "场景名称不能为空")
    @Size(max = 100, message = "场景名称不能超过100个字符")
    @ApiModelProperty(value = "场景名称", required = true)
    private String sceneName;

    @ApiModelProperty("场景说明")
    @Size(max = 500, message = "场景说明不能超过500个字符")
    private String sceneDesc;

    @NotEmpty(message = "场景至少包含一个对象")
    @ApiModelProperty(value = "对象主键列表", required = true)
    private List<@NotBlank(message = "对象主键不能为空") String> objectIds;

    @ApiModelProperty("状态：1启用，0停用")
    @Pattern(regexp = "[01]", message = "状态只能是0或1")
    private String state;

}
