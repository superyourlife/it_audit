/*
 * <p>文件名称: TechRiskRunScore.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import lombok.Data;

import java.math.BigDecimal;

/** 单个运行对象的指标评分明细。 */
@Data
public class TechRiskRunScore {
    private String id;
    private String tenantId;
    private String runObjectId;
    private String modelMetricId;
    private String metricCode;
    private String metricName;
    private String categoryName;
    private String rawValue;
    /** 单机构详情的最小记录值，独立于汇总原始值。 */
    private String singleValue;
    private BigDecimal scoreValue;
    private BigDecimal weightValue;
    private BigDecimal weightedScore;
    private String matchedRule;
    private String scoreColor;
    private String vetoFlag;
    private Integer sortNo;
    private String resultStatus;

    /** 创建已匹配规则的指标评分明细。 */
    public static TechRiskRunScore scored(TechRiskModelMetric metric, String rawValue,
        BigDecimal score, BigDecimal weightedScore, String matchedRule, String scoreColor,
        boolean veto) {
        // 第一步：保留指标快照及原始取值，确保结果可追溯。
        TechRiskRunScore result = new TechRiskRunScore();
        result.modelMetricId = metric.getId(); result.metricCode = metric.getMetricCode();
        result.metricName = metric.getMetricName(); result.rawValue = rawValue;
        result.categoryName = metric.getCategoryName();
        result.weightValue = metric.getWeightValue(); result.sortNo = metric.getSortNo();
        // 第二步：记录评分、归一化加权分、命中规则和否决结果。
        result.scoreValue = score; result.weightedScore = weightedScore;
        result.matchedRule = matchedRule; result.scoreColor = scoreColor;
        result.vetoFlag = veto ? "1" : "0";
        result.resultStatus = "SUCCESS";
        return result;
    }

    /**
     * 创建只取原始值、不评分的指标明细（决策25）。
     *
     * @param metric 模型指标快照
     * @param rawValue 原始值
     * @param valueDescription 处理器提供的取值说明，可为空
     * @return 不含得分、权重分和颜色的明细
     */
    public static TechRiskRunScore rawOnly(TechRiskModelMetric metric, String rawValue,
        String valueDescription) {
        TechRiskRunScore result = scored(metric, rawValue, null, null,
            valueDescription == null || valueDescription.trim().isEmpty() ? null
                : "取值说明：" + valueDescription, null, false);
        result.weightValue = null;
        return result;
    }

    /**
     * 创建保留原权重口径的失败指标零分明细。
     *
     * @param metric 模型指标快照
     * @param rawValue 已取得的原始值
     * @return 失败指标明细
     */
    public static TechRiskRunScore failed(TechRiskModelMetric metric, String rawValue) {
        return failed(metric, rawValue, null);
    }

    /** 创建带对象级运行错误原因的失败指标明细。 */
    public static TechRiskRunScore failed(TechRiskModelMetric metric, String rawValue,
        String errorMessage) {
        // 失败指标不携带重复错误文本，只通过状态和零分供结果页识别。
        boolean rawOnly = metric.isRawOnly();
        TechRiskRunScore result = scored(metric, rawValue, rawOnly ? null : BigDecimal.ZERO,
            rawOnly ? null : BigDecimal.ZERO, errorMessage, null, false);
        result.resultStatus = "FAILED";
        return result;
    }

    /** 绑定评分明细的持久化身份和所属运行对象。 */
    public void bindPersistence(String id, String tenantId, String runObjectId) {
        // 一次绑定批量申请的主键、可信租户和运行对象外键。
        this.id = id; this.tenantId = tenantId; this.runObjectId = runObjectId;
    }

}
