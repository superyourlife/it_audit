/*
 * <p>文件名称: TechRiskModelVersionSnapshot.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import lombok.Data;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 执行时使用的不可变模型版本快照聚合。 */
@Data
public class TechRiskModelVersionSnapshot {
    private String versionId;
    private String modelId;
    private String ratingStandardId;
    private BigDecimal totalScore;
    private List<TechRiskModelMetric> metrics = new ArrayList<>();
    private List<TechRiskMetric> metricSources = new ArrayList<>();
    private List<TechRiskRatingSegment> ratingSegments = new ArrayList<>();
    /** 执行时使用的有序汇总策略快照。 */
    private List<TechRiskSummaryStrategy> summaryStrategies = Collections.emptyList();

    /**
     * 以防御性副本绑定模型版本汇总策略，防止执行过程中外部修改顺序。
     *
     * @param strategies 模型版本汇总策略快照
     */
    public void setSummaryStrategies(List<TechRiskSummaryStrategy> strategies) {
        this.summaryStrategies = Collections.unmodifiableList(new ArrayList<>(
            strategies == null ? Collections.emptyList() : strategies));
    }
}
