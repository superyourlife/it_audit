package com.szkingdom.audit.module.techrisk.pojo;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskScoreRuleSaveVo;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class TechRiskScoreRuleExpressionCompatibilityTest {

    @Test
    void createsDynamicRangeSnapshotAndKeepsNumericColumnsForConstants() {
        TechRiskScoreRuleSaveVo dynamicInput = range("MEDIAN * 0.5", "MEDIAN");
        TechRiskScoreRule dynamicRule = TechRiskScoreRule.create("R1", "T1", "M1", dynamicInput);

        assertEquals("MEDIAN * 0.5", dynamicRule.getLowerExpression());
        assertNull(dynamicRule.getLowerValue());
        assertEquals("MEDIAN", dynamicRule.getUpperExpression());

        TechRiskScoreRuleSaveVo constantInput = range("10.50", "20");
        TechRiskScoreRule constantRule = TechRiskScoreRule.create("R2", "T1", "M1", constantInput);
        assertEquals(new BigDecimal("10.5"), constantRule.getLowerValue());
        assertEquals("10.5", constantRule.getLowerExpression());
    }

    @Test
    void readsLegacyNumericBoundsAsEffectiveExpressions() {
        TechRiskScoreRule rule = new TechRiskScoreRule();
        rule.setLowerValue(new BigDecimal("10.50"));

        assertEquals("10.5", rule.getEffectiveLowerExpression());
        assertNull(rule.getEffectiveUpperExpression());
    }

    private TechRiskScoreRuleSaveVo range(String lowerExpression, String upperExpression) {
        TechRiskScoreRuleSaveVo input = new TechRiskScoreRuleSaveVo();
        input.setRuleType("RANGE");
        input.setLowerExpression(lowerExpression);
        input.setUpperExpression(upperExpression);
        input.setLowerInclusive(true);
        input.setUpperInclusive(false);
        input.setScoreValue(BigDecimal.TEN);
        input.setVetoFlag(false);
        input.setSortNo(1);
        return input;
    }
}
