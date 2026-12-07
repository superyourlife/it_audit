package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.handler.metric.TechRiskMetricHandler;
import com.szkingdom.audit.module.techrisk.dao.TechRiskMetricDao;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasure;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasureType;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMetricLoadContext;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetricAcquisition;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModelMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModelVersionSnapshot;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskScoreRule;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskScoringResult;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricLoadContext;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricValueVo;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class TechRiskMetricAcquisitionServiceImplTest {

    @Test
    void loadsMetricsSharingAHandlerOnceAndCalculatesFormulaIntoSnapshot() {
        AtomicInteger calls = new AtomicInteger();
        TechRiskMetricHandler handler = handler(calls);
        TechRiskMetricAcquisitionServiceImpl service =
            new TechRiskMetricAcquisitionServiceImpl(Map.of("TEST_HANDLER", handler));
        TechRiskModelVersionSnapshot snapshot = snapshot();

        TechRiskMetricAcquisition acquisition = service.acquire(snapshot,
            List.of(object("O1")), null);

        assertEquals(1, calls.get());
        assertEquals("10", acquisition.getValue("O1", "BASE_A"));
        assertEquals("20", acquisition.getValue("O1", "BASE_B"));
        assertEquals("30", acquisition.getValue("O1", "FORMULA_TOTAL"));
    }

    @Test
    void calculatesStatFormulaWithoutRequestingStatHandler() {
        TechRiskMetricAcquisitionServiceImpl service = new TechRiskMetricAcquisitionServiceImpl(
            Map.of("TEST_HANDLER", handler(new AtomicInteger())));
        // 统计指标与评分指标分开配置后，统计基础指标只能经统计处理器取值。
        ReflectionTestUtils.setField(service, "statMetricHandlers",
            Map.of("TEST_HANDLER", statHandler(new AtomicInteger())));
        TechRiskModelMetric base = statMetric("MM1", "BASE_A", "BASE_A");
        TechRiskModelMetric formula = statMetric("MM2", "FORMULA_TOTAL", "FORMULA_TOTAL");
        formula.setFormulaContent("BASE_A + BASE_A");
        TechRiskModelVersionSnapshot snapshot = new TechRiskModelVersionSnapshot();
        snapshot.setMetrics(List.of(base, formula));
        snapshot.setMetricSources(List.of(source("BASE_A", "BASE_A", "FIXED"),
            source("FORMULA_TOTAL", "FORMULA_TOTAL", "FORMULA")));

        TechRiskMetricAcquisition acquisition = service.acquire(snapshot,
            List.of(object("O1")), null);

        List<TechRiskStatMeasure> formulaMeasures = acquisition.getStatisticMeasures().stream()
            .filter(item -> "FORMULA_TOTAL".equals(item.getMetricCode()))
            .collect(java.util.stream.Collectors.toList());
        assertEquals(1, formulaMeasures.size());
        assertEquals(new BigDecimal("20"), formulaMeasures.get(0).getNumericValue());
        assertEquals(2, acquisition.getStatisticMetrics().size());
    }

    /** 机构没有报送时，依赖它的统计公式记为空值而不是失败；分母为 0 同样按空值（整体风险情况决策 B5）。 */
    @Test
    void statFormulaWithEmptyDependencyOrZeroDivisorIsEmpty() {
        TechRiskMetricAcquisitionServiceImpl service = new TechRiskMetricAcquisitionServiceImpl(
            Map.of("TEST_HANDLER", handler(new AtomicInteger())));
        ReflectionTestUtils.setField(service, "statMetricHandlers", Map.of("TEST_HANDLER",
            new TechRiskStatMetricHandler() {
                @Override public String getDisplayName() { return "测试统计处理器"; }
                @Override public int getSortNo() { return 1; }
                @Override public Set<String> getSupportedDomainCodes() { return Collections.emptySet(); }
                @Override public TechRiskStatMeasureType getMeasureType() { return TechRiskStatMeasureType.NUMBER; }
                @Override public List<TechRiskStatMeasure> batchLoad(TechRiskStatMetricLoadContext context) {
                    List<TechRiskStatMeasure> measures = new java.util.ArrayList<>();
                    for (TechRiskObject object : context.getObjects()) {
                        TechRiskStatMeasure part = new TechRiskStatMeasure();
                        part.setObjectId(object.getId()); part.setMetricCode("BASE_A");
                        TechRiskStatMeasure total = new TechRiskStatMeasure();
                        total.setObjectId(object.getId()); total.setMetricCode("BASE_B");
                        if ("O1".equals(object.getId())) {
                            part.setResultStatus("NO_REPORT"); part.setErrorMessage("没有最新有效年报");
                            total.setResultStatus("NO_REPORT"); total.setErrorMessage("没有最新有效年报");
                        } else {
                            part.setRawValue("0"); part.setNumericValue(BigDecimal.ZERO); part.setResultStatus("SUCCESS");
                            total.setRawValue("0"); total.setNumericValue(BigDecimal.ZERO); total.setResultStatus("SUCCESS");
                        }
                        measures.add(part); measures.add(total);
                    }
                    return measures;
                }
            }));
        TechRiskModelMetric formula = statMetric("MM3", "RATIO_AB", "RATIO_AB");
        formula.setFormulaContent("BASE_A * 100 / BASE_B");
        TechRiskModelVersionSnapshot snapshot = new TechRiskModelVersionSnapshot();
        snapshot.setMetrics(List.of(statMetric("MM1", "BASE_A", "BASE_A"), statMetric("MM2", "BASE_B", "BASE_B"),
            formula));
        snapshot.setMetricSources(List.of(source("BASE_A", "BASE_A", "FIXED"), source("BASE_B", "BASE_B", "FIXED"),
            source("RATIO_AB", "RATIO_AB", "FORMULA")));

        TechRiskMetricAcquisition acquisition = service.acquire(snapshot, List.of(object("O1"), object("O2")), null);

        TechRiskStatMeasure noReport = acquisition.getStatisticMeasure("O1", "RATIO_AB");
        assertEquals("EMPTY", noReport.getResultStatus());
        assertEquals("依赖指标为空值：BASE_A、BASE_B", noReport.getErrorMessage());
        TechRiskStatMeasure zero = acquisition.getStatisticMeasure("O2", "RATIO_AB");
        assertEquals("EMPTY", zero.getResultStatus());
        assertEquals("分母为0，按空值处理", zero.getErrorMessage());
    }

    @Test
    void treatsSnapshotFormulaContentAsFormulaWithoutSourceRow() {
        AtomicInteger calls = new AtomicInteger();
        TechRiskMetricAcquisitionServiceImpl service = new TechRiskMetricAcquisitionServiceImpl(
            Map.of("TEST_HANDLER", handler(new AtomicInteger())));
        // 只有基础统计指标调用一次统计处理器；带公式内容的指标即使没有来源行也按公式计算。
        ReflectionTestUtils.setField(service, "statMetricHandlers",
            Map.of("TEST_HANDLER", statHandler(calls)));
        TechRiskModelMetric base = statMetric("MM1", "BASE_A", "BASE_A");
        TechRiskModelMetric formula = statMetric("MM2", "FORMULA_TOTAL", "FORMULA_TOTAL");
        formula.setFormulaContent("BASE_A + BASE_A");
        TechRiskModelVersionSnapshot snapshot = new TechRiskModelVersionSnapshot();
        snapshot.setMetrics(List.of(base, formula));
        snapshot.setMetricSources(List.of(source("BASE_A", "BASE_A", "FIXED")));

        TechRiskMetricAcquisition acquisition = service.acquire(snapshot,
            List.of(object("O1")), null);

        assertEquals(1, calls.get());
        assertEquals(new BigDecimal("20"), acquisition.getStatisticMeasure("O1", "FORMULA_TOTAL")
            .getNumericValue());
    }

    @Test
    void calculatesScoreFormulaUsingMetricOutsideModelSnapshot() {
        AtomicInteger calls = new AtomicInteger();
        TechRiskMetricAcquisitionServiceImpl service = new TechRiskMetricAcquisitionServiceImpl(
            Map.of("TEST_HANDLER", handler(calls)));
        TechRiskMetricDao metricDao = mock(TechRiskMetricDao.class);
        ReflectionTestUtils.setField(service, "metricDao", metricDao);
        TechRiskMetric base = source("BASE_A_ID", "BASE_A", "FIXED");
        base.setDomainId("D1"); base.setMetricUsage(1); base.setState("1");
        base.setVerifyStatus("NORMAL");
        TechRiskMetric formulaSource = source("FORMULA_ID", "FORMULA_TOTAL", "FORMULA");
        formulaSource.setDomainId("D1"); formulaSource.setMetricUsage(1);
        formulaSource.setState("1"); formulaSource.setVerifyStatus("NORMAL");
        formulaSource.setFormulaContent("BASE_A * 2");
        when(metricDao.selectActiveByDomain("D1")).thenReturn(List.of(base, formulaSource));
        TechRiskModelMetric formula = modelMetric("MM1", "FORMULA_ID", "FORMULA_TOTAL");
        formula.setFormulaContent("BASE_A * 2");
        TechRiskModelVersionSnapshot snapshot = new TechRiskModelVersionSnapshot();
        snapshot.setMetrics(List.of(formula));
        snapshot.setMetricSources(List.of(formulaSource));

        TechRiskMetricAcquisition acquisition = service.acquire(snapshot,
            List.of(object("O1")), null);

        assertEquals("20", acquisition.getValue("O1", "FORMULA_TOTAL"));
        assertEquals(1, calls.get());
    }

    @Test
    void scoringWithAcquisitionDoesNotInvokeMetricHandler() {
        AtomicInteger calls = new AtomicInteger();
        TechRiskScoringEngineImpl engine = new TechRiskScoringEngineImpl(
            Map.of("TEST_HANDLER", handler(calls)));
        TechRiskModelVersionSnapshot snapshot = scoringSnapshot();
        TechRiskMetricAcquisition acquisition = new TechRiskMetricAcquisition();
        acquisition.putValue("O1", "BASE_A", "10", null);

        TechRiskScoringResult result = engine.score(snapshot, List.of(object("O1")), acquisition);

        assertEquals(0, calls.get());
        assertEquals(new BigDecimal("100.00000000"), result.getObjects().get(0).getFinalScore());
    }

    @Test
    void referencedScoringMetricIsLoadedOnceAndRemappedToStatMetricCodes() {
        AtomicInteger calls = new AtomicInteger();
        TechRiskMetricAcquisitionServiceImpl service = new TechRiskMetricAcquisitionServiceImpl(
            Map.of("TEST_HANDLER", handler(calls)));
        TechRiskMetricDao metricDao = mock(TechRiskMetricDao.class);
        ReflectionTestUtils.setField(service, "metricDao", metricDao);
        TechRiskMetric referenced = source("SCORE_ID", "BASE_A", "FIXED");
        referenced.setDomainId("D1"); referenced.setMetricUsage(1);
        referenced.setState("1"); referenced.setVerifyStatus("NORMAL");
        when(metricDao.selectByIds(List.of("SCORE_ID"))).thenReturn(List.of(referenced));
        TechRiskModelMetric first = statReference("SM1", "STAT_A", "SCORE_ID");
        TechRiskModelMetric second = statReference("SM2", "STAT_B", "SCORE_ID");
        TechRiskModelVersionSnapshot snapshot = new TechRiskModelVersionSnapshot();
        snapshot.setMetrics(List.of(first, second)); snapshot.setMetricSources(Collections.emptyList());

        TechRiskMetricAcquisition acquisition = service.acquire(snapshot, List.of(object("O1")), null);

        assertEquals(1, calls.get());
        Map<String, TechRiskStatMeasure> measures = acquisition.getStatisticMeasures().stream()
            .collect(java.util.stream.Collectors.toMap(TechRiskStatMeasure::getMetricCode, item -> item));
        assertEquals(new BigDecimal("10"), measures.get("STAT_A").getNumericValue());
        assertEquals(new BigDecimal("10"), measures.get("STAT_B").getNumericValue());
        verify(metricDao).selectByIds(List.of("SCORE_ID"));
        verify(metricDao, never()).selectById(anyString());
    }

    @Test
    void referencedScoringMetricCarriesHandlerDetailsIntoStatisticMeasure() {
        TechRiskMetricHandler detailHandler = new TechRiskMetricHandler() {
            @Override public String getDisplayName() { return "明细测试处理器"; }
            @Override public int getSortNo() { return 1; }
            @Override public Set<String> getSupportedDomainCodes() { return Collections.emptySet(); }
            @Override public List<TechRiskMetricValueVo> batchLoad(TechRiskMetricLoadContext context) {
                TechRiskMetricValueVo value = value("O1", "BASE_A", "2");
                value.setRawValues(List.of("系统A", "系统B"));
                return List.of(value);
            }
        };
        TechRiskMetricAcquisitionServiceImpl service = new TechRiskMetricAcquisitionServiceImpl(
            Map.of("DETAIL_HANDLER", detailHandler));
        TechRiskMetricDao metricDao = mock(TechRiskMetricDao.class);
        ReflectionTestUtils.setField(service, "metricDao", metricDao);
        // 被引用的评分指标必须是固定取数指标，取数处理器单独指定为带明细的处理器。
        TechRiskMetric referenced = source("SCORE_ID", "BASE_A", "FIXED");
        referenced.setHandlerCode("DETAIL_HANDLER");
        referenced.setDomainId("D1"); referenced.setMetricUsage(1);
        referenced.setState("1"); referenced.setVerifyStatus("NORMAL");
        when(metricDao.selectByIds(List.of("SCORE_ID"))).thenReturn(List.of(referenced));
        TechRiskModelVersionSnapshot snapshot = new TechRiskModelVersionSnapshot();
        snapshot.setMetrics(List.of(statReference("SM1", "STAT_A", "SCORE_ID")));
        snapshot.setMetricSources(Collections.emptyList());

        TechRiskMetricAcquisition acquisition = service.acquire(snapshot, List.of(object("O1")), null);

        assertEquals(List.of("系统A", "系统B"),
            acquisition.getStatisticMeasure("O1", "STAT_A").getDistinctValues());
    }

    private TechRiskMetricHandler handler(AtomicInteger calls) {
        return new TechRiskMetricHandler() {
            @Override public String getDisplayName() { return "测试处理器"; }
            @Override public int getSortNo() { return 1; }
            @Override public Set<String> getSupportedDomainCodes() { return Collections.emptySet(); }
            @Override public List<TechRiskMetricValueVo> batchLoad(TechRiskMetricLoadContext context) {
                calls.incrementAndGet();
                return List.of(value("O1", "BASE_A", "10"), value("O1", "BASE_B", "20"));
            }
        };
    }

    /** 统计处理器：为每个机构返回 BASE_A=10 的数值度量，并记录调用次数。 */
    private TechRiskStatMetricHandler statHandler(AtomicInteger calls) {
        return new TechRiskStatMetricHandler() {
            @Override public String getDisplayName() { return "测试统计处理器"; }
            @Override public int getSortNo() { return 1; }
            @Override public Set<String> getSupportedDomainCodes() { return Collections.emptySet(); }
            @Override public TechRiskStatMeasureType getMeasureType() { return TechRiskStatMeasureType.NUMBER; }
            @Override public List<TechRiskStatMeasure> batchLoad(TechRiskStatMetricLoadContext context) {
                calls.incrementAndGet();
                return context.getObjects().stream().map(object -> {
                    TechRiskStatMeasure measure = new TechRiskStatMeasure();
                    measure.setObjectId(object.getId()); measure.setMetricCode("BASE_A");
                    measure.setRawValue("10"); measure.setNumericValue(new BigDecimal("10"));
                    measure.setResultStatus("SUCCESS");
                    return measure;
                }).collect(java.util.stream.Collectors.toList());
            }
        };
    }

    private TechRiskModelVersionSnapshot snapshot() {
        TechRiskModelVersionSnapshot snapshot = scoringSnapshot();
        TechRiskModelMetric baseB = modelMetric("MM2", "M2", "BASE_B");
        TechRiskModelMetric formula = modelMetric("MM3", "M3", "FORMULA_TOTAL");
        formula.setFormulaContent("BASE_A + BASE_B");
        snapshot.setMetrics(List.of(snapshot.getMetrics().get(0), baseB, formula));
        snapshot.setMetricSources(List.of(source("M1", "BASE_A", "FIXED"),
            source("M2", "BASE_B", "FIXED"), source("M3", "FORMULA_TOTAL", "FORMULA")));
        return snapshot;
    }

    private TechRiskModelVersionSnapshot scoringSnapshot() {
        TechRiskModelVersionSnapshot snapshot = new TechRiskModelVersionSnapshot();
        snapshot.setTotalScore(new BigDecimal("100"));
        TechRiskModelMetric metric = modelMetric("MM1", "M1", "BASE_A");
        metric.setWeightValue(BigDecimal.ONE);
        TechRiskScoreRule rule = new TechRiskScoreRule();
        rule.setRuleType("RANGE"); rule.setLowerValue(BigDecimal.ZERO);
        rule.setLowerInclusive("1"); rule.setScoreValue(new BigDecimal("100")); rule.setSortNo(1);
        metric.setRules(List.of(rule));
        snapshot.setMetrics(List.of(metric));
        snapshot.setMetricSources(List.of(source("M1", "BASE_A", "FIXED")));
        snapshot.setRatingSegments(Collections.emptyList());
        return snapshot;
    }

    private TechRiskModelMetric modelMetric(String id, String metricId, String code) {
        TechRiskModelMetric metric = new TechRiskModelMetric();
        metric.setId(id); metric.setMetricId(metricId); metric.setMetricCode(code);
        metric.setMetricName(code); metric.setDataType("NUMBER"); metric.setMetricUsage(1);
        metric.setWeightValue(BigDecimal.ZERO); metric.setRules(Collections.emptyList());
        return metric;
    }

    private TechRiskModelMetric statReference(String id, String code, String referencedId) {
        TechRiskModelMetric metric = modelMetric(id, id, code);
        metric.setMetricUsage(2); metric.setStatSourceType("SCORING_METRIC_REFERENCE");
        metric.setReferencedScoringMetricId(referencedId); metric.setStatAggType("SUM");
        return metric;
    }

    private TechRiskModelMetric statMetric(String id, String metricId, String code) {
        TechRiskModelMetric metric = modelMetric(id, metricId, code);
        metric.setMetricUsage(2); metric.setStatSourceType("STAT_HANDLER");
        metric.setStatHandlerCode("TEST_HANDLER"); metric.setStatAggType("SUM");
        return metric;
    }

    private TechRiskModelMetric scoreMetric(String id, String code) {
        return modelMetric(id, id, code);
    }

    private TechRiskMetric source(String id, String code, String sourceType) {
        TechRiskMetric metric = new TechRiskMetric();
        metric.setId(id); metric.setMetricCode(code); metric.setMetricName(code);
        metric.setDataType("NUMBER"); metric.setSourceType(sourceType);
        metric.setHandlerCode("FIXED".equals(sourceType) ? "TEST_HANDLER" : null);
        metric.setFormulaContent("FORMULA".equals(sourceType) ? "BASE_A + BASE_B" : null);
        return metric;
    }

    private TechRiskObject object(String id) {
        TechRiskObject object = new TechRiskObject(); object.setId(id); object.setObjectCode(id);
        object.setObjectName(id); return object;
    }

    private TechRiskMetricValueVo value(String objectId, String metricCode, String rawValue) {
        TechRiskMetricValueVo value = new TechRiskMetricValueVo();
        value.setObjectId(objectId); value.setMetricCode(metricCode); value.setRawValue(rawValue);
        return value;
    }

}
