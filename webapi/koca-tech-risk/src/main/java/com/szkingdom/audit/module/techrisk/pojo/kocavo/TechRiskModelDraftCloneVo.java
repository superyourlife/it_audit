/*
 * <p>文件名称: TechRiskModelDraftCloneVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
/** 基于历史版本复制草稿入参。 */
@Data
public class TechRiskModelDraftCloneVo {
    @NotBlank private String modelId;
    @NotBlank private String sourceVersionId;
    private String versionName;
    /** 版本迭代类型：MAJOR 或 MINOR；默认 MINOR。 */
    @Pattern(regexp = "(?i)MAJOR|MINOR", message = "版本迭代类型必须是MAJOR或MINOR")
    private String versionType;
}
