package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskModelMetric;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** 模型正式运行阶段纯数字指标公式测试。 */
class TechRiskScoringEngineNumericFormulaTest {

    /** 正式评分公式必须按模型指标池识别纯数字指标代码。 */
    @Test
    void evaluatesNumericCodesFromModelMetricPool() {
        TechRiskScoringEngineImpl engine = new TechRiskScoringEngineImpl(Map.of());
        TechRiskModelMetric numerator = metric("1020202", null);
        TechRiskModelMetric denominator = metric("1020201", null);
        TechRiskModelMetric formula = metric("200", "1020202 / 1020201");
        Map<String, TechRiskModelMetric> metricIndex = new LinkedHashMap<>();
        metricIndex.put("1020202", numerator);
        metricIndex.put("1020201", denominator);
        metricIndex.put("200", formula);

        String result = ReflectionTestUtils.invokeMethod(engine, "evaluateFormula", formula,
            metricIndex, Map.of("1020202", "20", "1020201", "4"));

        assertEquals("5", result);
    }

    /** 模型正式计算必须支持小数截断函数，并继续按版本指标池解析纯数字代码。 */
    @Test
    void truncatesFormulaResultDuringModelCalculation() {
        TechRiskScoringEngineImpl engine = new TechRiskScoringEngineImpl(Map.of());
        TechRiskModelMetric numerator = metric("1020202", null);
        TechRiskModelMetric denominator = metric("1020201", null);
        TechRiskModelMetric formula = metric("200", "TRUNC(1020202 / 1020201, 2)");
        Map<String, TechRiskModelMetric> metricIndex = new LinkedHashMap<>();
        metricIndex.put("1020202", numerator);
        metricIndex.put("1020201", denominator);
        metricIndex.put("200", formula);

        String result = ReflectionTestUtils.invokeMethod(engine, "evaluateFormula", formula,
            metricIndex, Map.of("1020202", "23", "1020201", "12"));

        assertEquals("1.91", result);
    }

    /** 创建模型版本指标快照。 */
    private TechRiskModelMetric metric(String code, String formula) {
        TechRiskModelMetric metric = new TechRiskModelMetric();
        metric.setMetricCode(code);
        metric.setDataType("NUMBER");
        metric.setFormulaContent(formula);
        return metric;
    }
}
