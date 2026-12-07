/*
 * <p>文件名称: TechRiskStatisticsEngine.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service;

import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasure;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModelMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunObject;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunStat;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunStatResult;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunSummaryGroup;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunSummaryMember;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunSummaryStrategy;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskStatisticsCalculation;

import java.util.List;

/** 机构统计明细和机构、辖区、行业三级结果计算接口。 */
public interface TechRiskStatisticsEngine {
    /**
     * 将机构级强类型度量转换为明细并执行三级汇总。
     *
     * @param batchId 批次编号
     * @param tenantId 租户编号
     * @param metrics 模型统计指标快照
     * @param objects 批次机构快照
     * @param measures 统计处理器度量
     * @return 一次完整统计计算结果
     */
    TechRiskStatisticsCalculation calculate(String batchId, String tenantId,
        List<TechRiskModelMetric> metrics, List<TechRiskRunObject> objects,
        List<TechRiskStatMeasure> measures);

    /**
     * 在一次批次执行中按所有策略/分组生成汇总结果。机构明细只生成一次，避免多策略重复写入。
     *
     * @param batchId 批次编号
     * @param tenantId 租户编号
     * @param metrics 统计指标快照
     * @param objects 批次对象快照
     * @param measures 机构级统计度量
     * @param strategies 批次策略快照（已按模型配置顺序排列）
     * @param groups 批次分组快照
     * @param members 批次分组成员快照
     * @return 包含一次机构明细及全部策略结果的计算结果
     */
    default TechRiskStatisticsCalculation calculateWithSummaryStrategies(String batchId,
        String tenantId, List<TechRiskModelMetric> metrics, List<TechRiskRunObject> objects,
        List<TechRiskStatMeasure> measures, List<TechRiskRunSummaryStrategy> strategies,
        List<TechRiskRunSummaryGroup> groups, List<TechRiskRunSummaryMember> members) {
        throw new UnsupportedOperationException("统计引擎未实现多汇总策略计算");
    }

    /** 使用隐藏统计依赖参与计算，但不生成其持久化明细和展示结果。 */
    default TechRiskStatisticsCalculation calculateWithSummaryStrategies(String batchId,
        String tenantId, List<TechRiskModelMetric> metrics,
        List<TechRiskModelMetric> dependencyMetrics, List<TechRiskRunObject> objects,
        List<TechRiskStatMeasure> measures, List<TechRiskRunSummaryStrategy> strategies,
        List<TechRiskRunSummaryGroup> groups, List<TechRiskRunSummaryMember> members) {
        return calculateWithSummaryStrategies(batchId, tenantId, metrics, objects, measures,
            strategies, groups, members);
    }

    /**
     * 使用已生成的机构统计明细计算一个策略下的分组结果，供批次编排和单元测试使用。
     */
    default TechRiskStatisticsCalculation calculateSummaryStrategy(String batchId, String tenantId,
        TechRiskRunSummaryStrategy strategy, TechRiskRunSummaryGroup group,
        List<TechRiskRunSummaryMember> members, List<TechRiskModelMetric> metrics,
        List<TechRiskRunStat> runStats) {
        throw new UnsupportedOperationException("统计引擎未实现汇总策略计算");
    }

    /**
     * 用落库的机构统计明细对任意一组机构重算全部指标（整体风险情况页按筛选范围查询时使用）。
     *
     * @param metrics 批次模型版本的统计指标快照（含公式依赖）
     * @param details 范围内机构的统计明细
     * @param scopeType 结果范围类型，例如 SCOPE、ORG
     * @param scopeCode 结果范围编码
     * @param scopeName 结果范围名称
     * @return 每个指标一条结果
     */
    default List<TechRiskRunStatResult> calculateScope(List<TechRiskModelMetric> metrics,
        List<TechRiskRunStat> details, String scopeType, String scopeCode, String scopeName) {
        throw new UnsupportedOperationException("统计引擎未实现按范围重算");
    }
}
