/*
 * <p>文件名称: RealtimeSecurityEventCountStatHandler.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.handler.stat.securityorg.realtime;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.AbstractSecurityOrgStatMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.securityorg.TechRiskSecurityOrgStatHandlerUtils;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMetricLoadContext;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasure;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasureType;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.Year;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 按机构统计安全事件记录数，供统计引擎跨机构求和。 */
@Component("realtimeSecurityEventCountStatHandler")
public class RealtimeSecurityEventCountStatHandler extends AbstractSecurityOrgStatMetricHandler {

    /** 创建安全事件统计处理器。 */
    public RealtimeSecurityEventCountStatHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao);
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "安全事件数量统计类";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 10;
    }

    /** {@inheritDoc} */
    @Override
    public TechRiskStatMeasureType getMeasureType() {
        return TechRiskStatMeasureType.NUMBER;
    }

    /** {@inheritDoc} */
    @Override
    public List<TechRiskStatMeasure> batchLoad(TechRiskStatMetricLoadContext context) {
        TechRiskSecurityOrgStatHandlerUtils.validateContextWithTimeRange(context,
            "安全事件统计时间范围不能为空");
        List<TechRiskObject> objects = TechRiskSecurityOrgStatHandlerUtils.validObjects(
            context.getObjects());
        List<TechRiskMetric> metrics = TechRiskSecurityOrgStatHandlerUtils.validMetrics(
            context.getMetrics());
        if (objects.isEmpty() || metrics.isEmpty()) {
            return Collections.emptyList();
        }

        LocalDateTime start = Year.now().atDay(1).atStartOfDay();
        List<String> orgCodes = objects.stream()
            .map(TechRiskSecurityOrgStatHandlerUtils::resolveOrgCode).distinct()
            .collect(Collectors.toList());
        List<TechRiskSecurityOrgDao.SecurityEventCountRow> rows =
            securityOrgDao.selectSecurityEventCounts(orgCodes, start, start.plusYears(1), true);
        Map<String, TechRiskSecurityOrgDao.SecurityEventCountRow> countIndex =
            (rows == null ? Collections.<TechRiskSecurityOrgDao.SecurityEventCountRow>emptyList()
                : rows).stream().filter(Objects::nonNull)
                .filter(row -> TechRiskSecurityOrgStatHandlerUtils.hasText(row.getOrgCode()))
                .collect(Collectors.toMap(row -> row.getOrgCode().trim(), Function.identity(),
                    (first, ignored) -> first, LinkedHashMap::new));

        List<TechRiskStatMeasure> result = new ArrayList<>();
        for (TechRiskObject object : objects) {
            TechRiskSecurityOrgDao.SecurityEventCountRow row = countIndex.get(
                TechRiskSecurityOrgStatHandlerUtils.resolveOrgCode(object));
            long eventCount = row == null || row.getEventCount() == null ? 0L : row.getEventCount();
            for (TechRiskMetric metric : metrics) {
                result.add(TechRiskSecurityOrgStatHandlerUtils.number(object.getId(),
                    metric.getMetricCode(), Long.toString(eventCount),
                    BigDecimal.valueOf(eventCount)));
            }
        }
        return result;
    }
}
