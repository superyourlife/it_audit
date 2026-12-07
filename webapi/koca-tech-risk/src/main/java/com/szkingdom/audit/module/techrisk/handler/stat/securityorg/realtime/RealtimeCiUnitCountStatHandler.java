/*
 * <p>文件名称: RealtimeCiUnitCountStatHandler.java</p>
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
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 按机构主档标识统计关键信息基础设施机构数量。 */
@Component("realtimeCiUnitCountStatHandler")
public class RealtimeCiUnitCountStatHandler extends AbstractSecurityOrgStatMetricHandler {

    /** 创建关基机构统计处理器。 */
    public RealtimeCiUnitCountStatHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao);
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "关基机构数量统计类";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 20;
    }

    /** {@inheritDoc} */
    @Override
    public TechRiskStatMeasureType getMeasureType() {
        return TechRiskStatMeasureType.NUMBER;
    }

    /** {@inheritDoc} */
    @Override
    public List<TechRiskStatMeasure> batchLoad(TechRiskStatMetricLoadContext context) {
        TechRiskSecurityOrgStatHandlerUtils.validateContext(context);
        List<TechRiskObject> objects = TechRiskSecurityOrgStatHandlerUtils.validObjects(
            context.getObjects());
        List<TechRiskMetric> metrics = TechRiskSecurityOrgStatHandlerUtils.validMetrics(
            context.getMetrics());
        if (objects.isEmpty() || metrics.isEmpty()) {
            return Collections.emptyList();
        }
        List<String> orgCodes = objects.stream()
            .map(TechRiskSecurityOrgStatHandlerUtils::resolveOrgCode).distinct()
            .collect(Collectors.toList());
        List<TechRiskSecurityOrgDao.CiUnitFlagRow> rows = securityOrgDao.selectCiUnitFlags(orgCodes);
        Map<String, TechRiskSecurityOrgDao.CiUnitFlagRow> flags = (rows == null
            ? Collections.<TechRiskSecurityOrgDao.CiUnitFlagRow>emptyList() : rows).stream()
            .filter(Objects::nonNull)
            .filter(row -> TechRiskSecurityOrgStatHandlerUtils.hasText(row.getOrgCode()))
            .collect(Collectors.toMap(row -> row.getOrgCode().trim(), Function.identity(),
                (first, ignored) -> first, LinkedHashMap::new));
        List<TechRiskStatMeasure> result = new ArrayList<>();
        for (TechRiskObject object : objects) {
            TechRiskSecurityOrgDao.CiUnitFlagRow row = flags.get(
                TechRiskSecurityOrgStatHandlerUtils.resolveOrgCode(object));
            long count = row != null && "Y".equalsIgnoreCase(row.getCiUnitFlag()) ? 1L : 0L;
            for (TechRiskMetric metric : metrics) {
                result.add(TechRiskSecurityOrgStatHandlerUtils.number(object.getId(),
                    metric.getMetricCode(), Long.toString(count), BigDecimal.valueOf(count)));
            }
        }
        return result;
    }

}
