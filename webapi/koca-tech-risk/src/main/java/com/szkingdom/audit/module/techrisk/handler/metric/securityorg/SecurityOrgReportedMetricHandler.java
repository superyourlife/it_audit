/*
 * <p>文件名称: SecurityOrgReportedMetricHandler.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.handler.metric.securityorg;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;
import org.springframework.stereotype.Component;

import java.util.List;

/** 证券机构领域上报指标的基础通用数据采集器。 */
@Component("securityOrgReportedMetricHandler")
public class SecurityOrgReportedMetricHandler extends AbstractSecurityOrgIndicatorMetricHandler {

    /**
     * 创建证券机构年报指标处理器。
     *
     * @param indicatorDataDao 证券机构指标数据访问对象
     */
    public SecurityOrgReportedMetricHandler(TechRiskSecurityOrgDao indicatorDataDao) {
        super(indicatorDataDao);
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "机构年报指标获取类";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 10;
    }

    /** {@inheritDoc} */
    @Override
    protected String resolveReportYear(TechRiskTimeRangeVo timeRange) {
        return timeRange.getTimePoint() != null ? timeRange.getTimePoint()
            : timeRange.getAnnualReportYear();
    }

    /** {@inheritDoc} */
    @Override
    protected List<TechRiskSecurityOrgDao.IndicatorValueRow> selectLatestValues(
        List<String> orgCodes, List<String> metricCodes) {
        return indicatorDataDao.selectLatestAnnualValues(orgCodes, metricCodes);
    }
}
