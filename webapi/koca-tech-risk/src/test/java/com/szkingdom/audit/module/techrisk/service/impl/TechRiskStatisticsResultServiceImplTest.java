package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskRunDao;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunBatch;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskOrganizationInfoVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskStatisticsResultVo;
import com.szkingdom.koca.admin.tenant.holder.TenantIdHolder;
import com.szkingdom.koca.auth.bean.AuthRole;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolderStrategy;
import com.szkingdom.koca.auth.util.ApplicationContextUtils;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.context.ApplicationContext;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

/** 统计结果可信权限及下钻测试。 */
class TechRiskStatisticsResultServiceImplTest {
    /** 清理静态上下文。 */
    @AfterEach
    void tearDown() {
        TenantIdHolder.clear();
        new ApplicationContextUtils().setApplicationContext(null);
    }

    /** 科技司只能读取全部汇总，并可以下钻本批次全部机构。 */
    @Test
    void regulatorReadsIndustryAndAllOrganizations() {
        Fixture fixture = fixture("科技司统计角色", "TECH-ORG");

        TechRiskStatisticsResultVo result = fixture.service.queryResult("batch-1");

        assertEquals("ALL", result.getScopeType());
        assertTrue(result.getCanDrillDown());
        verify(fixture.runDao).selectStatisticsResults("tenant-1", "batch-1", "ALL", "ALL");
        verify(fixture.runDao).selectStatisticsOrganizations("tenant-1", "batch-1", null, null);
    }

    /** 证监局按自身机构编码匹配对象分类编码快照并限制下钻。 */
    @Test
    void csrcOfficeReadsOwnRegionFromTrustedOrganization() {
        Fixture fixture = fixture("深圳证监局角色", "JG-SZ");
        when(fixture.runDao.selectOrganization("JG-SZ"))
            .thenReturn(organization("JG-SZ", "深圳证监局"));

        TechRiskStatisticsResultVo result = fixture.service.queryResult("batch-1");

        assertEquals("CATEGORY", result.getScopeType());
        assertEquals("JG-SZ", result.getScopeCode());
        verify(fixture.runDao).selectStatisticsResults("tenant-1", "batch-1", "CATEGORY", "JG-SZ");
        verify(fixture.runDao).selectStatisticsOrganizations("tenant-1", "batch-1", "CATEGORY", "JG-SZ");
    }

    /** 普通机构只能读取自身结果，不能下钻其他机构。 */
    @Test
    void institutionReadsOnlyItself() {
        Fixture fixture = fixture("机构用户", "ORG-1");

        TechRiskStatisticsResultVo result = fixture.service.queryResult("batch-1");

        assertEquals("ORG", result.getScopeType());
        assertEquals("ORG-1", result.getScopeCode());
        assertFalse(result.getCanDrillDown());
        verify(fixture.runDao).selectStatisticsResults("tenant-1", "batch-1", "ORG", "ORG-1");
        verify(fixture.runDao).selectStatisticsOrganizations("tenant-1", "batch-1", "ORG", "ORG-1");
    }

    /** 请求体不能传角色或机构编码，权限只能来自认证上下文。 */
    @Test
    void failsClosedWhenTrustedOrganizationIsMissing() {
        Fixture fixture = fixture("证监局角色", null);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> fixture.service.queryResult("batch-1"));

        assertEquals("当前登录用户机构编码不存在", error.getMessage());
    }

    /** 建立带可信认证上下文的服务夹具。 */
    private Fixture fixture(String roleName, String orgCode) {
        TechRiskRunDao runDao = mock(TechRiskRunDao.class);
        TechRiskStatisticsResultServiceImpl service = new TechRiskStatisticsResultServiceImpl();
        ReflectionTestUtils.setField(service, "runDao", runDao);
        TenantIdHolder.setTenantId("tenant-1");
        TrustedPrincipal principal = new TrustedPrincipal();
        principal.setUserNo("user-1");
        AuthRole role = mock(AuthRole.class);
        when(role.getRoleName()).thenReturn(roleName);
        principal.setAuthRoles(Collections.singleton(role));
        Map<String, Object> orgInfo = new HashMap<>();
        if (orgCode != null) { orgInfo.put("orgCode", orgCode); }
        principal.setOthers(Collections.singletonMap("orgInfo", orgInfo));
        AuthContextHolderStrategy holderStrategy = () -> principal;
        ApplicationContext applicationContext = mock(ApplicationContext.class);
        when(applicationContext.getBean(AuthContextHolderStrategy.class)).thenReturn(holderStrategy);
        new ApplicationContextUtils().setApplicationContext(applicationContext);
        TechRiskRunBatch batch = new TechRiskRunBatch();
        batch.setId("batch-1"); batch.setStatisticsStatus("SUCCESS");
        when(runDao.selectBatch("tenant-1", "batch-1")).thenReturn(batch);
        when(runDao.selectStatisticsResults(eq("tenant-1"), eq("batch-1"),
            eq(roleName.contains("科技司") ? "ALL" : roleName.contains("证监局") ? "CATEGORY" : "ORG"),
            org.mockito.ArgumentMatchers.anyString())).thenReturn(Collections.emptyList());
        when(runDao.selectStatisticsOrganizations(eq("tenant-1"), eq("batch-1"),
            org.mockito.ArgumentMatchers.nullable(String.class),
            org.mockito.ArgumentMatchers.nullable(String.class))).thenReturn(Collections.emptyList());
        return new Fixture(runDao, service);
    }

    /** 创建可信组织主档。 */
    private TechRiskOrganizationInfoVo organization(String code, String name) {
        TechRiskOrganizationInfoVo organization = new TechRiskOrganizationInfoVo();
        organization.setOrgCode(code); organization.setOrgName(name);
        return organization;
    }

    /** 服务测试依赖。 */
    private static class Fixture {
        private final TechRiskRunDao runDao;
        private final TechRiskStatisticsResultServiceImpl service;

        /** 保存当前测试依赖。 */
        private Fixture(TechRiskRunDao runDao, TechRiskStatisticsResultServiceImpl service) {
            this.runDao = runDao; this.service = service;
        }
    }
}
