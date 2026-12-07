/*
 * <p>文件名称: TechRiskInstitutionRiskDetailServiceImplTest.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskRunDao;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunBatch;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskInstitutionRiskDetailQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskInstitutionRiskDetailMetricVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskInstitutionRiskDetailObjectVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskInstitutionRiskDetailOptionVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskInstitutionRiskDetailValueVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskInstitutionRiskDetailVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskObjectCategoryVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskObjectCategoryService;
import com.szkingdom.koca.admin.tenant.holder.TenantIdHolder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** 机构风险详情接口：账号范围裁剪、筛选、单/多机构模式与批次缓存。 */
class TechRiskInstitutionRiskDetailServiceImplTest {
    private static final String TENANT = "TENANT";
    private static final String BATCH = "B1";

    private TechRiskRunDao runDao;
    private TechRiskInstitutionRiskDetailServiceImpl service;
    private TechRiskConsumerAccessResolver.Access access;

    /** 构造 4 家机构：证券公司/综合类 ×2（上海、深圳）、证券公司/经纪类（上海）、基金公司（深圳）。 */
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
        service = new TechRiskInstitutionRiskDetailServiceImpl();
        ReflectionTestUtils.setField(service, "runDao", runDao);
        ReflectionTestUtils.setField(service, "objectCategoryService", categoryService);
        ReflectionTestUtils.setField(service, "accessResolver", resolver);

        TechRiskRunBatch batch = new TechRiskRunBatch();
        batch.setBatchStatus("SUCCESS");
        when(runDao.selectBatch(TENANT, BATCH)).thenReturn(batch);
        when(runDao.selectBatchDomainId(TENANT, BATCH)).thenReturn("D1");
        when(categoryService.queryAllByDomain("D1")).thenReturn(Arrays.asList(
            category("SEC", null, "证券公司", 1), category("SEC_ALL", "SEC", "综合类", 1),
            category("SEC_BRK", "SEC", "经纪类", 2), category("FUND", null, "基金公司", 2)));
        when(runDao.selectDetailObjects(TENANT, BATCH)).thenReturn(Arrays.asList(
            object("R1", "ORG1", "SEC_ALL", "SH", "上海证监局"),
            object("R2", "ORG2", "SEC_ALL", "SZ", "深圳证监局"),
            object("R3", "ORG3", "SEC_BRK", "SH", "上海证监局"),
            object("R4", "ORG4", "FUND", "SZ", "深圳证监局")));
        when(runDao.selectDetailMetrics(TENANT, BATCH)).thenReturn(Arrays.asList(
            metric("M1", "治理", "NUMBER"), metric("M2", "人员", "BOOLEAN")));
        when(runDao.selectDetailValues(TENANT, BATCH)).thenReturn(Arrays.asList(
            value("R1", "M1", "10"), value("R2", "M1", "20"), value("R3", "M1", "30"), value("R4", "M1", "40"),
            value("R1", "M2", "是"), value("R2", "M2", "否"), value("R3", "M2", "是"), value("R4", "M2", "是")));
    }

    /** 清理租户上下文。 */
    @AfterEach
    void tearDown() {
        TenantIdHolder.clear();
    }

    /** 全量账号、不带筛选：多机构模式覆盖全部机构，选项完整，机构类型名称为完整路径。 */
    @Test
    void allScopeWithoutFilterReturnsMultiOverIndustry() {
        TechRiskInstitutionRiskDetailVo result = service.query(query());

        assertEquals("MULTI", result.getMode());
        assertEquals("ALL", result.getAccessScope());
        assertEquals(4, result.getScopeObjectCount());
        assertEquals(4, result.getIndustryObjectCount());
        assertEquals(Arrays.asList("治理", "人员"), result.getMetricCategories());
        assertEquals(Arrays.asList("SEC", "SEC_ALL", "SEC_BRK", "FUND"), ids(result.getInstitutionTypes()));
        assertEquals("SEC", result.getInstitutionTypes().get(1).getParentId());
        assertEquals(Arrays.asList("SH", "SZ"), ids(result.getRegions()));
        assertEquals("证券公司 / 综合类", result.getInstitutions().get(0).getInstitutionTypeName());
        assertDecimal("25", result.getMetrics().get(0).getMedian());
        assertEquals(3L, result.getMetrics().get(1).getYesCount());
    }

    /** 机构类型筛选包含下级；与证监局、统计大类筛选叠加后只用范围内机构重新统计。 */
    @Test
    void typeFilterIncludesDescendantsAndCombinesWithRegionAndCategory() {
        TechRiskInstitutionRiskDetailQueryVo vo = query();
        vo.setInstitutionTypeId("SEC");
        vo.setRegionCode("SH");
        vo.setMetricCategory("治理");

        TechRiskInstitutionRiskDetailVo result = service.query(vo);

        assertEquals(Arrays.asList("R1", "R3"), runObjectIds(result.getInstitutions()));
        assertEquals(1, result.getMetrics().size());
        assertDecimal("20", result.getMetrics().get(0).getMedian());
    }

    /** 指定机构进入单机构模式，百分位参照全行业而不是当前筛选范围。 */
    @Test
    void selectedInstitutionUsesSingleModeWithIndustryPercentile() {
        TechRiskInstitutionRiskDetailQueryVo vo = query();
        vo.setRegionCode("SH");
        vo.setRunObjectId("R3");

        TechRiskInstitutionRiskDetailVo result = service.query(vo);

        assertEquals("SINGLE", result.getMode());
        assertEquals("R3", result.getSelectedObject().getRunObjectId());
        TechRiskInstitutionRiskDetailMetricVo number = result.getMetrics().get(0);
        assertEquals("30", number.getCurrentValue());
        assertDecimal("62.5", number.getPercentile());
        assertEquals("是", result.getMetrics().get(1).getCurrentValue());
        assertEquals(3L, result.getMetrics().get(1).getYesCount());
        assertEquals(1L, result.getMetrics().get(1).getNoCount());
    }

    /** 证监局账号锁定本辖区：忽略请求的辖区，辖区外机构不可选。 */
    @Test
    void regionAccountIsLockedToOwnRegion() {
        access = new TechRiskConsumerAccessResolver.Access(TechRiskConsumerAccessResolver.REGION, "SZ");
        TechRiskInstitutionRiskDetailQueryVo vo = query();
        vo.setRegionCode("SH");

        TechRiskInstitutionRiskDetailVo result = service.query(vo);

        assertEquals("SZ", result.getRegionCode());
        assertEquals(Arrays.asList("R2", "R4"), runObjectIds(result.getInstitutions()));
        assertEquals(Arrays.asList("SZ"), ids(result.getRegions()));
        vo.setRunObjectId("R1");
        assertThrows(IllegalArgumentException.class, () -> service.query(vo));
    }

    /** 机构账号强制单机构模式且只能看到本机构。 */
    @Test
    void organizationAccountIsForcedToOwnInstitution() {
        access = new TechRiskConsumerAccessResolver.Access(TechRiskConsumerAccessResolver.ORG, "ORG2");
        TechRiskInstitutionRiskDetailQueryVo vo = query();
        vo.setRunObjectId("R1");

        TechRiskInstitutionRiskDetailVo result = service.query(vo);

        assertEquals("SINGLE", result.getMode());
        assertEquals("R2", result.getRunObjectId());
        assertEquals(1, result.getInstitutions().size());
        assertNull(result.getMetrics().get(1).getYesCount());
        access = new TechRiskConsumerAccessResolver.Access(TechRiskConsumerAccessResolver.ORG, "ORG9");
        assertThrows(IllegalArgumentException.class, () -> service.query(query()));
    }

    /** 非成功批次、不存在的统计大类直接拒绝。 */
    @Test
    void rejectsUnfinishedBatchAndUnknownCategory() {
        TechRiskInstitutionRiskDetailQueryVo vo = query();
        vo.setMetricCategory("不存在");
        assertThrows(IllegalArgumentException.class, () -> service.query(vo));

        TechRiskRunBatch running = new TechRiskRunBatch();
        running.setBatchStatus("RUNNING");
        when(runDao.selectBatch(TENANT, BATCH)).thenReturn(running);
        assertThrows(IllegalArgumentException.class, () -> service.query(query()));
    }

    /** 同一批次只加载一次原始值，切换筛选在内存中完成。 */
    @Test
    void batchDatasetIsLoadedOnce() {
        service.query(query());
        TechRiskInstitutionRiskDetailQueryVo vo = query();
        vo.setRegionCode("SZ");
        TechRiskInstitutionRiskDetailVo result = service.query(vo);

        assertNull(result.getSelectedObject());
        verify(runDao, times(1)).selectDetailValues(TENANT, BATCH);
    }

    private static TechRiskInstitutionRiskDetailQueryVo query() {
        TechRiskInstitutionRiskDetailQueryVo vo = new TechRiskInstitutionRiskDetailQueryVo();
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

    private static TechRiskInstitutionRiskDetailMetricVo metric(String id, String parentCategory, String resultType) {
        TechRiskInstitutionRiskDetailMetricVo metric = new TechRiskInstitutionRiskDetailMetricVo();
        metric.setModelMetricId(id);
        metric.setMetricCode(id);
        metric.setMetricName(id);
        metric.setParentCategoryName(parentCategory);
        metric.setResultType(resultType);
        return metric;
    }

    private static TechRiskInstitutionRiskDetailValueVo value(String runObjectId, String metricId, String raw) {
        TechRiskInstitutionRiskDetailValueVo value = new TechRiskInstitutionRiskDetailValueVo();
        value.setRunObjectId(runObjectId);
        value.setModelMetricId(metricId);
        value.setRawValue(raw);
        value.setResultStatus("SUCCESS");
        return value;
    }

    private static void assertDecimal(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), () -> "expected " + expected + " but " + actual);
    }

    private static List<String> ids(List<TechRiskInstitutionRiskDetailOptionVo> options) {
        return options.stream().map(TechRiskInstitutionRiskDetailOptionVo::getId).collect(Collectors.toList());
    }

    private static List<String> runObjectIds(List<TechRiskInstitutionRiskDetailObjectVo> objects) {
        return objects.stream().map(TechRiskInstitutionRiskDetailObjectVo::getRunObjectId)
            .collect(Collectors.toList());
    }
}
