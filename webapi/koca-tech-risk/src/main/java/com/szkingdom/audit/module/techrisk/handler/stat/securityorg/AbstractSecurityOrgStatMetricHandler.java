/*
 * <p>文件名称: AbstractStatMetricHandler.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.handler.stat.securityorg;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMetricHandler;

import java.util.Collections;
import java.util.Set;

/** 证券机构统计处理器基础类，仅维护领域归属和数据访问依赖。 */
public abstract class AbstractSecurityOrgStatMetricHandler implements TechRiskStatMetricHandler {

    protected final TechRiskSecurityOrgDao securityOrgDao;

    /**
     * 创建证券机构统计处理器。
     *
     * @param securityOrgDao 证券机构数据访问对象
     */
    protected AbstractSecurityOrgStatMetricHandler(TechRiskSecurityOrgDao securityOrgDao) {
        this.securityOrgDao = securityOrgDao;
    }

    /** 证券机构统计处理器统一支持证券机构领域。 */
    @Override
    public Set<String> getSupportedDomainCodes() {
        return Collections.singleton("SECURITY_ORG");
    }

}
