/*
 * <p>文件名称: TechRiskModelMetricSaveVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import lombok.Data;

import javax.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** 模型指标快照保存入参。 */
@Data
public class TechRiskModelMetricSaveVo {
    @NotBlank private String metricId;
    @NotBlank private String metricCode;
    @NotBlank private String metricName;
    private String categoryName;
    @NotBlank private String dataType;
    private String formulaContent;
    private BigDecimal weightValue;
    private Integer sortNo;
    private Boolean emptyEnabled;
    private BigDecimal emptyScore;
    @Pattern(regexp = "^#[0-9A-Fa-f]{6}$", message = "空值规则颜色必须为六位十六进制色值")
    private String emptyColorValue;
    private Boolean emptyVeto;
    @Min(value = 1, message = "模型指标用途必须为1或2")
    @Max(value = 2, message = "模型指标用途必须为1或2")
    private Integer metricUsage = 1;
    @Pattern(regexp = "SUM|MAX|MIN|MEDIAN|MATCH_COUNT|RATIO|AVERAGE|WEIGHTED_AVERAGE|DISTINCT_COUNT|UNION_DISTINCT", message = "统计聚合方式不合法")
    private String statAggType;
    @jakarta.validation.constraints.Size(max = 32, message = "展示单位不能超过32个字符")
    private String displayUnit;
    @Min(value = 0, message = "展示小数位必须在0至8之间")
    @Max(value = 8, message = "展示小数位必须在0至8之间")
    private Integer decimalScale;
    @Min(value = 0, message = "统计展示顺序不能为负数")
    private Integer statSortNo;
    private String statHandlerCode;
    private String statSourceType;
    private String referencedScoringMetricId;
    /** 评分模式：SCORE参与评分、RAW_ONLY只取原始值不评分；由模型编辑器提交。 */
    @Pattern(regexp = "SCORE|RAW_ONLY", message = "评分模式不合法")
    private String scoreMode;
    // 以下字段由服务端在保存草稿时按指标主档固化，客户端提交的值会被覆盖。
    private String detailVisible;
    private String calcDesc;
    private String complianceRequirement;
    private String complianceValue;
    private String resultType;
    private String enumOptions;
    /** 指标描述快照，由服务端从主档固化，客户端提交值会被覆盖。 */
    private String metricDesc;
    private Integer categorySortNo;
    private String parentCategoryName;
    private Integer parentCategorySortNo;
    @Valid private List<TechRiskScoreRuleSaveVo> rules = new ArrayList<>();
}
