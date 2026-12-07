/*
 * <p>文件名称: TechRiskModelIdVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;

/** 模型主键入参。 */
@Data
public class TechRiskModelIdVo {
    @NotBlank(message = "模型主键不能为空") private String modelId;
}
