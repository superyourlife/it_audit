/*
 * <p>文件名称: SecurityOrgCiUnitMetricHandler.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.handler.metric.securityorg;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.metric.TechRiskMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.metric.TechRiskMetricHandlerUtils;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricLoadContext;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricValueVo;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 获取证券机构是否为关键信息基础设施单位。 */
@Component("securityOrgCiUnitMetricHandler")
public class SecurityOrgCiUnitMetricHandler implements TechRiskMetricHandler {

    private final TechRiskSecurityOrgDao securityOrgDao;

    /**
     * 创建证券机构关基单位指标处理器。
     *
     * @param securityOrgDao 证券机构数据访问对象
     */
    public SecurityOrgCiUnitMetricHandler(TechRiskSecurityOrgDao securityOrgDao) {
        this.securityOrgDao = securityOrgDao;
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        // 在固定指标处理器下拉中明确该处理器的数据含义。
        return "机构是否为关基机构获取类";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        // 排在证券机构通用取数和现有运算处理器之后。
        return 40;
    }

    /** {@inheritDoc} */
    @Override
    public Set<String> getSupportedDomainCodes() {
        // 关基单位标识来自证券机构主档，仅支持证券机构领域。
        return Collections.singleton("SECURITY_ORG");
    }

    /** {@inheritDoc} */
    @Override
    public List<TechRiskMetricValueVo> batchLoad(TechRiskMetricLoadContext context) {
        // 第一步：校验采集上下文并筛选具备机构编码的对象和有效指标。
        TechRiskMetricHandlerUtils.validateContext(context);
        List<TechRiskObject> objects = TechRiskMetricHandlerUtils.validObjects(context.getObjects());
        List<TechRiskMetric> metrics = TechRiskMetricHandlerUtils.validMetrics(context.getMetrics());
        if (objects.isEmpty() || metrics.isEmpty()) {
            return Collections.emptyList();
        }

        // 第二步：一次性查询本次对象对应的机构主档，未查询到的机构不生成指标值。
        List<String> orgCodes = objects.stream().map(TechRiskMetricHandlerUtils::resolveOrgCode).distinct()
            .collect(Collectors.toList());
        List<TechRiskSecurityOrgDao.CiUnitFlagRow> rows =
            securityOrgDao.selectCiUnitFlags(orgCodes);
        Map<String, TechRiskSecurityOrgDao.CiUnitFlagRow> rowIndex =
            (rows == null ? Collections.<TechRiskSecurityOrgDao.CiUnitFlagRow>emptyList() : rows)
                .stream()
                .filter(Objects::nonNull)
                .filter(row -> TechRiskMetricHandlerUtils.hasText(row.getOrgCode()))
                .collect(Collectors.toMap(row -> row.getOrgCode().trim(), Function.identity(),
                    (first, ignored) -> first));

        // 第三步：机构存在时将Y转换为true，其他标识统一转换为false。
        List<TechRiskMetricValueVo> values = new ArrayList<>();
        for (TechRiskObject object : objects) {
            TechRiskSecurityOrgDao.CiUnitFlagRow row = rowIndex.get(
                TechRiskMetricHandlerUtils.resolveOrgCode(object));
            if (row == null) {
                continue;
            }
            boolean ciUnit = "Y".equalsIgnoreCase(
                TechRiskMetricHandlerUtils.trimToNull(row.getCiUnitFlag()));
            for (TechRiskMetric metric : metrics) {
                values.add(TechRiskMetricHandlerUtils.value(object.getId(), metric,
                    Boolean.toString(ciUnit)));
            }
        }
        return values;
    }

}
