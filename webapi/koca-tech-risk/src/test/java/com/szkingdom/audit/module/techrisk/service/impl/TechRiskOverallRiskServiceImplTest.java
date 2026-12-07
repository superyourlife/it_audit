/*
 * <p>文件名称: TechRiskOverallRiskServiceImplTest.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskRunDao;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModelMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunBatch;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunStat;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskOverallRiskQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskInstitutionRiskDetailObjectVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskInstitutionRiskDetailOptionVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskObjectCategoryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskOverallRiskMetricVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskOverallRiskVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskObjectCategoryService;
import com.szkingdom.koca.admin.tenant.holder.TenantIdHolder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** 整体风险情况接口：查询时按任意筛选组合重算（方案 B）、账号范围裁剪、单机构展示与批次缓存。 */
class TechRiskOverallRiskServiceImplTest {
    private static final String TENANT = "TENANT";
    private static final String BATCH = "B1";

    private TechRiskRunDao runDao;
    private TechRiskOverallRiskServiceImpl service;
    private TechRiskConsumerAccessResolver.Access access;

    /**
     * 4 家机构：证券公司/综合类 ×2（上海、深圳）、证券公司/经纪类（上海）、基金公司（深圳）。
     * 指标：M1 信息科技人员占比（%，比例），M2 是否有核心数据（匹配计数，BOOLEAN），M3 中间统计项（隐藏）。
     */
    @BeforeEach
    void setUp() {
        TenantIdHolder.setTenantId(TENANT);
        runDao = mock(TechRiskRunDao.class);
        TechRiskObjectCategoryService categoryService = mock(TechRiskObjectCategoryService.class);
        access = new TechRiskConsumerAccessResolver.Access(TechRiskConsumerAccessResolver.ALL, null);
        TechRiskConsumerAccessResolver resolver = new TechRiskConsumerAccessResolver() {
            @Override
            public Access resolve() {
                return access;
            }
        };
        service = new TechRiskOverallRiskServiceImpl();
        ReflectionTestUtils.setField(service, "runDao", runDao);
        ReflectionTestUtils.setField(service, "objectCategoryService", categoryService);
        ReflectionTestUtils.setField(service, "accessResolver", resolver);
        ReflectionTestUtils.setField(service, "statisticsEngine", new TechRiskStatisticsEngineImpl());

        TechRiskRunBatch batch = new TechRiskRunBatch();
        batch.setId(BATCH);
        batch.setBatchStatus("SUCCESS");
        when(runDao.selectBatch(TENANT, BATCH)).thenReturn(batch);
        when(runDao.selectBatchDomainId(TENANT, BATCH)).thenReturn("D1");
        when(categoryService.queryAllByDomain("D1")).thenReturn(Arrays.asList(
            category("SEC", null, "证券公司", 1), category("SEC_ALL", "SEC", "综合类", 1),
            category("SEC_BRK", "SEC", "经纪类", 2), category("FUND", null, "基金公司", 2)));
        when(runDao.selectOverallObjects(TENANT, BATCH)).thenReturn(Arrays.asList(
            object("R1", "ORG1", "SEC_ALL", "SH", "上海证监局"),
            object("R2", "ORG2", "SEC_ALL", "SZ", "深圳证监局"),
            object("R3", "ORG3", "SEC_BRK", "SH", "上海证监局"),
            object("R4", "ORG4", "FUND", "SZ", "深圳证监局")));
        TechRiskModelMetric ratio = metric("M1", "人员", "RATIO", "%", "NUMBER", "1");
        TechRiskModelMetric match = metric("M2", "数据安全", "MATCH_COUNT", "家", "BOOLEAN", "1");
        TechRiskModelMetric hidden = metric("M3", "人员", "SUM", "人", "NUMBER", "0");
        when(runDao.selectOverallMetrics(TENANT, BATCH)).thenReturn(Arrays.asList(ratio, match, hidden));
        when(runDao.selectOverallStats(TENANT, BATCH)).thenReturn(new ArrayList<>(Arrays.asList(
            ratio("R1", "M1", "10", "100"), ratio("R2", "M1", "30", "100"), ratio("R3", "M1", "5", "50"),
            empty("R4", "M1", "没有最新有效年报，未填报"),
            match("R1", "M2", true), match("R2", "M2", false), match("R3", "M2", true),
            empty("R4", "M2", "没有最新有效年报，未填报"),
            number("R1", "M3", "100"), number("R2", "M3", "100"))));
    }

    @Test
    void securityEventVisibilityIsResolvedForEachCallerOnTheSameCachedBatch() {
        TechRiskModelMetric event = metric("AQSJ_SUM", "网络安全", "SUM", "起", "NUMBER", "1");
        when(runDao.selectOverallMetrics(TENANT, BATCH)).thenReturn(List.of(event));
        access = new TechRiskConsumerAccessResolver.Access("ALL", null, true);
        assertEquals(List.of("AQSJ_SUM"), metricIds(service.query(query()).getMetrics()));
        access = new TechRiskConsumerAccessResolver.Access("REGION", "SZ");
        assertEquals(List.of("AQSJ_SUM"), metricIds(service.query(query()).getMetrics()));
        access = new TechRiskConsumerAccessResolver.Access("ORG", "ORG3");
        assertTrue(service.query(query()).getMetrics().isEmpty());
        access = new TechRiskConsumerAccessResolver.Access("ALL", null);
        assertTrue(service.query(query()).getMetrics().isEmpty());
        assertTrue(service.query(query()).getMetricCategories().isEmpty());
    }

    /** 清理租户上下文。 */
    @AfterEach
    void tearDown() {
        TenantIdHolder.clear();
    }

    /** 全量账号不带筛选：全行业重算，∑分子 ÷ ∑分母；空值机构不进样本；隐藏指标不展示。 */
    @Test
    void allScopeRecalculatesIndustry() {
        TechRiskOverallRiskVo result = service.query(query());

        assertEquals("MULTI", result.getMode());
        assertEquals(4, result.getScopeObjectCount());
        assertEquals(Arrays.asList("人员", "数据安全"), result.getMetricCategories());
        assertEquals(Arrays.asList("M1", "M2"), metricIds(result.getMetrics()));
        TechRiskOverallRiskMetricVo ratio = result.getMetrics().get(0);
        // (10 + 30 + 5) / (100 + 100 + 50) = 18%
        assertDecimal("18", ratio.getResultValue());
        assertDecimal("45", ratio.getNumeratorValue());
        assertDecimal("250", ratio.getDenominatorValue());
        assertEquals(3, ratio.getValidCount());
        assertEquals(1, ratio.getEmptyCount());
        assertEquals("SUCCESS", ratio.getResultStatus());
        assertDecimal("2", result.getMetrics().get(1).getResultValue());
        assertEquals("证券公司 / 综合类", result.getInstitutions().get(0).getInstitutionTypeName());
    }

    /** 证监局与机构类型可以同时筛选（与机构风险详情页不同），类型包含下级。 */
    @Test
    void regionAndTypeFiltersCombine() {
        TechRiskOverallRiskQueryVo vo = query();
        vo.setRegionCode("SH");
        vo.setInstitutionTypeId("SEC");

        TechRiskOverallRiskVo result = service.query(vo);

        assertEquals(Arrays.asList("R1", "R3"), runObjectIds(result.getInstitutions()));
        // (10 + 5) / (100 + 50) = 10%
        assertDecimal("10", result.getMetrics().get(0).getResultValue());
        assertDecimal("2", result.getMetrics().get(1).getResultValue());
    }

    /** 范围内全部为空值时结果为空值而不是失败。 */
    @Test
    void scopeWithOnlyEmptyDetailsIsEmpty() {
        TechRiskOverallRiskQueryVo vo = query();
        vo.setInstitutionTypeId("FUND");

        TechRiskOverallRiskMetricVo ratio = service.query(vo).getMetrics().get(0);

        assertEquals("EMPTY", ratio.getResultStatus());
        assertNull(ratio.getResultValue());
    }

    /** 单机构：比例为本机构比例，BOOLEAN 指标给出是 / 否，空值给出本机构自己的原因。 */
    @Test
    void selectedInstitutionShowsOwnValues() {
        TechRiskOverallRiskQueryVo vo = query();
        vo.setRunObjectId("R2");
        TechRiskOverallRiskVo result = service.query(vo);

        assertEquals("SINGLE", result.getMode());
        assertEquals("R2", result.getSelectedObject().getRunObjectId());
        assertDecimal("30", result.getMetrics().get(0).getResultValue());
        assertEquals("否", result.getMetrics().get(1).getFlagValue());

        vo.setRunObjectId("R4");
        TechRiskOverallRiskMetricVo empty = service.query(vo).getMetrics().get(0);
        assertEquals("EMPTY", empty.getResultStatus());
        assertEquals("没有最新有效年报，未填报", empty.getErrorMessage());
    }

    /** 证监局账号锁定本辖区，仍可按类型继续筛选；辖区外机构不可选。 */
    @Test
    void regionAccountIsLockedButCanFilterByType() {
        access = new TechRiskConsumerAccessResolver.Access(TechRiskConsumerAccessResolver.REGION, "SZ");
        TechRiskOverallRiskQueryVo vo = query();
        vo.setRegionCode("SH");
        vo.setInstitutionTypeId("SEC");

        TechRiskOverallRiskVo result = service.query(vo);

        assertEquals("SZ", result.getRegionCode());
        assertEquals(Arrays.asList("SZ"), ids(result.getRegions()));
        assertEquals(Arrays.asList("R2"), runObjectIds(result.getInstitutions()));
        assertDecimal("30", result.getMetrics().get(0).getResultValue());
        vo.setRunObjectId("R1");
        assertThrows(IllegalArgumentException.class, () -> service.query(vo));
    }

    /** 机构账号强制单机构模式，忽略请求的机构。 */
    @Test
    void organizationAccountIsForcedToOwnInstitution() {
        access = new TechRiskConsumerAccessResolver.Access(TechRiskConsumerAccessResolver.ORG, "ORG3");
        TechRiskOverallRiskQueryVo vo = query();
        vo.setRunObjectId("R1");

        TechRiskOverallRiskVo result = service.query(vo);

        assertEquals("SINGLE", result.getMode());
        assertEquals("R3", result.getRunObjectId());
        assertEquals("是", result.getMetrics().get(1).getFlagValue());
        access = new TechRiskConsumerAccessResolver.Access(TechRiskConsumerAccessResolver.ORG, "ORG9");
        assertThrows(IllegalArgumentException.class, () -> service.query(query()));
    }

    /** 非成功批次直接拒绝；成功批次没有统计明细时提示统计状态。 */
    @Test
    void rejectsUnfinishedBatchAndBatchWithoutStats() {
        TechRiskRunBatch running = new TechRiskRunBatch();
        running.setId(BATCH);
        running.setBatchStatus("RUNNING");
        when(runDao.selectBatch(TENANT, BATCH)).thenReturn(running);
        assertThrows(IllegalArgumentException.class, () -> service.query(query()));

        TechRiskRunBatch noStats = new TechRiskRunBatch();
        noStats.setId(BATCH);
        noStats.setBatchStatus("SUCCESS");
        noStats.setStatisticsStatus("FAILED");
        when(runDao.selectBatch(TENANT, BATCH)).thenReturn(noStats);
        when(runDao.selectOverallStats(TENANT, BATCH)).thenReturn(new ArrayList<>());
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> service.query(query()));
        assertEquals(true, error.getMessage().contains("FAILED"));
    }

    /** 同一批次只加载一次统计明细，切换筛选在内存中完成。 */
    @Test
    void batchDatasetIsLoadedOnce() {
        service.query(query());
        TechRiskOverallRiskQueryVo vo = query();
        vo.setRegionCode("SZ");
        service.query(vo);

        verify(runDao, times(1)).selectOverallStats(TENANT, BATCH);
    }

    private static TechRiskOverallRiskQueryVo query() {
        TechRiskOverallRiskQueryVo vo = new TechRiskOverallRiskQueryVo();
        vo.setBatchId(BATCH);
        return vo;
    }

    private static TechRiskObjectCategoryVo category(String id, String parentId, String name, int sortNo) {
        TechRiskObjectCategoryVo category = new TechRiskObjectCategoryVo();
        category.setId(id);
        category.setParentId(parentId);
        category.setCategoryName(name);
        category.setSortNo(sortNo);
        return category;
    }

    private static TechRiskInstitutionRiskDetailObjectVo object(String runObjectId, String code, String typeId,
        String regionCode, String regionName) {
        TechRiskInstitutionRiskDetailObjectVo object = new TechRiskInstitutionRiskDetailObjectVo();
        object.setRunObjectId(runObjectId);
        object.setObjectCode(code);
        object.setObjectName(code);
        object.setInstitutionTypeId(typeId);
        object.setRegionCode(regionCode);
        object.setRegionName(regionName);
        return object;
    }

    private static TechRiskModelMetric metric(String id, String category, String aggregation, String unit,
        String resultType, String visible) {
        TechRiskModelMetric metric = new TechRiskModelMetric();
        metric.setId(id);
        metric.setMetricCode(id);
        metric.setMetricName(id);
        metric.setCategoryName(category);
        metric.setMetricUsage(2);
        metric.setStatAggType(aggregation);
        metric.setDisplayUnit(unit);
        metric.setDecimalScale(1);
        metric.setResultType(resultType);
        metric.setDetailVisible(visible);
        return metric;
    }

    private static TechRiskRunStat stat(String runObjectId, String metricId, String status) {
        TechRiskRunStat stat = new TechRiskRunStat();
        stat.setRunObjectId(runObjectId);
        stat.setModelMetricId(metricId);
        stat.setMetricCode(metricId);
        stat.setResultStatus(status);
        return stat;
    }

    private static TechRiskRunStat ratio(String runObjectId, String metricId, String numerator, String denominator) {
        TechRiskRunStat stat = stat(runObjectId, metricId, "SUCCESS");
        stat.setNumeratorValue(new BigDecimal(numerator));
        stat.setDenominatorValue(new BigDecimal(denominator));
        return stat;
    }

    private static TechRiskRunStat match(String runObjectId, String metricId, boolean matched) {
        TechRiskRunStat stat = stat(runObjectId, metricId, "SUCCESS");
        stat.setMatchedFlag(matched ? "1" : "0");
        return stat;
    }

    private static TechRiskRunStat number(String runObjectId, String metricId, String value) {
        TechRiskRunStat stat = stat(runObjectId, metricId, "SUCCESS");
        stat.setNumericValue(new BigDecimal(value));
        return stat;
    }

    private static TechRiskRunStat empty(String runObjectId, String metricId, String message) {
        TechRiskRunStat stat = stat(runObjectId, metricId, "EMPTY");
        stat.setErrorMessage(message);
        return stat;
    }

    private static void assertDecimal(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), "expected " + expected + " but " + actual);
    }

    private static List<String> ids(List<TechRiskInstitutionRiskDetailOptionVo> options) {
        return options.stream().map(TechRiskInstitutionRiskDetailOptionVo::getId).collect(Collectors.toList());
    }

    private static List<String> metricIds(List<TechRiskOverallRiskMetricVo> metrics) {
        return metrics.stream().map(TechRiskOverallRiskMetricVo::getModelMetricId).collect(Collectors.toList());
    }

    private static List<String> runObjectIds(List<TechRiskInstitutionRiskDetailObjectVo> objects) {
        return objects.stream().map(TechRiskInstitutionRiskDetailObjectVo::getRunObjectId)
            .collect(Collectors.toList());
    }
}
