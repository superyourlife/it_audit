/*
 * <p>文件名称: TechRiskMetricUsageTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricAddVo;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TechRiskMetricUsageTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void acceptsSeparatedScoreAndStatUsage() {
        assertUsageAccepted(1);
        assertUsageAccepted(2);
    }

    @Test
    void rejectsMissingOrUnsupportedUsage() {
        assertUsageRejected(null);
        assertUsageRejected(0);
        assertUsageRejected(3);
        assertUsageRejected(4);
    }

    @Test
    void exposesUsageCapabilityWithoutDuplicatingBitwiseRules() {
        assertTrue(TechRiskMetricUsage.supportsScore(1));
        assertFalse(TechRiskMetricUsage.supportsStat(1));
        assertFalse(TechRiskMetricUsage.supportsScore(2));
        assertTrue(TechRiskMetricUsage.supportsStat(2));
        assertFalse(TechRiskMetricUsage.supportsScore(3));
        assertFalse(TechRiskMetricUsage.supportsStat(3));
        assertEquals("用途不合法", TechRiskMetricUsage.displayName(3));
    }

    private void assertUsageAccepted(Integer metricUsage) {
        Set<ConstraintViolation<TechRiskMetricAddVo>> violations = validator.validateValue(
            TechRiskMetricAddVo.class, "metricUsage", metricUsage);
        assertTrue(violations.isEmpty(), () -> "合法指标用途不应被拒绝：" + violations);
    }

    private void assertUsageRejected(Integer metricUsage) {
        Set<ConstraintViolation<TechRiskMetricAddVo>> violations = validator.validateValue(
            TechRiskMetricAddVo.class, "metricUsage", metricUsage);
        assertFalse(violations.isEmpty(), () -> "指标用途必须且只能为1或2");
    }
}
