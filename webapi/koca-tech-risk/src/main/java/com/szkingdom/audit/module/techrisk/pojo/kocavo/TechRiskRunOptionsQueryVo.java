/*
 * <p>文件名称: TechRiskRunOptionsQueryVo.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
/** 查询模型运行选项入参。 */
@Data @ApiModel("查询模型运行选项入参")
public class TechRiskRunOptionsQueryVo {
    @NotBlank @ApiModelProperty("模型主键") private String modelId;
}
