package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskRunDao;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunObject;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskRegionOrganizationVo;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** 批次执行时证监局编码可信映射测试。 */
class TechRiskRunRegionResolverTest {
    /** 唯一名称匹配应将证监局机构编码固化到全部辖区机构。 */
    @Test
    void resolvesUniqueRegulatorOrganizationCode() {
        TechRiskRunDao runDao = mock(TechRiskRunDao.class);
        TechRiskRunRegionResolver resolver = new TechRiskRunRegionResolver(runDao);
        TechRiskRunObject first = object("object-1", "深圳证监局");
        TechRiskRunObject second = object("object-2", "深圳证监局");
        when(runDao.selectRegionOrganizations(Collections.singletonList("深圳证监局")))
            .thenReturn(Collections.singletonList(region("JG-SZ", "深圳证监局")));

        resolver.resolve(Arrays.asList(first, second));

        assertEquals("JG-SZ", first.getRegionCode());
        assertEquals("JG-SZ", second.getRegionCode());
    }

    /** 重名机构不得使用MIN等方式静默选择证监局编码。 */
    @Test
    void rejectsAmbiguousRegulatorOrganizationName() {
        TechRiskRunDao runDao = mock(TechRiskRunDao.class);
        TechRiskRunRegionResolver resolver = new TechRiskRunRegionResolver(runDao);
        when(runDao.selectRegionOrganizations(Collections.singletonList("深圳证监局")))
            .thenReturn(Arrays.asList(region("JG-SZ-1", "深圳证监局"),
                region("JG-SZ-2", "深圳证监局")));

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> resolver.resolve(Collections.singletonList(object("object-1", "深圳证监局"))));

        assertEquals("证监局机构名称无法唯一映射：深圳证监局", error.getMessage());
    }

    /** 主档不存在时使用证监局名称作为辖区编码。 */
    @Test
    void usesRegionNameWhenRegulatorOrganizationIsUnknown() {
        TechRiskRunDao runDao = mock(TechRiskRunDao.class);
        TechRiskRunRegionResolver resolver = new TechRiskRunRegionResolver(runDao);
        when(runDao.selectRegionOrganizations(Collections.singletonList("湖南证监局")))
            .thenReturn(Collections.emptyList());
        TechRiskRunObject object = object("object-1", "湖南证监局");

        resolver.resolve(Collections.singletonList(object));

        assertEquals("湖南证监局", object.getRegionCode());
    }

    /** 机构主档未维护证监局时不阻断批次，该机构证监局编码保持为空。 */
    @Test
    void leavesRegionEmptyWhenInstitutionHasNoRegulator() {
        TechRiskRunDao runDao = mock(TechRiskRunDao.class);
        TechRiskRunRegionResolver resolver = new TechRiskRunRegionResolver(runDao);
        when(runDao.selectRegionOrganizations(Collections.singletonList("深圳证监局")))
            .thenReturn(Collections.singletonList(region("JG-SZ", "深圳证监局")));
        TechRiskRunObject withRegion = object("object-1", "深圳证监局");
        TechRiskRunObject withoutRegion = object("object-2", " ");

        resolver.resolve(Arrays.asList(withRegion, withoutRegion));

        assertEquals("JG-SZ", withRegion.getRegionCode());
        assertNull(withoutRegion.getRegionCode());
    }

    /** 创建仅包含辖区名称的批次对象。 */
    private TechRiskRunObject object(String id, String regionName) {
        TechRiskRunObject object = new TechRiskRunObject();
        object.setId(id); object.setRegionName(regionName);
        return object;
    }

    /** 创建证监局机构候选项。 */
    private TechRiskRegionOrganizationVo region(String code, String name) {
        TechRiskRegionOrganizationVo region = new TechRiskRegionOrganizationVo();
        region.setOrgCode(code); region.setOrgName(name);
        return region;
    }
}
