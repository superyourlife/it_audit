package com.szkingdom.audit.module.techrisk.handler.objectsync.common;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObjectSyncItem;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskOrganizationSourceItem;
import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class TechRiskObjectDemoSyncHandlerTest {

    @Test
    void loadObjectsMapsInstitutionMasterDataToCurrentDomainSyncItems() {
        TechRiskSecurityOrgDao sourceDao = mock(TechRiskSecurityOrgDao.class);
        TechRiskOrganizationSourceItem source = new TechRiskOrganizationSourceItem();
        source.setOrgCode("ORG001");
        source.setOrgName("测试证券");
        source.setOrgFullName("测试证券股份有限公司");
        source.setCategoryName("证券公司");
        source.setRegionName("深圳证监局");
        when(sourceDao.selectSyncOrganizations()).thenReturn(Collections.singletonList(source));

        TechRiskObjectDemoSyncHandler handler = new TechRiskObjectDemoSyncHandler(sourceDao);
        List<TechRiskObjectSyncItem> items = handler.loadObjects("DOMAIN001");

        assertEquals(1, items.size());
        TechRiskObjectSyncItem item = items.get(0);
        assertEquals("测试证券", item.getObjectName());
        assertEquals("ORG001", item.getObjectCode());
        assertEquals("证券公司", item.getCategoryName());
        assertEquals("ORG001", item.getSourceId());
        assertEquals("测试证券股份有限公司", item.getObjectDesc());
        assertEquals("深圳证监局", item.getSceneName());
    }
}
