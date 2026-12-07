/*
 * <p>文件名称: TechRiskStatAggregationCompatibility.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.handler.stat;

import org.springframework.util.Assert;

/** 统计处理器度量类型与模型聚合方式的统一兼容性规则。 */
public final class TechRiskStatAggregationCompatibility {
    /** 工具类不允许实例化。 */
    private TechRiskStatAggregationCompatibility() {
    }

    /**
     * 校验统计处理器度量类型和模型聚合方式严格匹配。
     *
     * @param measureType 处理器度量类型
     * @param aggregationType 模型聚合方式
     * @param metricName 指标名称
     */
    public static void validate(TechRiskStatMeasureType measureType, String aggregationType,
        String metricName) {
        // 第一步：处理器必须声明稳定度量协议。
        Assert.notNull(measureType, metricName + "：统计处理器未声明度量类型");
        // 第二步：强类型度量只允许对应聚合方式，保存、发布和运行共用此规则。
        String expected = switch (measureType) {
            case NUMBER -> aggregationType;
            case MATCH -> "MATCH_COUNT";
            case RATIO -> "RATIO";
            case AVERAGE -> aggregationType;
            case DISTINCT_SET -> "UNION_DISTINCT";
        };
        if (measureType == TechRiskStatMeasureType.AVERAGE) {
            Assert.isTrue("AVERAGE".equals(aggregationType)
                    || "WEIGHTED_AVERAGE".equals(aggregationType),
                metricName + "：AVERAGE统计处理器只能使用数平均或大基数平均");
            return;
        }
        if (measureType == TechRiskStatMeasureType.NUMBER) {
            Assert.isTrue("SUM".equals(aggregationType) || "MAX".equals(aggregationType)
                    || "MIN".equals(aggregationType) || "MEDIAN".equals(aggregationType)
                    || "DISTINCT_COUNT".equals(aggregationType),
                metricName + "：NUMBER统计处理器只能使用SUM、MAX、MIN、MEDIAN或DISTINCT_COUNT聚合");
            return;
        }
        Assert.isTrue(expected.equals(aggregationType), metricName + "：" + measureType
            + "统计处理器只能使用" + expected + "聚合");
    }
}
