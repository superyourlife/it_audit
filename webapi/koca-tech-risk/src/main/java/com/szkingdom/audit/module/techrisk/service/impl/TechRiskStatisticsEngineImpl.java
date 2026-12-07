/*
 * <p>文件名称: TechRiskStatisticsEngineImpl.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasure;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModelMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunObject;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunStat;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunStatResult;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunSummaryGroup;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunSummaryMember;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunSummaryStrategy;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskStatisticsCalculation;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetricFormulaEvaluator;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetricFormulaRules;
import com.szkingdom.audit.module.techrisk.service.TechRiskStatisticsEngine;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 统计指标机构明细及三级汇总的默认领域实现。 */
@Service("techRiskStatisticsEngine")
public class TechRiskStatisticsEngineImpl implements TechRiskStatisticsEngine {
    private static final int ERROR_MESSAGE_LIMIT = 1900;
    /** 结果状态：范围内全部为空值 / 不适用 / 未报送。 */
    public static final String STATUS_EMPTY = "EMPTY";
    private static final String PERCENT_UNIT = "%";

    /** {@inheritDoc} */
    @Override
    public TechRiskStatisticsCalculation calculate(String batchId, String tenantId,
        List<TechRiskModelMetric> metrics, List<TechRiskRunObject> objects,
        List<TechRiskStatMeasure> measures) {
        return calculate(batchId, tenantId, metrics, List.of(), objects, measures);
    }

    /** 使用隐藏依赖参与统计，但只持久化模型显式配置的指标。 */
    public TechRiskStatisticsCalculation calculate(String batchId, String tenantId,
        List<TechRiskModelMetric> metrics, List<TechRiskModelMetric> dependencyMetrics,
        List<TechRiskRunObject> objects, List<TechRiskStatMeasure> measures) {
        // 第一步：校验稳定批次输入并为处理器度量建立批量内存索引。
        Assert.hasText(batchId, "统计批次编号不能为空");
        Assert.notNull(metrics, "统计指标不能为空"); Assert.notNull(objects, "统计对象不能为空");
        Assert.notNull(measures, "统计度量不能为空");
        Map<String, TechRiskStatMeasure> measureIndex = measures.stream().filter(Objects::nonNull)
            .collect(Collectors.toMap(item -> key(item.getObjectId(), item.getMetricCode()),
                Function.identity(), (first, ignored) -> first, LinkedHashMap::new));
        // 第二步：每个模型指标、每个机构均形成明细，缺失度量作为可隔离失败保留。
        List<TechRiskRunStat> details = new ArrayList<>();
        List<TechRiskRunStat> hiddenDetails = new ArrayList<>();
        List<TechRiskRunStatResult> results = new ArrayList<>();
        List<TechRiskModelMetric> formulaMetrics = new ArrayList<>();
        List<TechRiskModelMetric> allMetrics = new ArrayList<>(metrics);
        if (dependencyMetrics != null) { allMetrics.addAll(dependencyMetrics); }
        Set<String> visibleMetricCodes = metrics.stream().filter(Objects::nonNull)
            .map(TechRiskModelMetric::getMetricCode).filter(Objects::nonNull)
            .map(this::normalizeMetricCode).collect(Collectors.toSet());
        for (TechRiskModelMetric metric : allMetrics) {
            if (metric.getFormulaContent() != null && !metric.getFormulaContent().trim().isEmpty()) {
                formulaMetrics.add(metric);
                continue;
            }
            List<DetailContext> contexts = buildDetails(batchId, tenantId, metric, objects,
                measureIndex, visibleMetricCodes.contains(normalizeMetricCode(metric.getMetricCode()))
                    ? details : hiddenDetails);
            appendOrganizationResults(metric, contexts, results);
            appendGroupedResults(metric, contexts, results);
        }
        formulaMetrics = orderFormulaMetrics(formulaMetrics, allMetrics);
        calculateFormulaResults(formulaMetrics, results);
        results.removeIf(result -> !visibleMetricCodes.contains(
            normalizeMetricCode(result.getMetricCode())));
        // 第三步：根据全量明细形成独立统计状态，不影响评分分支状态。
        TechRiskStatisticsCalculation calculation = new TechRiskStatisticsCalculation();
        calculation.setDetails(details); calculation.setResults(results);
        boolean missingCategoryCode = objects.stream().anyMatch(item -> !hasText(item.getCategoryCode()));
        String status = resolveStatus(details);
        if (missingCategoryCode && "SUCCESS".equals(status)) { status = "PARTIAL_SUCCESS"; }
        calculation.setStatisticsStatus(status);
        return calculation;
    }

    /**
     * 计算一个批次配置的全部汇总策略。机构明细在本方法中只构造一次，分组结果按策略快照隔离。
     */
    @Override
    public TechRiskStatisticsCalculation calculateWithSummaryStrategies(String batchId,
        String tenantId, List<TechRiskModelMetric> metrics, List<TechRiskRunObject> objects,
        List<TechRiskStatMeasure> measures, List<TechRiskRunSummaryStrategy> strategies,
        List<TechRiskRunSummaryGroup> groups, List<TechRiskRunSummaryMember> members) {
        return calculateWithSummaryStrategies(batchId, tenantId, metrics, List.of(), objects,
            measures, strategies, groups, members);
    }

    /** 使用隐藏依赖参与统计，但只持久化模型显式配置的指标。 */
    @Override
    public TechRiskStatisticsCalculation calculateWithSummaryStrategies(String batchId,
        String tenantId, List<TechRiskModelMetric> metrics,
        List<TechRiskModelMetric> dependencyMetrics, List<TechRiskRunObject> objects,
        List<TechRiskStatMeasure> measures, List<TechRiskRunSummaryStrategy> strategies,
        List<TechRiskRunSummaryGroup> groups, List<TechRiskRunSummaryMember> members) {
        Assert.hasText(batchId, "统计批次编号不能为空");
        Assert.notNull(metrics, "统计指标不能为空");
        Assert.notNull(objects, "统计对象不能为空");
        Assert.notNull(measures, "统计度量不能为空");
        List<TechRiskRunSummaryStrategy> effectiveStrategies = strategies == null
            ? List.of() : strategies;
        List<TechRiskRunSummaryGroup> effectiveGroups = groups == null ? List.of() : groups;
        List<TechRiskRunSummaryMember> effectiveMembers = members == null ? List.of() : members;
        List<TechRiskModelMetric> allMetrics = new ArrayList<>(metrics);
        if (dependencyMetrics != null) { allMetrics.addAll(dependencyMetrics); }
        Set<String> visibleMetricCodes = metrics.stream().filter(Objects::nonNull)
            .map(TechRiskModelMetric::getMetricCode).filter(Objects::nonNull)
            .map(this::normalizeMetricCode).collect(Collectors.toSet());

        Map<String, TechRiskStatMeasure> measureIndex = measures.stream().filter(Objects::nonNull)
            .collect(Collectors.toMap(item -> key(item.getObjectId(), item.getMetricCode()),
                Function.identity(), (first, ignored) -> first, LinkedHashMap::new));
        List<TechRiskRunStat> details = new ArrayList<>();
        List<TechRiskRunStat> hiddenDetails = new ArrayList<>();
        List<TechRiskModelMetric> formulas = new ArrayList<>();
        List<TechRiskRunStatResult> results = new ArrayList<>();
        Map<String, DetailContext> contextByRunObject = new LinkedHashMap<>();
        Map<String, DetailContext> contextByObject = new LinkedHashMap<>();
        // 明细按对象/指标构造一次，策略仅引用同一份明细进行聚合。
        for (TechRiskModelMetric metric : allMetrics) {
            if (metric.getFormulaContent() != null && !metric.getFormulaContent().trim().isEmpty()) {
                formulas.add(metric);
                continue;
            }
            List<DetailContext> contexts = buildDetails(batchId, tenantId, metric, objects,
                measureIndex, visibleMetricCodes.contains(normalizeMetricCode(metric.getMetricCode()))
                    ? details : hiddenDetails);
            // 保留机构级结果，兼容对象统计查询；策略汇总仍复用同一批明细单独生成。
            if (visibleMetricCodes.contains(normalizeMetricCode(metric.getMetricCode()))) {
                appendOrganizationResults(metric, contexts, results);
            }
            for (DetailContext context : contexts) {
                contextByRunObject.put(context.object.getId() + "\u0000" + metric.getId(), context);
                contextByObject.put(context.object.getObjectId() + "\u0000" + metric.getId(), context);
            }
        }
        formulas = orderFormulaMetrics(formulas, allMetrics);
        // 公式指标若已由统一取值阶段得到机构度量，也必须落机构明细，供对象下钻展示。
        for (TechRiskModelMetric formula : formulas) {
            if (!visibleMetricCodes.contains(normalizeMetricCode(formula.getMetricCode()))) {
                continue;
            }
            List<DetailContext> contexts = buildDetails(batchId, tenantId, formula, objects,
                measureIndex, details);
            appendOrganizationResults(formula, contexts, results);
        }

        Map<String, List<TechRiskRunSummaryGroup>> groupsByStrategy = effectiveGroups.stream()
            .collect(Collectors.groupingBy(TechRiskRunSummaryGroup::getSummaryStrategyId,
                LinkedHashMap::new, Collectors.toList()));
        Map<String, List<TechRiskRunSummaryMember>> membersByGroup = effectiveMembers.stream()
            .collect(Collectors.groupingBy(TechRiskRunSummaryMember::getSummaryGroupId,
                LinkedHashMap::new, Collectors.toList()));
        Map<String, List<DetailContext>> contextsByGroup = new LinkedHashMap<>();
        for (TechRiskRunSummaryStrategy strategy : effectiveStrategies) {
            if (strategy == null) {
                continue;
            }
            for (TechRiskRunSummaryGroup group : groupsByStrategy.getOrDefault(strategy.getId(), List.of())) {
                List<DetailContext> groupContexts = new ArrayList<>();
                for (TechRiskRunSummaryMember member : membersByGroup.getOrDefault(group.getId(), List.of())) {
                    String runObjectId = member.getRunObjectId();
                    for (TechRiskModelMetric metric : allMetrics) {
                        DetailContext context = contextByRunObject.get(runObjectId + "\u0000" + metric.getId());
                        if (context == null) {
                            context = contextByObject.get(member.getObjectId() + "\u0000" + metric.getId());
                        }
                        if (context != null && !groupContexts.contains(context)) {
                            groupContexts.add(context);
                        }
                    }
                }
                contextsByGroup.put(group.getId(), groupContexts);
                for (TechRiskModelMetric metric : allMetrics) {
                    if (formulas.contains(metric)) {
                        continue;
                    }
                    List<TechRiskRunStat> metricDetails = groupContexts.stream()
                        .filter(item -> metric.getId().equals(item.detail.getModelMetricId()))
                        .map(item -> item.detail).collect(Collectors.toList());
                    results.add(aggregate(metric, strategy.getId(), group.getId(),
                        group.getGroupType(), group.getGroupCode(), group.getGroupName(), metricDetails));
                }
            }
        }
        appendFormulaSummaryResults(formulas, effectiveStrategies, effectiveGroups,
            contextsByGroup, results);
        results.removeIf(result -> !visibleMetricCodes.contains(
            normalizeMetricCode(result.getMetricCode())));
        TechRiskStatisticsCalculation calculation = new TechRiskStatisticsCalculation();
        calculation.setDetails(details);
        calculation.setResults(results);
        calculation.setStatisticsStatus(resolveStatus(details));
        return calculation;
    }

    /** 使用已持久化的机构明细计算一个策略分组，结果携带快照主键。 */
    @Override
    public TechRiskStatisticsCalculation calculateSummaryStrategy(String batchId, String tenantId,
        TechRiskRunSummaryStrategy strategy, TechRiskRunSummaryGroup group,
        List<TechRiskRunSummaryMember> members, List<TechRiskModelMetric> metrics,
        List<TechRiskRunStat> runStats) {
        Assert.notNull(strategy, "汇总策略快照不能为空");
        Assert.notNull(group, "汇总分组快照不能为空");
        List<TechRiskRunSummaryMember> effectiveMembers = members == null ? List.of() : members;
        List<TechRiskRunStat> effectiveStats = runStats == null ? List.of() : runStats;
        Set<String> memberIds = effectiveMembers.stream().map(TechRiskRunSummaryMember::getRunObjectId)
            .filter(Objects::nonNull).collect(Collectors.toSet());
        List<TechRiskRunStatResult> results = new ArrayList<>();
        for (TechRiskModelMetric metric : metrics == null ? List.<TechRiskModelMetric>of() : metrics) {
            List<TechRiskRunStat> selected = effectiveStats.stream()
                .filter(item -> memberIds.contains(item.getRunObjectId()))
                .filter(item -> Objects.equals(metric.getId(), item.getModelMetricId()))
                .collect(Collectors.toList());
            results.add(aggregate(metric, strategy.getId(), group.getId(), group.getGroupType(),
                group.getGroupCode(), group.getGroupName(), selected));
        }
        TechRiskStatisticsCalculation calculation = new TechRiskStatisticsCalculation();
        calculation.setDetails(effectiveStats);
        calculation.setResults(results);
        calculation.setStatisticsStatus(resolveStatus(effectiveStats));
        return calculation;
    }

    /** 为每个策略分组计算公式指标，依赖查找同时包含策略和分组维度。 */
    private void appendFormulaSummaryResults(List<TechRiskModelMetric> formulas,
        List<TechRiskRunSummaryStrategy> strategies, List<TechRiskRunSummaryGroup> groups,
        Map<String, List<DetailContext>> contextsByGroup, List<TechRiskRunStatResult> results) {
        for (TechRiskModelMetric metric : formulas) {
            Set<String> availableCodes = results.stream().map(TechRiskRunStatResult::getMetricCode)
                .filter(Objects::nonNull).collect(Collectors.toSet());
            List<String> refs = TechRiskMetricFormulaRules.extractReferences(metric.getFormulaContent(), availableCodes);
            for (TechRiskRunSummaryStrategy strategy : strategies) {
                for (TechRiskRunSummaryGroup group : groups) {
                    if (!Objects.equals(strategy.getId(), group.getSummaryStrategyId())) {
                        continue;
                    }
                    List<TechRiskRunStatResult> scoped = results.stream()
                        .filter(item -> Objects.equals(strategy.getId(), item.getSummaryStrategyId()))
                        .filter(item -> Objects.equals(group.getId(), item.getSummaryGroupId()))
                        .collect(Collectors.toList());
                    TechRiskRunStatResult result = baseResult(metric, strategy.getId(), group.getId(),
                        group.getGroupType(), group.getGroupCode(), group.getGroupName());
                    try {
                        List<TechRiskMetricFormulaEvaluator.VariableValue> vars = new ArrayList<>();
                        for (String ref : refs) {
                            TechRiskRunStatResult dependency = scoped.stream()
                                .filter(item -> ref.equalsIgnoreCase(item.getMetricCode())).findFirst().orElse(null);
                            vars.add(TechRiskMetricFormulaEvaluator.VariableValue.number(ref,
                                dependency == null ? null : dependency.getResultValue()));
                        }
                        TechRiskMetricFormulaEvaluator.EvaluationResult evaluated =
                            TechRiskMetricFormulaEvaluator.evaluate(metric.getFormulaContent(), vars);
                        applyFormulaResult(evaluated, result);
                    } catch (RuntimeException exception) {
                        result.setResultStatus("FAILED");
                        // 汇总卡片只需给出可读的失败结论，详细公式、参数和对象缺失信息保留在对象级明细中。
                        result.setErrorMessage("统计运算失败，汇总所需数据不足");
                    }
                    results.add(result);
                }
            }
        }
    }

    /** 组装公式失败诊断，保留公式、参数值/状态和对象级缺失信息供页面定位。 */
    private String formatFormulaFailure(TechRiskModelMetric metric, List<String> refs,
        List<TechRiskRunStatResult> scoped, List<DetailContext> contexts, RuntimeException exception) {
        StringBuilder message = new StringBuilder("统计运算失败：公式=")
            .append(metric.getFormulaContent()).append("；参数[");
        for (int index = 0; index < refs.size(); index++) {
            if (index > 0) { message.append("，"); }
            String reference = refs.get(index);
            TechRiskRunStatResult dependency = scoped.stream()
                .filter(item -> reference.equalsIgnoreCase(item.getMetricCode())).findFirst().orElse(null);
            message.append(reference).append("=")
                .append(dependency == null || dependency.getResultValue() == null
                    ? "null" : dependency.getResultValue())
                .append("{状态=")
                .append(dependency == null ? "MISSING" : dependency.getResultStatus()).append("}");
        }
        message.append("]");
        if (!contexts.isEmpty()) {
            message.append("；对象参数[");
            boolean firstObject = true;
            for (DetailContext context : contexts) {
                List<String> missing = refs.stream().map(reference -> {
                    TechRiskRunStat detail = contexts.stream()
                        .filter(item -> item.object.getId().equals(context.object.getId()))
                        .filter(item -> reference.equalsIgnoreCase(item.detail.getMetricCode()))
                        .map(item -> item.detail).findFirst().orElse(null);
                    if (detail == null || detail.getNumericValue() == null) {
                        return reference + "=null";
                    }
                    return null;
                }).filter(java.util.Objects::nonNull).collect(Collectors.toList());
                if (!missing.isEmpty()) {
                    if (!firstObject) { message.append("；"); }
                    message.append(context.object.getObjectCode()).append(":").append(String.join("，", missing));
                    firstObject = false;
                }
            }
            message.append("]");
        }
        return message.append("；原因=").append(exception.getMessage()).toString();
    }

    /** 将单条结果错误限制在数据库字段长度以内，避免一条诊断失败回滚整批统计。 */
    private String limitErrorMessage(String message) {
        return message == null || message.length() <= ERROR_MESSAGE_LIMIT
            ? message : message.substring(0, ERROR_MESSAGE_LIMIT);
    }

    private void calculateFormulaResults(List<TechRiskModelMetric> formulas,
        List<TechRiskRunStatResult> results) {
        for (TechRiskModelMetric metric : formulas) {
            List<String> refs = TechRiskMetricFormulaRules.extractReferences(metric.getFormulaContent(),
                results.stream().map(TechRiskRunStatResult::getMetricCode).collect(Collectors.toSet()));
            Map<String, List<TechRiskRunStatResult>> byScope = results.stream()
                .collect(Collectors.groupingBy(r -> r.getScopeType() + "\u0000" + r.getScopeCode(), LinkedHashMap::new, Collectors.toList()));
            for (List<TechRiskRunStatResult> scopeResults : byScope.values()) {
                TechRiskRunStatResult sample = scopeResults.get(0);
                List<TechRiskMetricFormulaEvaluator.VariableValue> vars = new ArrayList<>();
                for (String ref : refs) {
                    TechRiskRunStatResult dependency = scopeResults.stream()
                        .filter(r -> ref.equalsIgnoreCase(r.getMetricCode())).findFirst().orElse(null);
                    if (dependency == null || dependency.getResultValue() == null) { vars.add(TechRiskMetricFormulaEvaluator.VariableValue.number(ref, null)); }
                    else { vars.add(TechRiskMetricFormulaEvaluator.VariableValue.number(ref, dependency.getResultValue())); }
                }
                TechRiskRunStatResult result = baseResult(metric, sample.getScopeType(), sample.getScopeCode(), sample.getScopeName());
                try {
                    TechRiskMetricFormulaEvaluator.EvaluationResult evaluated = TechRiskMetricFormulaEvaluator.evaluate(metric.getFormulaContent(), vars);
                    applyFormulaResult(evaluated, result);
                } catch (RuntimeException ex) {
                    result.setResultStatus("FAILED");
                    result.setErrorMessage(formatFormulaFailure(metric, refs, scopeResults,
                        List.of(), ex));
                }
                results.add(result);
            }
        }
    }

    /**
     * 对任意一组机构的落库明细重算统计结果（整体风险情况改造决策 B1）。
     *
     * <p>非公式指标复用跑批时完全相同的聚合算法；公式指标在范围内依赖结果上求值，依赖必须是模型里的指标。
     * 去重类聚合需要调用方先用 {@link TechRiskRunStat#restoreDistinctValues()} 还原内容集合。</p>
     */
    @Override
    public List<TechRiskRunStatResult> calculateScope(List<TechRiskModelMetric> metrics,
        List<TechRiskRunStat> details, String scopeType, String scopeCode, String scopeName) {
        List<TechRiskModelMetric> effectiveMetrics = metrics == null ? List.of() : metrics;
        Map<String, List<TechRiskRunStat>> byMetric = (details == null ? List.<TechRiskRunStat>of() : details)
            .stream().filter(Objects::nonNull).filter(item -> item.getModelMetricId() != null)
            .collect(Collectors.groupingBy(TechRiskRunStat::getModelMetricId, LinkedHashMap::new,
                Collectors.toList()));
        List<TechRiskRunStatResult> results = new ArrayList<>();
        List<TechRiskModelMetric> formulas = new ArrayList<>();
        for (TechRiskModelMetric metric : effectiveMetrics) {
            if (metric.getFormulaContent() != null && !metric.getFormulaContent().trim().isEmpty()) {
                formulas.add(metric);
                continue;
            }
            results.add(aggregate(metric, scopeType, scopeCode, scopeName,
                byMetric.getOrDefault(metric.getId(), List.of())));
        }
        for (TechRiskModelMetric metric : orderFormulaMetrics(formulas, effectiveMetrics)) {
            Set<String> available = results.stream().map(TechRiskRunStatResult::getMetricCode)
                .filter(Objects::nonNull).collect(Collectors.toSet());
            List<String> refs = TechRiskMetricFormulaRules.extractReferences(metric.getFormulaContent(), available);
            TechRiskRunStatResult result = baseResult(metric, scopeType, scopeCode, scopeName);
            try {
                List<TechRiskMetricFormulaEvaluator.VariableValue> vars = new ArrayList<>();
                for (String ref : refs) {
                    TechRiskRunStatResult dependency = results.stream()
                        .filter(item -> ref.equalsIgnoreCase(item.getMetricCode())).findFirst().orElse(null);
                    vars.add(TechRiskMetricFormulaEvaluator.VariableValue.number(ref,
                        dependency == null ? null : dependency.getResultValue()));
                }
                applyFormulaResult(TechRiskMetricFormulaEvaluator.evaluate(metric.getFormulaContent(), vars),
                    result);
            } catch (RuntimeException exception) {
                result.setResultStatus("FAILED");
                result.setErrorMessage(limitErrorMessage("统计运算失败：" + exception.getMessage()));
            }
            results.add(result);
        }
        return results;
    }

    /** 公式结果：数值为成功，NULL 为空值（例如 IF 判断分母为 0 返回 NULL），其余类型报错。 */
    private void applyFormulaResult(TechRiskMetricFormulaEvaluator.EvaluationResult evaluated,
        TechRiskRunStatResult result) {
        if ("NULL".equals(evaluated.getResultType())) {
            result.setResultStatus(STATUS_EMPTY);
            result.setErrorMessage("公式结果为空值");
            return;
        }
        Assert.isTrue("NUMBER".equals(evaluated.getResultType()), "统计运算指标结果必须为数值");
        result.setResultValue(evaluated.getNumberValue());
        result.setResultStatus("SUCCESS");
    }

    private static String trimToEmpty(String value) {
        return value == null ? "" : value.trim();
    }

    /** 按公式依赖拓扑排序，确保隐藏运算依赖先于展示指标计算。 */
    private List<TechRiskModelMetric> orderFormulaMetrics(List<TechRiskModelMetric> formulas,
        List<TechRiskModelMetric> allMetrics) {
        Map<String, TechRiskModelMetric> index = allMetrics.stream().filter(Objects::nonNull)
            .filter(metric -> metric.getMetricCode() != null)
            .collect(Collectors.toMap(metric -> normalizeMetricCode(metric.getMetricCode()),
                Function.identity(), (first, ignored) -> first, LinkedHashMap::new));
        List<TechRiskModelMetric> ordered = new ArrayList<>();
        Set<String> visiting = new java.util.HashSet<>();
        Set<String> visited = new java.util.HashSet<>();
        for (TechRiskModelMetric formula : formulas) {
            visitFormulaMetric(formula, index, visiting, visited, ordered);
        }
        return ordered;
    }

    private void visitFormulaMetric(TechRiskModelMetric metric,
        Map<String, TechRiskModelMetric> index, Set<String> visiting, Set<String> visited,
        List<TechRiskModelMetric> ordered) {
        String code = normalizeMetricCode(metric.getMetricCode());
        if (visiting.contains(code)) {
            throw new IllegalArgumentException("统计公式存在循环依赖：" + metric.getMetricCode());
        }
        if (visited.contains(code)) { return; }
        visiting.add(code);
        visited.add(code);
        Set<String> candidates = index.keySet();
        for (String reference : TechRiskMetricFormulaRules.extractReferences(
            metric.getFormulaContent(), candidates)) {
            TechRiskModelMetric dependency = index.get(normalizeMetricCode(reference));
            if (dependency != null && dependency.getFormulaContent() != null
                && !dependency.getFormulaContent().trim().isEmpty()) {
                visitFormulaMetric(dependency, index, visiting, visited, ordered);
            }
        }
        visiting.remove(code);
        ordered.add(metric);
    }

    /** 创建当前指标的全机构明细及范围上下文。 */
    private List<DetailContext> buildDetails(String batchId, String tenantId,
        TechRiskModelMetric metric, List<TechRiskRunObject> objects,
        Map<String, TechRiskStatMeasure> measureIndex, List<TechRiskRunStat> details) {
        // 第一步：确认只有统计快照进入统计引擎。
        Assert.isTrue(metric != null && metric.isStatMetric(), "统计引擎仅接受统计指标快照");
        List<DetailContext> contexts = new ArrayList<>();
        // 第二步：将每个机构的处理器输出转换为持久化明细。
        for (TechRiskRunObject object : objects) {
            TechRiskStatMeasure measure = measureIndex.get(key(object.getObjectId(), metric.getMetricCode()));
            if (measure == null) {
                measure = missingMeasure(object.getObjectId(), metric.getMetricCode());
            }
            TechRiskRunStat detail = TechRiskRunStat.from(tenantId, batchId, object.getId(), metric, measure);
            details.add(detail); contexts.add(new DetailContext(object, detail));
        }
        return contexts;
    }

    /** 为每家机构生成 ORG 层结果。 */
    private void appendOrganizationResults(TechRiskModelMetric metric, List<DetailContext> contexts,
        List<TechRiskRunStatResult> results) {
        // ORG 结果使用与上级汇总相同算法，匹配类自然形成1或0，比例类保留分子分母。
        for (DetailContext context : contexts) {
            results.add(aggregate(metric, "ORG", context.object.getObjectCode(),
                context.object.getObjectName(), List.of(context.detail)));
        }
    }

    /** 按对象分类和全部机构生成 CATEGORY、ALL 层结果。 */
    private void appendGroupedResults(TechRiskModelMetric metric, List<DetailContext> contexts,
        List<TechRiskRunStatResult> results) {
        // 第一步：仅对已固化分类编码的机构生成分类结果，缺失分类仍保留机构与全部汇总。
        Map<String, List<DetailContext>> categories = contexts.stream()
            .filter(item -> hasText(item.object.getCategoryCode()))
            .collect(Collectors.groupingBy(item -> item.object.getCategoryCode(), LinkedHashMap::new,
                Collectors.toList()));
        for (Map.Entry<String, List<DetailContext>> entry : categories.entrySet()) {
            List<TechRiskRunStat> categoryDetails = entry.getValue().stream().map(item -> item.detail)
                .collect(Collectors.toList());
            results.add(aggregate(metric, "CATEGORY", entry.getKey(),
                entry.getValue().get(0).object.getInstitutionTypeName(), categoryDetails));
        }
        // 第二步：全部结果始终覆盖本批次全部机构，包括分类编码缺失的机构。
        results.add(aggregate(metric, "ALL", "ALL", "全部机构",
            contexts.stream().map(item -> item.detail).collect(Collectors.toList())));
    }

    /** 按模型指标聚合方式计算一个范围结果。 */
    private TechRiskRunStatResult aggregate(TechRiskModelMetric metric, String scopeType,
        String scopeCode, String scopeName, List<TechRiskRunStat> details) {
        // 第一步：只聚合成功机构，同时根据成功和失败数量确定范围结果状态。
        List<TechRiskRunStat> successes = details.stream().filter(TechRiskRunStat::isSuccess)
            .collect(Collectors.toList());
        TechRiskRunStatResult result = baseResult(metric, scopeType, scopeCode, scopeName);
        result.setResultStatus(resolveStatus(details));
        if (successes.isEmpty()) {
            // 全部是空值 / 不适用 / 未报送时不是失败（决策 B5），结果为空值。
            boolean anyFailed = details.stream().anyMatch(TechRiskRunStat::isFailed);
            if (!details.isEmpty() && !anyFailed) {
                result.setResultStatus(STATUS_EMPTY);
                result.setErrorMessage("范围内没有有效数据（空值、不适用或未报送）");
            } else {
                result.setErrorMessage("范围内没有可汇总的成功机构度量");
            }
            return result;
        }
        // 第二步：数值、平均、匹配计数和比例分别使用数值、基数或分子分母聚合。
        switch (metric.getStatAggType()) {
            case "SUM" -> result.setResultValue(sumNumeric(successes));
            case "DISTINCT_COUNT" -> result.setResultValue(distinctContentCount(successes));
            case "UNION_DISTINCT" -> result.setResultValue(unionDistinctCount(successes));
            case "MAX" -> result.setResultValue(extremeNumeric(successes, true));
            case "MIN" -> result.setResultValue(extremeNumeric(successes, false));
            case "MEDIAN" -> result.setResultValue(medianNumeric(successes, result));
            case "AVERAGE" -> result.setResultValue(averageNumeric(successes, result));
            case "WEIGHTED_AVERAGE" -> aggregateWeightedAverage(successes, result);
            case "MATCH_COUNT" -> result.setResultValue(BigDecimal.valueOf(successes.stream()
                .filter(item -> "1".equals(item.getMatchedFlag())).count()));
            case "RATIO" -> aggregateRatio(metric, successes, result);
            default -> throw new IllegalArgumentException("不支持的统计聚合方式：" + metric.getStatAggType());
        }
        if (!"SUCCESS".equals(result.getResultStatus())) {
            result.setErrorMessage("部分机构统计失败，结果仅汇总成功机构");
        }
        return result;
    }

    /**
     * 按批次汇总策略及分组计算结果。
     *
     * <p>策略/分组快照是结果的稳定定位维度，同时保留范围字段用于旧版展示和兼容查询。
     * 聚合算法与旧版范围汇总完全一致，避免多策略执行改变指标聚合口径。</p>
     */
    private TechRiskRunStatResult aggregate(TechRiskModelMetric metric, String summaryStrategyId,
        String summaryGroupId, String groupType, String groupCode, String groupName,
        List<TechRiskRunStat> details) {
        TechRiskRunStatResult result = aggregate(metric, groupType, groupCode, groupName, details);
        result.setSummaryStrategyId(summaryStrategyId);
        result.setSummaryGroupId(summaryGroupId);
        return result;
    }

    /** 汇总比例分子分母并在分母为零时保留空结果。 */
    private void aggregateRatio(TechRiskModelMetric metric, List<TechRiskRunStat> details,
        TechRiskRunStatResult result) {
        // 第一步：比例必须先分别求和，禁止平均机构百分比。
        BigDecimal numerator = details.stream().map(TechRiskRunStat::getNumeratorValue)
            .filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal denominator = details.stream().map(TechRiskRunStat::getDenominatorValue)
            .filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
        result.setNumeratorValue(numerator); result.setDenominatorValue(denominator);
        // 第二步：分母零保留空值，非零时按模型展示精度四舍五入；展示单位为%时结果按百分数输出。
        if (denominator.compareTo(BigDecimal.ZERO) != 0) {
            int scale = metric.getDecimalScale() == null ? 4 : metric.getDecimalScale();
            BigDecimal scaledNumerator = PERCENT_UNIT.equals(trimToEmpty(metric.getDisplayUnit()))
                ? numerator.multiply(BigDecimal.valueOf(100)) : numerator;
            result.setResultValue(scaledNumerator.divide(denominator, scale, RoundingMode.HALF_UP));
        } else {
            result.setErrorMessage("分母为0，比例按空值处理");
        }
    }

    /** 累加成功机构的数值度量。 */
    private BigDecimal sumNumeric(List<TechRiskRunStat> details) {
        // 空数值不转换为零；当前范围至少有成功明细时，对有效数值求和。
        return details.stream().map(TechRiskRunStat::getNumericValue).filter(Objects::nonNull)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** 各机构先按内容去重计数，再累加机构结果；机构之间的相同内容不互相抵消。 */
    private BigDecimal distinctContentCount(List<TechRiskRunStat> details) {
        BigDecimal count = BigDecimal.ZERO;
        for (TechRiskRunStat detail : details) {
            if (hasContents(detail)) {
                long institutionCount = detail.getDistinctValues().stream()
                    .filter(this::hasText)
                    .map(String::trim)
                    .distinct()
                    .count();
                count = count.add(BigDecimal.valueOf(institutionCount));
            } else {
                BigDecimal aggregateValue = fallbackNumericValue(detail);
                if (aggregateValue != null) {
                    count = count.add(aggregateValue);
                }
            }
        }
        return count;
    }

    /**
     * 汇总范围内各机构的内容集合先合并、再去重计数；同一内容出现在多家机构只算一次。
     *
     * <p>与 DISTINCT_COUNT 不同，这里没有“缺内容时用机构数值兜底”的分支：
     * 数值无法参与跨机构去重，兜底会重复计数。没有内容的成功机构按 0 个内容处理。</p>
     */
    private BigDecimal unionDistinctCount(List<TechRiskRunStat> details) {
        long count = details.stream().filter(this::hasContents)
            .flatMap(detail -> detail.getDistinctValues().stream())
            .filter(this::hasText)
            .map(String::trim)
            .distinct()
            .count();
        return BigDecimal.valueOf(count);
    }

    /** 判断机构度量是否提供了可用于跨机构去重的原始内容。 */
    private boolean hasContents(TechRiskRunStat detail) {
        return detail.getDistinctValues() != null && !detail.getDistinctValues().isEmpty();
    }

    /** 明细缺失时直接使用机构已经计算出的聚合数量。 */
    private BigDecimal fallbackNumericValue(TechRiskRunStat detail) {
        if (detail.getNumericValue() != null) {
            return detail.getNumericValue();
        }
        if (!hasText(detail.getRawValue())) {
            return null;
        }
        try {
            return new BigDecimal(detail.getRawValue().trim());
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    /** 计算成功机构数值度量的最大值或最小值。 */
    private BigDecimal extremeNumeric(List<TechRiskRunStat> details, boolean maximum) {
        return details.stream().map(TechRiskRunStat::getNumericValue).filter(Objects::nonNull)
            .reduce((left, right) -> maximum ? left.max(right) : left.min(right)).orElse(null);
    }

    /** 计算成功机构数值度量的中位数。 */
    private BigDecimal medianNumeric(List<TechRiskRunStat> details, TechRiskRunStatResult result) {
        List<BigDecimal> values = details.stream().map(TechRiskRunStat::getNumericValue)
            .filter(Objects::nonNull).sorted().collect(Collectors.toList());
        if (values.isEmpty()) { return null; }
        int middle = values.size() / 2;
        if (values.size() % 2 == 1) { return values.get(middle); }
        return values.get(middle - 1).add(values.get(middle))
            .divide(BigDecimal.valueOf(2), scaleOf(result), RoundingMode.HALF_UP);
    }

    /** 按机构结果做算术平均。 */
    private BigDecimal averageNumeric(List<TechRiskRunStat> details, TechRiskRunStatResult result) {
        List<BigDecimal> values = details.stream().map(TechRiskRunStat::getNumericValue)
            .filter(Objects::nonNull).collect(Collectors.toList());
        if (values.isEmpty()) { return null; }
        BigDecimal total = values.stream().reduce(BigDecimal.ZERO, BigDecimal::add);
        result.setNumeratorValue(total);
        result.setDenominatorValue(BigDecimal.valueOf(values.size()));
        return total.divide(result.getDenominatorValue(), scaleOf(result), RoundingMode.HALF_UP);
    }

    /** 按机构提供的有效基数做加权平均，并保留总和与基数。 */
    private void aggregateWeightedAverage(List<TechRiskRunStat> details,
        TechRiskRunStatResult result) {
        BigDecimal weightedTotal = BigDecimal.ZERO;
        BigDecimal baseTotal = BigDecimal.ZERO;
        for (TechRiskRunStat detail : details) {
            Assert.notNull(detail.getNumeratorValue(), "大基数平均缺少机构底层总和");
            Assert.notNull(detail.getDenominatorValue(), "大基数平均缺少机构基数");
            weightedTotal = weightedTotal.add(detail.getNumeratorValue());
            baseTotal = baseTotal.add(detail.getDenominatorValue());
        }
        result.setNumeratorValue(weightedTotal);
        result.setDenominatorValue(baseTotal);
        if (baseTotal.compareTo(BigDecimal.ZERO) != 0) {
            result.setResultValue(weightedTotal.divide(baseTotal, scaleOf(result), RoundingMode.HALF_UP));
        }
    }

    private int scaleOf(TechRiskRunStatResult result) {
        return result.getDecimalScale() == null ? 4 : result.getDecimalScale();
    }

    /** 创建汇总结果公共快照字段。 */
    private TechRiskRunStatResult baseResult(TechRiskModelMetric metric, String scopeType,
        String scopeCode, String scopeName) {
        // 固化模型指标展示配置，历史结果不依赖后续模型变更。
        TechRiskRunStatResult result = new TechRiskRunStatResult();
        result.setModelMetricId(metric.getId()); result.setMetricCode(metric.getMetricCode());
        result.setMetricName(metric.getMetricName()); result.setAggregationType(metric.getStatAggType());
        result.setScopeType(scopeType); result.setScopeCode(scopeCode); result.setScopeName(scopeName);
        result.setDisplayUnit(metric.getDisplayUnit()); result.setDecimalScale(metric.getDecimalScale());
        result.setSortNo(metric.getStatSortNo());
        return result;
    }

    /** 创建带策略/分组快照维度的汇总结果公共字段。 */
    private TechRiskRunStatResult baseResult(TechRiskModelMetric metric, String summaryStrategyId,
        String summaryGroupId, String groupType, String groupCode, String groupName) {
        TechRiskRunStatResult result = baseResult(metric, groupType, groupCode, groupName);
        result.setSummaryStrategyId(summaryStrategyId);
        result.setSummaryGroupId(summaryGroupId);
        return result;
    }

    /** 根据明细成功比例计算 SUCCESS、PARTIAL_SUCCESS 或 FAILED。 */
    private String resolveStatus(List<TechRiskRunStat> details) {
        // 无明细为FAILED；空值/未报送不算失败（决策 B5）：没有失败为SUCCESS，全部失败为FAILED，其余PARTIAL_SUCCESS。
        if (details.isEmpty()) { return "FAILED"; }
        long failedCount = details.stream().filter(TechRiskRunStat::isFailed).count();
        if (failedCount == 0) { return "SUCCESS"; }
        long successCount = details.stream().filter(TechRiskRunStat::isSuccess).count();
        return successCount == 0 ? "FAILED" : "PARTIAL_SUCCESS";
    }

    /** 构造缺少处理器返回值的可隔离失败度量。 */
    private TechRiskStatMeasure missingMeasure(String objectId, String metricCode) {
        // 缺失结果不能按零处理，否则会掩盖处理器遗漏或数据异常。
        TechRiskStatMeasure measure = new TechRiskStatMeasure();
        measure.setObjectId(objectId); measure.setMetricCode(metricCode);
        measure.setResultStatus("FAILED");
        measure.setErrorMessage("统计处理器未返回机构度量：" + metricCode + "，机构：" + objectId);
        return measure;
    }

    /** 生成机构与指标的内存索引键。 */
    private String key(String objectId, String metricCode) {
        // 使用不可出现在业务编码中的分隔字符避免字符串拼接碰撞。
        return String.valueOf(objectId) + '\u0000' + normalizeMetricCode(metricCode);
    }

    /** 统一统计指标编码格式，避免处理器大小写或首尾空格造成度量无法匹配。 */
    private String normalizeMetricCode(String metricCode) {
        return metricCode == null ? "" : metricCode.trim().toUpperCase(java.util.Locale.ROOT);
    }

    /** 判断范围编码是否有效。 */
    private boolean hasText(String value) {
        // 统计分组不接受空白分类编码。
        return value != null && !value.trim().isEmpty();
    }

    /** 将运行对象范围信息与机构统计明细绑定。 */
    private static class DetailContext {
        private final TechRiskRunObject object;
        private final TechRiskRunStat detail;

        /** 创建范围汇总内部上下文。 */
        private DetailContext(TechRiskRunObject object, TechRiskRunStat detail) {
            // 内部值对象仅在一次计算中使用，不跨接口和持久化边界。
            this.object = object; this.detail = detail;
        }
    }
}
