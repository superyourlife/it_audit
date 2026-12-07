/*
 * <p>文件名称: AbstractReportStatMetricHandler.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.handler.stat.securityorg;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasure;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMetricLoadContext;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.stream.Collectors;

/** 年报和实时统计处理器按机构批量取数的公共实现。 */
public abstract class AbstractSecurityOrgReportStatMetricHandler
    extends AbstractSecurityOrgStatMetricHandler {

    /**
     * 创建证券机构报送类统计处理器。
     *
     * @param securityOrgDao 证券机构数据访问对象
     */
    protected AbstractSecurityOrgReportStatMetricHandler(TechRiskSecurityOrgDao securityOrgDao) {
        super(securityOrgDao);
    }

    /** 批量读取当前处理器支持的所有指标，并为每个机构补齐统计结果。 */
    @Override
    public List<TechRiskStatMeasure> batchLoad(TechRiskStatMetricLoadContext context) {
        TechRiskSecurityOrgStatHandlerUtils.validateContextWithTimeRange(context,
            "统计时间范围不能为空");
        List<TechRiskObject> objects = TechRiskSecurityOrgStatHandlerUtils.validObjects(
            context.getObjects());
        List<TechRiskMetric> metrics = TechRiskSecurityOrgStatHandlerUtils.validMetrics(
            context.getMetrics());
        if (objects.isEmpty() || metrics.isEmpty()) {
            return Collections.emptyList();
        }
        // 一次批量查询当前处理器所需的全部机构和底层指标，避免逐机构访问数据库。
        List<String> orgCodes = objects.stream()
            .map(TechRiskSecurityOrgStatHandlerUtils::resolveOrgCode).distinct()
            .collect(Collectors.toList());
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows = selectRows(orgCodes, sourceCodes());
        Map<String, List<TechRiskSecurityOrgDao.IndicatorValueRow>> rowsByOrg =
            (rows == null ? Collections.<TechRiskSecurityOrgDao.IndicatorValueRow>emptyList() : rows)
                .stream().filter(Objects::nonNull).collect(Collectors.groupingBy(
                    TechRiskSecurityOrgDao.IndicatorValueRow::getOrgCode, LinkedHashMap::new,
                    Collectors.toList()));
        // 按对象补齐结果；没有有效报送的机构返回可追踪的失败度量。
        List<TechRiskStatMeasure> result = new ArrayList<>();
        for (TechRiskObject object : objects) {
            List<TechRiskSecurityOrgDao.IndicatorValueRow> objectRows = rowsByOrg.get(
                TechRiskSecurityOrgStatHandlerUtils.resolveOrgCode(object));
            boolean hasReport = objectRows != null;
            for (TechRiskMetric metric : metrics) {
                TechRiskStatMeasure measure = hasReport
                    ? calculate(object.getId(), metric, objectRows, context)
                    : TechRiskSecurityOrgStatHandlerUtils.failed(object.getId(),
                        metric.getMetricCode(), "NO_REPORT", "没有最新有效报送");
                if (hasReport && measure != null && measure.getDistinctValues() == null) {
                    measure.setDistinctValues(objectRows.stream()
                        .filter(Objects::nonNull)
                        .map(TechRiskSecurityOrgDao.IndicatorValueRow::getIndicatorValue)
                        .filter(TechRiskSecurityOrgStatHandlerUtils::hasText)
                        .map(String::trim).collect(Collectors.toList()));
                }
                result.add(measure);
            }
        }
        return result;
    }

    /** 查询当前处理器对应的有效年报或实时明细。 */
    protected abstract List<TechRiskSecurityOrgDao.IndicatorValueRow> selectRows(
        List<String> orgCodes, List<String> sourceCodes);

    /** 返回本批次一次查询所需的底层指标编码。 */
    protected abstract List<String> sourceCodes();

    /** 计算单机构单模型指标的强类型度量。 */
    protected abstract TechRiskStatMeasure calculate(String objectId, TechRiskMetric metric,
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows, TechRiskStatMetricLoadContext context);

}
