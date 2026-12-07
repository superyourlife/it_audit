/*
 * <p>文件名称: TechRiskObjectDemoSyncHandler.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.handler.objectsync.common;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.objectsync.TechRiskObjectSyncHandler;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObjectSyncItem;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskOrganizationSourceItem;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/** 用于联调验证的证券机构对象同步处理类。 */
@Component("techRiskObjectDemoSyncHandler")
public class TechRiskObjectDemoSyncHandler extends TechRiskObjectSyncHandler {

    private final TechRiskSecurityOrgDao sourceDao;

    public TechRiskObjectDemoSyncHandler(TechRiskSecurityOrgDao sourceDao) {
        this.sourceDao = sourceDao;
    }

    @Override
    public String getDisplayName() {
        return "证券基金经营机构对象增量同步";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 10;
    }

    @Override
    public List<String> getSupportedDomainCodes() {
        return Arrays.asList("SECURITY_ORG", "SECURITY_COMPANY", "FUND_COMPANY");
    }

    @Override
    protected boolean shouldSyncScenes() {
        return true;
    }

    @Override
    protected boolean shouldInvalidateMissingCategories() {
        return true;
    }

    @Override
    public List<TechRiskObjectSyncItem> loadObjects(String domainId) {
        Assert.hasText(domainId, "所属领域不能为空");
        return sourceDao.selectSyncOrganizations().stream()
            .map(this::item)
            .collect(Collectors.toList());
    }

    private TechRiskObjectSyncItem item(TechRiskOrganizationSourceItem source) {
        Assert.hasText(source.getOrgCode(), "同步机构编码不能为空");
        Assert.hasText(source.getOrgName(), "同步机构名称不能为空：" + source.getOrgCode());
        Assert.hasText(source.getCategoryName(), "同步机构类型字典不存在：" + source.getOrgCode());
        return new TechRiskObjectSyncItem(source.getOrgName().trim(), source.getOrgCode().trim(),
            source.getCategoryName().trim(), source.getOrgCode().trim(),
            trimToNull(source.getOrgFullName()), trimToNull(source.getRegionName()));
    }

    private String trimToNull(String value) {
        if (value == null || value.trim().isEmpty()) {
            return null;
        }
        return value.trim();
    }
}
