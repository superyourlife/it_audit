/*
 * <p>文件名称: TechRiskMetricDependencyServiceImpl.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskMetricDao;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetricFormulaRules;
import com.szkingdom.audit.module.techrisk.service.TechRiskMetricDependencyService;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import jakarta.annotation.Resource;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

/** 科技风险指标公式反向依赖服务实现。 */
@Service("techRiskMetricDependencyService")
public class TechRiskMetricDependencyServiceImpl implements TechRiskMetricDependencyService {

    @Resource
    private TechRiskMetricDao metricDao;

    /** {@inheritDoc} */
    @Override
    public List<TechRiskMetric> resolveInvalidatedMetrics(String domainId,
        TechRiskMetric changedMetric) {
        // 第一步：校验领域和来源指标，避免跨领域构建错误依赖图。
        Assert.hasText(domainId, "领域主键不能为空");
        Assert.notNull(changedMetric, "变更指标不能为空");
        Assert.hasText(changedMetric.getMetricCode(), "变更指标编码不能为空");
        List<TechRiskMetric> metrics = metricDao.selectActiveByDomain(domainId);
        if (metrics == null || metrics.isEmpty()) {
            return new ArrayList<>();
        }
        Set<String> candidateCodes = metrics.stream().filter(metric -> metric != null
                && metric.getMetricCode() != null)
            .map(metric -> normalize(metric.getMetricCode())).collect(Collectors.toSet());

        // 第二步：从变更指标开始广度遍历反向公式引用，收集全部级联依赖编码。
        Set<String> invalidatedCodes = new HashSet<>();
        ArrayDeque<String> pendingCodes = new ArrayDeque<>();
        pendingCodes.add(normalize(changedMetric.getMetricCode()));
        while (!pendingCodes.isEmpty()) {
            String currentCode = pendingCodes.removeFirst();
            for (TechRiskMetric metric : metrics) {
                if (!isFormulaMetric(metric) || invalidatedCodes.contains(normalize(metric.getMetricCode()))) {
                    continue;
                }
                if (TechRiskMetricFormulaRules.extractReferences(metric.getFormulaContent(), candidateCodes)
                    .contains(currentCode)) {
                    String dependentCode = normalize(metric.getMetricCode());
                    invalidatedCodes.add(dependentCode);
                    pendingCodes.addLast(dependentCode);
                }
            }
        }

        // 第三步：按查询原始顺序返回强类型领域对象，保证提示和批量更新顺序稳定。
        List<TechRiskMetric> result = new ArrayList<>();
        for (TechRiskMetric metric : metrics) {
            if (metric != null && invalidatedCodes.contains(normalize(metric.getMetricCode()))) {
                result.add(metric);
            }
        }
        return result;
    }

    /** 判断指标是否为具有有效公式内容的启用运算指标。 */
    private boolean isFormulaMetric(TechRiskMetric metric) {
        // 只分析当前仍启用且具备公式内容的运算指标。
        return metric != null && metric.isActive()
            && "FORMULA".equalsIgnoreCase(metric.getSourceType())
            && metric.getFormulaContent() != null && !metric.getFormulaContent().trim().isEmpty()
            && metric.getMetricCode() != null;
    }

    /** 将指标编码标准化为公式规则使用的大写形式。 */
    private String normalize(String metricCode) {
        // 调用方已校验必填，仍对内部空值做安全处理。
        return metricCode == null ? "" : metricCode.toUpperCase(Locale.ROOT);
    }
}
