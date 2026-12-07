/*
 * <p>文件名称: TechRiskMetricUsageQueryValidationTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** 指标用途查询条件校验测试。 */
class TechRiskMetricUsageQueryValidationTest {

    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    /** 验证查询条件只接受单一用途能力位。 */
    @Test
    void acceptsOnlySingleCapabilityMasks() {
        assertTrue(validator.validateValue(TechRiskMetricPageQueryVo.class,
                "usageMask", 1).isEmpty());
        assertTrue(validator.validateValue(TechRiskMetricPageQueryVo.class,
                "usageMask", 2).isEmpty());
        assertFalse(validator.validateValue(TechRiskMetricPageQueryVo.class,
                "usageMask", 0).isEmpty());
        assertFalse(validator.validateValue(TechRiskMetricPageQueryVo.class,
                "usageMask", 3).isEmpty());
    }
}
