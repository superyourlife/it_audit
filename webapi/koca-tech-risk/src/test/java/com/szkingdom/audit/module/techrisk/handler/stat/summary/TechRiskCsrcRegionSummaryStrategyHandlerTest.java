package com.szkingdom.audit.module.techrisk.handler.stat.summary;

import com.szkingdom.audit.module.techrisk.dao.TechRiskRunDao;
import com.szkingdom.audit.module.techrisk.handler.summary.securityorg.TechRiskCsrcRegionSummaryStrategyHandler;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryBatchObject;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryGroupMembers;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryStrategyContext;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskRegionOrganizationVo;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** 证券机构领域证监局汇总策略的主档映射与批次交集契约测试。 */
class TechRiskCsrcRegionSummaryStrategyHandlerTest {

    @Test
    void mapsRegionNamesToOrganizationCodesAndIntersectsBatchObjects() {
        TechRiskRunDao runDao = mock(TechRiskRunDao.class);
        TechRiskRegionOrganizationVo beijing = organization("BJ", "北京证监局");
        TechRiskRegionOrganizationVo shanghai = organization("SH", "上海证监局");
        when(runDao.selectRegionOrganizations(anyList())).thenReturn(Arrays.asList(beijing, shanghai));
        TechRiskCsrcRegionSummaryStrategyHandler handler =
            new TechRiskCsrcRegionSummaryStrategyHandler(runDao);
        TechRiskSummaryStrategyContext context = context(
            object("run-1", "obj-1", "北京证监局", "BJ"),
            object("run-2", "obj-2", "北京证监局", "BJ"),
            object("run-3", "obj-3", "上海证监局", "SH"));

        var groups = handler.listGroups(context);
        List<TechRiskSummaryGroupMembers> members = handler.resolveMembers(context, groups);

        assertEquals(List.of("BJ", "SH"), groups.stream()
            .map(g -> g.getGroupId()).toList());
        assertEquals(List.of("北京证监局", "上海证监局"), groups.stream()
            .map(g -> g.getGroupName()).toList());
        assertEquals(List.of("obj-1", "obj-2"), members.get(0).getObjectIds());
        assertEquals(List.of("obj-3"), members.get(1).getObjectIds());
        verify(runDao).selectRegionOrganizations(anyList());
    }

    @Test
    void usesRegionNameAsGroupKeyWhenOrganizationIsUnknown() {
        TechRiskRunDao runDao = mock(TechRiskRunDao.class);
        when(runDao.selectRegionOrganizations(anyList())).thenReturn(List.of(organization("BJ", "北京证监局")));
        TechRiskCsrcRegionSummaryStrategyHandler handler = new TechRiskCsrcRegionSummaryStrategyHandler(runDao);
        var groups = handler.listGroups(context(object("run-1", "obj-1", "深圳证监局", "SZ")));

        assertEquals("深圳证监局", groups.get(0).getGroupId());
        assertEquals("深圳证监局", groups.get(0).getGroupName());
    }

    @Test
    void rejectsDuplicateRegionOrganizationNames() {
        TechRiskRunDao runDao = mock(TechRiskRunDao.class);
        when(runDao.selectRegionOrganizations(anyList())).thenReturn(Arrays.asList(
            organization("BJ1", "北京证监局"), organization("BJ2", "北京证监局")));
        TechRiskCsrcRegionSummaryStrategyHandler handler = new TechRiskCsrcRegionSummaryStrategyHandler(runDao);
        assertThrows(IllegalArgumentException.class, () -> handler.listGroups(context(
            object("run-1", "obj-1", "北京证监局", "BJ1"))));
    }

    private TechRiskSummaryStrategyContext context(TechRiskSummaryBatchObject... objects) {
        return new TechRiskSummaryStrategyContext("tenant-1", "security-org", "batch-1",
            LocalDateTime.of(2026, 9, 1, 10, 0), Arrays.asList(objects));
    }

    private TechRiskSummaryBatchObject object(String runId, String id, String regionName,
        String regionCode) {
        return new TechRiskSummaryBatchObject(runId, id, id, id, "cat", "类别", regionCode,
            regionName);
    }

    private TechRiskRegionOrganizationVo organization(String code, String name) {
        TechRiskRegionOrganizationVo value = new TechRiskRegionOrganizationVo();
        value.setOrgCode(code);
        value.setOrgName(name);
        return value;
    }
}
