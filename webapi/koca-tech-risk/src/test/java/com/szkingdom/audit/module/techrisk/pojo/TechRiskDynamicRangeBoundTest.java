package com.szkingdom.audit.module.techrisk.pojo;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TechRiskDynamicRangeBoundTest {

    @Test
    void calculatesAggregateVariablesAndIgnoresNullValues() {
        TechRiskMetricAggregateContext context = TechRiskMetricAggregateContext.from(
                Arrays.asList("10", null, "20", "40", "50"));

        assertEquals(new BigDecimal("30"), context.valueOf("AVG"));
        assertEquals(new BigDecimal("10"), context.valueOf("MIN"));
        assertEquals(new BigDecimal("50"), context.valueOf("MAX"));
        assertEquals(new BigDecimal("30"), context.valueOf("MEDIAN"));
    }

    @Test
    void calculatesEvenMedianFromMiddlePair() {
        TechRiskMetricAggregateContext context = TechRiskMetricAggregateContext.from(
                List.of("1", "2", "10", "20"));

        assertEquals(new BigDecimal("6"), context.valueOf("MEDIAN"));
    }

    @Test
    void rejectsNonNumericNonNullSample() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> TechRiskMetricAggregateContext.from(List.of("10", "无效值")));

        assertTrue(exception.getMessage().contains("无效值"));
    }

    @Test
    void resolvesAggregateArithmeticParenthesesAndUnarySigns() {
        TechRiskMetricAggregateContext context = TechRiskMetricAggregateContext.from(
                List.of("10", "20", "30"));

        TechRiskRangeBoundExpression expression =
                TechRiskRangeBoundExpression.parse("-(MEDIAN * -0.5) + 2");

        assertEquals(new BigDecimal("12"), expression.evaluate(context));
        assertEquals("- (MEDIAN * - 0.5) + 2", expression.getNormalizedExpression());
    }

    @Test
    void identifiesAndEvaluatesConstantExpressions() {
        TechRiskRangeBoundExpression expression = TechRiskRangeBoundExpression.parse("10 / 4");

        assertTrue(expression.isConstant());
        assertEquals(new BigDecimal("2.5"), expression.getConstantValue());
    }

    @Test
    void rejectsUnknownIdentifiersFunctionsInvalidSyntaxAndDirectZeroDivision() {
        assertThrows(IllegalArgumentException.class,
                () -> TechRiskRangeBoundExpression.parse("OTHER_METRIC * 2"));
        assertThrows(IllegalArgumentException.class,
                () -> TechRiskRangeBoundExpression.parse("ROUND(AVG, 2)"));
        assertThrows(IllegalArgumentException.class,
                () -> TechRiskRangeBoundExpression.parse("AVG +"));
        assertThrows(IllegalArgumentException.class,
                () -> TechRiskRangeBoundExpression.parse("AVG / 0"));
    }
}
