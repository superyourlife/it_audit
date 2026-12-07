/*
 * <p>文件名称: TechRiskModelDraftSaveVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import lombok.Data;

import javax.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** 模型完整草稿保存入参。 */
@Data
public class TechRiskModelDraftSaveVo {
    @NotBlank private String modelId;
    @NotBlank private String modelName;
    @NotBlank private String modelCode;
    private String modelDesc;
    @NotBlank private String domainId;
    private String versionId;
    private String versionNo;
    /** 版本迭代类型：MAJOR 或 MINOR；首次保存默认 MINOR。 */
    @Pattern(regexp = "(?i)MAJOR|MINOR", message = "版本迭代类型必须是MAJOR或MINOR")
    private String versionType;
    private String versionName;
    @NotBlank private String timeStrategyId;
    private String ratingStandardId;
    @DecimalMin(value = "0", inclusive = false, message = "总得分必须大于0")
    private BigDecimal totalScore;
    /** 模型版本统一配置的有序汇总策略主键。 */
    private List<String> summaryStrategyIds = new ArrayList<>();
    @Valid @NotEmpty private List<TechRiskModelMetricSaveVo> metrics;
}
