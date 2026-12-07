/*
 * <p>文件名称: TechRiskModelMetric.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskModelMetricSaveVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskScoreRuleSaveVo;
import lombok.Data;
import org.springframework.util.Assert;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** 模型版本中的指标不可变快照。 */
@Data
public class TechRiskModelMetric {
    /** 评分模式：参与评分。 */
    public static final String SCORE_MODE_SCORE = "SCORE";
    /** 评分模式：只取原始值、不评分，不计入总分和权重分母。 */
    public static final String SCORE_MODE_RAW_ONLY = "RAW_ONLY";

    private String id;
    private String tenantId;
    private String versionId;
    private String metricId;
    private String metricCode;
    private String metricName;
    /** 指标分类名称快照，历史版本展示不得依赖当前指标主档。 */
    private String categoryName;
    private String dataType;
    private String formulaContent;
    private BigDecimal weightValue;
    private Integer sortNo;
    private String emptyEnabled;
    private BigDecimal emptyScore;
    private String emptyColorValue;
    private String emptyVeto;
    private Integer metricUsage = 1;
    private String statAggType;
    private String displayUnit;
    private Integer decimalScale;
    private Integer statSortNo;
    private String statHandlerCode;
    private String statSourceType;
    private String referencedScoringMetricId;
    /** 评分模式：SCORE参与评分、RAW_ONLY只取原始值；仅对评分页签指标有意义。 */
    private String scoreMode = SCORE_MODE_SCORE;
    /** 是否在机构风险详情页展示：1展示、0不展示（输入项）。 */
    private String detailVisible = "1";
    /** 以下为指标主档元数据快照，详情页展示不得依赖当前主档。 */
    private String calcDesc;
    private String complianceRequirement;
    private String complianceValue;
    private String resultType;
    private String enumOptions;
    /** 指标描述快照；统计页签用作“整体风险情况”的统计值说明（决策 B18）。 */
    private String metricDesc;
    /** 分类排序号及一级分类快照，详情页按“一级分类→二级分类”分组。 */
    private Integer categorySortNo;
    private String parentCategoryName;
    private Integer parentCategorySortNo;
    private List<TechRiskScoreRule> rules = new ArrayList<>();

    /** 从强类型保存入参创建指标快照。 */
    public static TechRiskModelMetric create(String id, String tenantId, String versionId,
        TechRiskModelMetricSaveVo saveVo) {
        TechRiskModelMetric metric = new TechRiskModelMetric();
        metric.id = id; metric.tenantId = tenantId; metric.versionId = versionId;
        metric.metricId = saveVo.getMetricId(); metric.metricCode = saveVo.getMetricCode();
        metric.metricName = saveVo.getMetricName(); metric.dataType = saveVo.getDataType();
        metric.categoryName = saveVo.getCategoryName();
        metric.formulaContent = saveVo.getFormulaContent(); metric.weightValue = saveVo.getWeightValue();
        metric.sortNo = saveVo.getSortNo(); metric.emptyEnabled = saveVo.getEmptyEnabled() == null ? null
            : Boolean.TRUE.equals(saveVo.getEmptyEnabled()) ? "1" : "0";
        metric.emptyScore = saveVo.getEmptyScore(); metric.emptyVeto = saveVo.getEmptyVeto() == null ? null
            : Boolean.TRUE.equals(saveVo.getEmptyVeto()) ? "1" : "0";
        metric.emptyColorValue = saveVo.getEmptyColorValue();
        metric.metricUsage = saveVo.getMetricUsage() == null ? 1 : saveVo.getMetricUsage();
        metric.statAggType = saveVo.getStatAggType(); metric.displayUnit = saveVo.getDisplayUnit();
        metric.decimalScale = saveVo.getDecimalScale(); metric.statSortNo = saveVo.getStatSortNo();
        metric.statHandlerCode = saveVo.getStatHandlerCode();
        metric.statSourceType = saveVo.getStatSourceType();
        metric.referencedScoringMetricId = saveVo.getReferencedScoringMetricId();
        metric.scoreMode = saveVo.getScoreMode();
        metric.detailVisible = saveVo.getDetailVisible();
        metric.calcDesc = saveVo.getCalcDesc();
        metric.complianceRequirement = saveVo.getComplianceRequirement();
        metric.complianceValue = saveVo.getComplianceValue();
        metric.resultType = saveVo.getResultType();
        metric.enumOptions = saveVo.getEnumOptions();
        metric.metricDesc = saveVo.getMetricDesc();
        metric.categorySortNo = saveVo.getCategorySortNo();
        metric.parentCategoryName = saveVo.getParentCategoryName();
        metric.parentCategorySortNo = saveVo.getParentCategorySortNo();
        List<TechRiskScoreRuleSaveVo> saveRules = saveVo.getRules() == null
            ? java.util.Collections.emptyList() : saveVo.getRules();
        for (TechRiskScoreRuleSaveVo rule : saveRules) {
            metric.rules.add(TechRiskScoreRule.create(null, tenantId, id, rule));
        }
        metric.normalizeConfiguration();
        return metric;
    }

    /** 判断当前快照是否属于跑分页签。 */
    public boolean isScoreMetric() {
        return Integer.valueOf(1).equals(metricUsage);
    }

    /** 判断当前快照是否属于统计页签。 */
    public boolean isStatMetric() {
        return Integer.valueOf(2).equals(metricUsage);
    }

    /** 判断评分页签指标是否只取原始值、不参与评分。 */
    public boolean isRawOnly() {
        return isScoreMetric() && SCORE_MODE_RAW_ONLY.equals(scoreMode);
    }

    /** 判断指标是否真正参与评分、计入总分和权重分母。 */
    public boolean isScoring() {
        return isScoreMetric() && !isRawOnly();
    }

    /** 按用途清理不属于当前页签的配置。 */
    public void normalizeConfiguration() {
        Assert.isTrue(isScoreMetric() || isStatMetric(), "模型指标用途不合法");
        // 评分模式和详情页展示标记统一缺省值，只取值模式仅对评分页签有效。
        if (scoreMode == null || scoreMode.trim().isEmpty() || isStatMetric()) {
            scoreMode = SCORE_MODE_SCORE;
        }
        Assert.isTrue(SCORE_MODE_SCORE.equals(scoreMode) || SCORE_MODE_RAW_ONLY.equals(scoreMode),
            "评分模式不合法");
        detailVisible = "0".equals(detailVisible) ? "0" : "1";
        Assert.isTrue(TechRiskMetricResultType.isValid(resultType), "结果类型不合法");
        if (isScoreMetric()) {
            // 展示单位已改为指标主档元数据快照，评分页签也需要保留。
            statAggType = null;
            decimalScale = null;
            statSortNo = null;
            statHandlerCode = null;
            statSourceType = null;
            referencedScoringMetricId = null;
            if (isRawOnly()) {
                // 只取值指标不参与评分，清理权重、空值规则和评分规则，避免失效配置落库。
                weightValue = null;
                emptyEnabled = null;
                emptyScore = null;
                emptyColorValue = null;
                emptyVeto = null;
                rules = new ArrayList<>();
            }
        } else {
            weightValue = null;
            emptyEnabled = null;
            emptyScore = null;
            emptyColorValue = null;
            emptyVeto = null;
            rules = new ArrayList<>();
        }
    }

    /** 校验指标权重、空值得分和评分规则。 */
    public void validateConfiguration() {
        if (isStatMetric()) {
            Assert.hasText(statAggType, "统计聚合方式不能为空");
            Assert.isTrue("SUM".equals(statAggType) || "MAX".equals(statAggType)
                || "MIN".equals(statAggType) || "MEDIAN".equals(statAggType)
                || "MATCH_COUNT".equals(statAggType) || "RATIO".equals(statAggType)
                || "AVERAGE".equals(statAggType)
                || "WEIGHTED_AVERAGE".equals(statAggType)
                || "DISTINCT_COUNT".equals(statAggType)
                || "UNION_DISTINCT".equals(statAggType), "统计聚合方式不合法");
            Assert.notNull(decimalScale, "展示小数位不能为空");
            Assert.isTrue(decimalScale >= 0 && decimalScale <= 8, "展示小数位必须在0至8之间");
            return;
        }
        Assert.isTrue(isScoreMetric(), "模型指标用途不合法");
        if (isRawOnly()) {
            // 只取原始值的指标跳过权重和评分规则校验（决策25）。
            return;
        }
        Assert.notNull(weightValue, metricName + "：权重不能为空");
        Assert.isTrue(weightValue.compareTo(BigDecimal.ZERO) > 0, metricName + "：权重必须大于0");
        if ("1".equals(emptyEnabled)) {
            Assert.notNull(emptyScore, metricName + "：已启用空值规则，空值得分不能为空");
            validateScore(emptyScore, metricName + "：空值得分必须在0至100之间");
        }
        Assert.notEmpty(rules, metricName + "：至少配置一条评分规则");
        rules.forEach(TechRiskScoreRule::validateConfiguration);
    }

    /** 校验得分上下界。 */
    private void validateScore(BigDecimal score, String message) {
        Assert.isTrue(score.compareTo(BigDecimal.ZERO) >= 0
            && score.compareTo(new BigDecimal("100")) <= 0, message);
    }

    /**
     * 校验模型统计指标与版本汇总策略之间的统一配置约束。
     *
     * @param metrics 模型指标快照
     * @param summaryStrategies 模型版本汇总策略快照
     */
    public static void validateSummaryStrategyConfiguration(List<TechRiskModelMetric> metrics,
        List<TechRiskSummaryStrategy> summaryStrategies) {
        // 只有存在统计指标时才要求策略；纯评分模型允许策略列表为空。
        List<TechRiskModelMetric> effectiveMetrics = metrics == null
            ? java.util.Collections.emptyList() : metrics;
        boolean containsStatMetric = effectiveMetrics.stream()
            .anyMatch(TechRiskModelMetric::isStatMetric);
        if (containsStatMetric) {
            Assert.notEmpty(summaryStrategies, "统计模型至少配置一个启用的汇总策略");
            Assert.isTrue(summaryStrategies.stream().allMatch(TechRiskSummaryStrategy::isActive),
                "统计模型只能配置启用的汇总策略");
        }
    }

}
