package com.szkingdom.audit.module.techrisk.handler.metric.securityorg;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;
import org.springframework.stereotype.Component;

import java.util.List;

/** 证券机构实时指标明细取数处理器。 */
@Component("securityOrgRealtimeMetricHandler")
public class SecurityOrgRealtimeMetricHandler extends AbstractSecurityOrgIndicatorMetricHandler {

    /**
     * 创建证券机构实时指标处理器。
     *
     * @param indicatorDataDao 证券机构指标数据访问对象
     */
    public SecurityOrgRealtimeMetricHandler(TechRiskSecurityOrgDao indicatorDataDao) {
        super(indicatorDataDao);
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "机构实时指标获取类";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 20;
    }

    @Override
    protected String resolveReportYear(TechRiskTimeRangeVo timeRange) {
        return timeRange.getTimePoint() != null ? timeRange.getTimePoint()
            : timeRange.getRealtimeReportYear();
    }

    /** {@inheritDoc} */
    @Override
    protected List<TechRiskSecurityOrgDao.IndicatorValueRow> selectLatestValues(
        List<String> orgCodes, List<String> metricCodes) {
        return indicatorDataDao.selectLatestRealtimeValues(orgCodes, metricCodes);
    }
}
