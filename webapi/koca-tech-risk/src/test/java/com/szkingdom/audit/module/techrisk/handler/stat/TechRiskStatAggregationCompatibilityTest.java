package com.szkingdom.audit.module.techrisk.handler.stat;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TechRiskStatAggregationCompatibilityTest {

    @Test
    void acceptsOnlyTheAggregationAssignedToEachMeasureType() {
        assertDoesNotThrow(() -> TechRiskStatAggregationCompatibility.validate(
            TechRiskStatMeasureType.NUMBER, "SUM", "数值指标"));
        assertDoesNotThrow(() -> TechRiskStatAggregationCompatibility.validate(
            TechRiskStatMeasureType.NUMBER, "MAX", "最大值指标"));
        assertDoesNotThrow(() -> TechRiskStatAggregationCompatibility.validate(
            TechRiskStatMeasureType.NUMBER, "MIN", "最小值指标"));
        assertDoesNotThrow(() -> TechRiskStatAggregationCompatibility.validate(
            TechRiskStatMeasureType.NUMBER, "MEDIAN", "中位数指标"));
        assertDoesNotThrow(() -> TechRiskStatAggregationCompatibility.validate(
            TechRiskStatMeasureType.NUMBER, "DISTINCT_COUNT", "去重计数指标"));
        assertDoesNotThrow(() -> TechRiskStatAggregationCompatibility.validate(
            TechRiskStatMeasureType.MATCH, "MATCH_COUNT", "匹配指标"));
        assertDoesNotThrow(() -> TechRiskStatAggregationCompatibility.validate(
            TechRiskStatMeasureType.RATIO, "RATIO", "比例指标"));
        assertDoesNotThrow(() -> TechRiskStatAggregationCompatibility.validate(
            TechRiskStatMeasureType.AVERAGE, "AVERAGE", "数平均指标"));
        assertDoesNotThrow(() -> TechRiskStatAggregationCompatibility.validate(
            TechRiskStatMeasureType.AVERAGE, "WEIGHTED_AVERAGE", "大基数平均指标"));
        assertDoesNotThrow(() -> TechRiskStatAggregationCompatibility.validate(
            TechRiskStatMeasureType.DISTINCT_SET, "UNION_DISTINCT", "跨机构去重指标"));
        assertThrows(IllegalArgumentException.class, () -> TechRiskStatAggregationCompatibility.validate(
            TechRiskStatMeasureType.NUMBER, "RATIO", "错误指标"));
        // 跨机构去重只接受内容集合度量；数值处理器的 distinctValues 不保证是同一字段的内容。
        assertThrows(IllegalArgumentException.class, () -> TechRiskStatAggregationCompatibility.validate(
            TechRiskStatMeasureType.NUMBER, "UNION_DISTINCT", "错误去重指标"));
        assertThrows(IllegalArgumentException.class, () -> TechRiskStatAggregationCompatibility.validate(
            TechRiskStatMeasureType.DISTINCT_SET, "DISTINCT_COUNT", "错误集合指标"));
        assertThrows(IllegalArgumentException.class, () -> TechRiskStatAggregationCompatibility.validate(
            TechRiskStatMeasureType.DISTINCT_SET, "SUM", "错误集合求和指标"));
        assertThrows(IllegalArgumentException.class, () -> TechRiskStatAggregationCompatibility.validate(
            TechRiskStatMeasureType.NUMBER, "WEIGHTED_AVERAGE", "错误平均指标"));
    }
}
