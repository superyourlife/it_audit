/*
 * <p>文件名称: TechRiskStatisticsCalculation.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import lombok.Data;
import org.springframework.util.Assert;

import java.util.Collections;
import java.util.List;

/** 统计引擎一次计算产生的机构明细、三级结果和整体状态。 */
@Data
public class TechRiskStatisticsCalculation {
    private List<TechRiskRunStat> details;
    private List<TechRiskRunStatResult> results;
    private String statisticsStatus;

    /** 返回指定策略/分组/指标的汇总结果。 */
    public TechRiskRunStatResult findSummaryResult(String summaryStrategyId, String summaryGroupId,
        String modelMetricId) {
        Assert.notNull(results, "统计结果不能为空");
        return results.stream().filter(item -> java.util.Objects.equals(summaryStrategyId,
                item.getSummaryStrategyId()))
            .filter(item -> java.util.Objects.equals(summaryGroupId, item.getSummaryGroupId()))
            .filter(item -> java.util.Objects.equals(modelMetricId, item.getModelMetricId()))
            .findFirst().orElseThrow(() -> new IllegalArgumentException("统计汇总结果不存在"));
    }

    /**
     * 按模型指标和范围定位汇总结果。
     *
     * @param modelMetricId 模型指标编号
     * @param scopeType 范围类型
     * @param scopeCode 范围编码
     * @return 唯一汇总结果
     */
    public TechRiskRunStatResult findResult(String modelMetricId, String scopeType, String scopeCode) {
        // 测试、持久化编排和后续查询均使用同一稳定业务键定位结果。
        return results.stream().filter(item -> modelMetricId.equals(item.getModelMetricId()))
            .filter(item -> scopeType.equals(item.getScopeType()))
            .filter(item -> scopeCode.equals(item.getScopeCode())).findFirst()
            .orElseThrow(() -> new IllegalArgumentException("统计汇总结果不存在"));
    }

    /**
     * 按模型指标和运行对象定位机构统计明细。
     *
     * @param modelMetricId 模型指标编号
     * @param runObjectId 运行对象编号
     * @return 唯一机构统计明细
     */
    public TechRiskRunStat findDetail(String modelMetricId, String runObjectId) {
        // 机构明细唯一约束与此业务键保持一致。
        Assert.notNull(details, "统计明细不能为空");
        return details.stream().filter(item -> modelMetricId.equals(item.getModelMetricId()))
            .filter(item -> runObjectId.equals(item.getRunObjectId())).findFirst()
            .orElseThrow(() -> new IllegalArgumentException("机构统计明细不存在"));
    }
}
