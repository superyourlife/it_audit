package com.szkingdom.audit.module.techrisk.handler.stat.securityorg;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;

import java.util.List;

/** 实时统计处理器基类，复用证券机构统一最新实时明细查询。 */
public abstract class AbstractSecurityOrgRealtimeStatMetricHandler
    extends AbstractSecurityOrgReportStatMetricHandler {

    /**
     * 创建证券机构实时报送统计处理器。
     *
     * @param securityOrgDao 证券机构数据访问对象
     */
    protected AbstractSecurityOrgRealtimeStatMetricHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao);
    }

    @Override
    protected List<TechRiskSecurityOrgDao.IndicatorValueRow> selectRows(
        List<String> orgCodes, List<String> sourceCodes) {
        return securityOrgDao.selectLatestRealtimeValues(orgCodes, sourceCodes);
    }
}
