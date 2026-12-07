package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TechRiskMetricCodeValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void metricCodeAllowsCharactersOutsideUppercaseIdentifierFormat() {
        String metricCode = "指标-code.01";

        assertMetricCodeAccepted(TechRiskMetricAddVo.class, metricCode);
        assertMetricCodeAccepted(TechRiskMetricModifyVo.class, metricCode);
        assertMetricCodeAccepted(TechRiskMetricFormulaValidateVo.class, metricCode);
        assertMetricCodeAccepted(TechRiskMetricFormulaTestVo.class, metricCode);
        assertMetricCodeAccepted(TechRiskMetricFormulaVariableVo.class, metricCode);
    }

    @Test
    void metricCodeStillRejectsBlankAndMoreThanOneHundredCharacters() {
        assertMetricCodeRejected(TechRiskMetricAddVo.class, " ");
        assertMetricCodeRejected(TechRiskMetricAddVo.class, "A".repeat(101));
    }

    private <T> void assertMetricCodeAccepted(Class<T> targetType, String metricCode) {
        Set<ConstraintViolation<T>> violations = validator.validateValue(targetType,
            "metricCode", metricCode);
        assertTrue(violations.isEmpty(), () -> targetType.getSimpleName()
            + " 不应再限制指标编码格式：" + violations);
    }

    private <T> void assertMetricCodeRejected(Class<T> targetType, String metricCode) {
        Set<ConstraintViolation<T>> violations = validator.validateValue(targetType,
            "metricCode", metricCode);
        assertFalse(violations.isEmpty(), () -> targetType.getSimpleName()
            + " 仍应校验指标编码必填和长度");
    }
}
