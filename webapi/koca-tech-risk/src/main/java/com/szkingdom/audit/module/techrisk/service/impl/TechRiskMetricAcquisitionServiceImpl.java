package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.handler.metric.TechRiskMetricHandler;
import com.szkingdom.audit.module.techrisk.dao.TechRiskMetricDao;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatAggregationCompatibility;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasure;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMetricLoadContext;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetricAcquisition;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetricFormulaEvaluator;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetricFormulaRules;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetricRunError;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetricUsage;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModelMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModelVersionSnapshot;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunStat;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricLoadContext;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricValueVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskMetricAcquisitionService;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.Assert;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;
import jakarta.annotation.Resource;

/** 默认统一指标取值实现。 */
@Service("techRiskMetricAcquisitionService")
public class TechRiskMetricAcquisitionServiceImpl implements TechRiskMetricAcquisitionService {
    private final Map<String, TechRiskMetricHandler> handlers;
    @Autowired(required = false)
    private Map<String, TechRiskStatMetricHandler> statMetricHandlers = Collections.emptyMap();
    @Resource
    private TechRiskMetricDao metricDao;

    public TechRiskMetricAcquisitionServiceImpl(Map<String, TechRiskMetricHandler> handlers) {
        this.handlers = handlers == null ? Collections.emptyMap() : new HashMap<>(handlers);
    }

    @Override
    public TechRiskMetricAcquisition acquire(TechRiskModelVersionSnapshot snapshot,
        List<TechRiskObject> objects, TechRiskTimeRangeVo timeRange) {
        Assert.notNull(snapshot, "模型版本快照不能为空");
        List<TechRiskObject> targets = objects == null ? Collections.emptyList() : objects;
        TechRiskMetricAcquisition acquisition = new TechRiskMetricAcquisition();
        if (targets.isEmpty()) { return acquisition; }
        List<TechRiskModelMetric> scoreMetrics = snapshot.getMetrics() == null
            ? Collections.emptyList() : snapshot.getMetrics().stream()
                .filter(TechRiskModelMetric::isScoreMetric).collect(Collectors.toList());
        List<TechRiskModelMetric> statMetrics = snapshot.getMetrics() == null
            ? Collections.emptyList() : snapshot.getMetrics().stream()
                .filter(TechRiskModelMetric::isStatMetric).collect(Collectors.toList());
        Map<String, TechRiskMetric> sources = indexSources(snapshot.getMetricSources());
        List<TechRiskMetric> domainMetrics = loadFormulaCandidateMetrics(sources);
        sources = mergeSources(sources, domainMetrics);
        scoreMetrics = appendFormulaDependencies(scoreMetrics, domainMetrics, 1);
        statMetrics = appendFormulaDependencies(statMetrics, domainMetrics, 2);
        acquisition.setStatisticMetrics(statMetrics);
        Map<String, TechRiskModelMetric> metricIndex = indexMetrics(scoreMetrics);
        Map<TechRiskModelMetric, TechRiskMetric> referencedSources =
            resolveReferencedSources(statMetrics, targets, acquisition);
        loadFixedValues(targets, scoreMetrics, sources, referencedSources.values(), timeRange,
            acquisition);
        calculateFormulaValues(targets, topologicalFormulaMetrics(scoreMetrics, sources, metricIndex),
            metricIndex, acquisition);
        loadDirectStatisticMeasures(statMetrics, targets, timeRange, acquisition);
        mapReferencedStatisticMeasures(referencedSources, targets, acquisition);
        calculateStatisticFormulaMeasures(targets, statMetrics, sources, acquisition);
        return acquisition;
    }

    /** 机构级统计运算：使用同一机构已取得的统计度量计算公式。 */
    private void calculateStatisticFormulaMeasures(List<TechRiskObject> objects,
        List<TechRiskModelMetric> metrics, Map<String, TechRiskMetric> sources,
        TechRiskMetricAcquisition acquisition) {
        Map<String, TechRiskModelMetric> index = indexMetrics(metrics);
        List<TechRiskModelMetric> formulas = topologicalFormulaMetrics(metrics, sources, index);
        for (TechRiskObject object : objects) {
            Map<String, String> values = new HashMap<>();
            for (TechRiskModelMetric metric : metrics) {
                TechRiskStatMeasure measure = acquisition.getStatisticMeasure(object.getId(), metric.getMetricCode());
                values.put(normalize(metric.getMetricCode()), measure == null || measure.getNumericValue() == null
                    ? null : measure.getNumericValue().toPlainString());
            }
            for (TechRiskModelMetric metric : formulas) {
                try {
                    String value = evaluateFormula(metric, index, values);
                    TechRiskStatMeasure measure = new TechRiskStatMeasure();
                    measure.setObjectId(object.getId()); measure.setMetricCode(metric.getMetricCode());
                    if (value == null) {
                        // 公式明确返回 NULL（例如分母为 0 的空值保护）：机构层记空值，不算失败。
                        measure.setResultStatus(TechRiskRunStat.STATUS_EMPTY);
                        measure.setErrorMessage("公式结果为空值");
                    } else {
                        measure.setRawValue(value); measure.setNumericValue(new BigDecimal(value));
                        measure.setResultStatus("SUCCESS");
                    }
                    acquisition.addStatisticMeasures(List.of(measure));
                    values.put(normalize(metric.getMetricCode()), value);
                } catch (RuntimeException exception) {
                    // 依赖指标在本机构是空值（未报送、不适用）时，公式结果也是空值，不算失败（决策 B5）；
                    // 其余情况（汇总级公式引用仅在汇总阶段产生的指标等）留给统计引擎按范围计算。
                    List<String> emptyReferences = emptyStatisticReferences(object, metric, index, acquisition);
                    boolean zeroDivisor = rootMessage(exception).contains("除数不能为零");
                    if (!emptyReferences.isEmpty() || zeroDivisor) {
                        TechRiskStatMeasure measure = new TechRiskStatMeasure();
                        measure.setObjectId(object.getId()); measure.setMetricCode(metric.getMetricCode());
                        measure.setResultStatus(TechRiskRunStat.STATUS_EMPTY);
                        measure.setErrorMessage(emptyReferences.isEmpty() ? "分母为0，按空值处理"
                            : "依赖指标为空值：" + String.join("、", emptyReferences));
                        acquisition.addStatisticMeasures(List.of(measure));
                        values.put(normalize(metric.getMetricCode()), null);
                    }
                }
            }
        }
    }

    /** 公式引用的统计指标中，本机构为空值（EMPTY / NO_REPORT 或成功但无数值）的编码；存在失败依赖时返回空列表。 */
    private List<String> emptyStatisticReferences(TechRiskObject object, TechRiskModelMetric formula,
        Map<String, TechRiskModelMetric> index, TechRiskMetricAcquisition acquisition) {
        List<String> empty = new ArrayList<>();
        for (String reference : references(formula.getFormulaContent(), index.keySet())) {
            TechRiskStatMeasure dependency = acquisition.getStatisticMeasure(object.getId(),
                index.get(reference).getMetricCode());
            if (dependency == null || "FAILED".equals(dependency.getResultStatus())) {
                return Collections.emptyList();
            }
            String status = dependency.getResultStatus();
            if (TechRiskRunStat.STATUS_EMPTY.equals(status) || TechRiskRunStat.STATUS_NO_REPORT.equals(status)
                || dependency.getNumericValue() == null) {
                empty.add(index.get(reference).getMetricCode());
            }
        }
        return empty;
    }

    private void loadFixedValues(List<TechRiskObject> objects, List<TechRiskModelMetric> metrics,
        Map<String, TechRiskMetric> sources, Collection<TechRiskMetric> additionalSources,
        TechRiskTimeRangeVo timeRange,
        TechRiskMetricAcquisition acquisition) {
        Map<String, List<TechRiskMetric>> byHandler = new LinkedHashMap<>();
        Map<String, TechRiskModelMetric> modelMetrics = indexMetrics(metrics);
        for (TechRiskModelMetric metric : metrics) {
            TechRiskMetric source = sources.get(normalize(metric.getMetricCode()));
            if (source == null) {
                acquisition.addMetricError(TechRiskMetricRunError.of(metric, "模型指标缺少来源快照"));
                continue;
            }
            if (!"FIXED".equalsIgnoreCase(source.getSourceType())) { continue; }
            if (source.getHandlerCode() == null || !handlers.containsKey(source.getHandlerCode())) {
                acquisition.addMetricError(TechRiskMetricRunError.of(metric,
                    "未注册指标取数处理器：" + source.getHandlerCode()));
                continue;
            }
            byHandler.computeIfAbsent(source.getHandlerCode(), ignored -> new ArrayList<>()).add(source);
        }
        for (TechRiskMetric source : additionalSources) {
            if (source.getHandlerCode() != null && handlers.containsKey(source.getHandlerCode())) {
                byHandler.computeIfAbsent(source.getHandlerCode(), ignored -> new ArrayList<>()).add(source);
            }
        }
        for (Map.Entry<String, List<TechRiskMetric>> entry : byHandler.entrySet()) {
            List<TechRiskMetricValueVo> loaded;
            try {
                loaded = handlers.get(entry.getKey()).batchLoad(new TechRiskMetricLoadContext(
                    entry.getKey(), objects, distinctSources(entry.getValue()), timeRange));
            } catch (RuntimeException exception) {
                for (TechRiskMetric source : entry.getValue()) {
                    TechRiskModelMetric metric = modelMetrics.get(normalize(source.getMetricCode()));
                    if (metric != null) {
                        acquisition.addMetricError(TechRiskMetricRunError.of(metric,
                            "指标取数失败：" + rootMessage(exception)));
                    }
                }
                continue;
            }
            if (loaded == null) { continue; }
            for (TechRiskMetricValueVo value : loaded) {
                if (value != null && value.getObjectId() != null && value.getMetricCode() != null) {
                    acquisition.putValue(value.getObjectId(), value.getMetricCode(),
                        value.getRawValue(), value.getValueDescription(), value.getRawValues());
                    acquisition.putSingleValue(value.getObjectId(), value.getMetricCode(), value.getSingleValue());
                }
            }
        }
    }

    private Map<TechRiskModelMetric, TechRiskMetric> resolveReferencedSources(
        List<TechRiskModelMetric> statMetrics, List<TechRiskObject> objects,
        TechRiskMetricAcquisition acquisition) {
        // 第一步：引用主键去重后一次查询当前指标主档，避免模型指标数量放大数据库访问。
        List<TechRiskModelMetric> referenceMetrics = statMetrics.stream()
            .filter(metric -> "SCORING_METRIC_REFERENCE".equals(metric.getStatSourceType()))
            .collect(Collectors.toList());
        List<String> referencedIds = referenceMetrics.stream()
            .map(TechRiskModelMetric::getReferencedScoringMetricId)
            .filter(id -> id != null && !id.trim().isEmpty()).distinct()
            .collect(Collectors.toList());
        List<TechRiskMetric> loaded = referencedIds.isEmpty() ? Collections.emptyList()
            : metricDao.selectByIds(referencedIds);
        Map<String, TechRiskMetric> referencedIndex = loaded == null
            ? Collections.emptyMap() : loaded.stream().filter(Objects::nonNull)
                .collect(Collectors.toMap(TechRiskMetric::getId, Function.identity(),
                    (left, right) -> left));
        // 第二步：逐个统计指标校验最新引用配置，失败只写入该统计指标的机构度量。
        Map<TechRiskModelMetric, TechRiskMetric> result = new LinkedHashMap<>();
        for (TechRiskModelMetric metric : referenceMetrics) {
            try {
                Assert.hasText(metric.getReferencedScoringMetricId(), "引用评分指标不能为空");
                TechRiskMetric referenced = referencedIndex.get(metric.getReferencedScoringMetricId());
                Assert.notNull(referenced, "引用评分指标不存在");
                Assert.isTrue(referenced.isActive() && referenced.isVerified(),
                    "引用评分指标未启用或未验证");
                Assert.isTrue(referenced.getMetricUsage() != null
                        && TechRiskMetricUsage.supportsScore(referenced.getMetricUsage()),
                    "引用指标不支持评分取值");
                Assert.isTrue("FIXED".equals(referenced.getSourceType()),
                    "引用评分指标不是固定指标");
                Assert.hasText(referenced.getHandlerCode(), "引用评分指标未配置取值处理器");
                Assert.isTrue(handlers.containsKey(referenced.getHandlerCode()),
                    "引用评分指标取值处理器未注册");
                Assert.isTrue(metric.getDataType() != null
                        && metric.getDataType().equalsIgnoreCase(referenced.getDataType()),
                    "引用评分指标数据类型不一致");
                result.put(metric, referenced);
            } catch (RuntimeException exception) {
                appendFailedMeasures(objects, metric, rootMessage(exception), acquisition);
            }
        }
        return result;
    }

    private void loadDirectStatisticMeasures(List<TechRiskModelMetric> statMetrics,
        List<TechRiskObject> objects, TechRiskTimeRangeVo timeRange,
        TechRiskMetricAcquisition acquisition) {
        Map<String, List<TechRiskModelMetric>> byHandler = new LinkedHashMap<>();
        for (TechRiskModelMetric metric : statMetrics) {
            if ("SCORING_METRIC_REFERENCE".equals(metric.getStatSourceType())) { continue; }
            if (metric.getFormulaContent() != null && !metric.getFormulaContent().trim().isEmpty()) {
                continue;
            }
            if (metric.getStatHandlerCode() == null) {
                appendFailedMeasures(objects, metric, "统计指标未配置可用处理器", acquisition);
                continue;
            }
            byHandler.computeIfAbsent(metric.getStatHandlerCode(), ignored -> new ArrayList<>()).add(metric);
        }
        for (Map.Entry<String, List<TechRiskModelMetric>> entry : byHandler.entrySet()) {
            TechRiskStatMetricHandler handler = statMetricHandlers.get(entry.getKey());
            if (handler == null) {
                entry.getValue().forEach(metric -> appendFailedMeasures(objects, metric,
                    "统计处理器未注册：" + entry.getKey(), acquisition));
                continue;
            }
            try {
                for (TechRiskModelMetric metric : entry.getValue()) {
                    TechRiskStatAggregationCompatibility.validate(handler.getMeasureType(),
                        metric.getStatAggType(), metric.getMetricName());
                }
                List<TechRiskMetric> handlerMetrics = entry.getValue().stream()
                    .map(this::statMetricSourceSnapshot).collect(Collectors.toList());
                acquisition.addStatisticMeasures(handler.batchLoad(new TechRiskStatMetricLoadContext(
                    entry.getKey(), objects, handlerMetrics, timeRange)));
            } catch (RuntimeException exception) {
                entry.getValue().forEach(metric -> appendFailedMeasures(objects, metric,
                    rootMessage(exception), acquisition));
            }
        }
    }

    private void mapReferencedStatisticMeasures(Map<TechRiskModelMetric, TechRiskMetric> references,
        List<TechRiskObject> objects, TechRiskMetricAcquisition acquisition) {
        for (Map.Entry<TechRiskModelMetric, TechRiskMetric> entry : references.entrySet()) {
            for (TechRiskObject object : objects) {
                TechRiskStatMeasure measure = new TechRiskStatMeasure();
                measure.setObjectId(object.getId());
                measure.setMetricCode(entry.getKey().getMetricCode());
                String rawValue = acquisition.getValue(object.getId(), entry.getValue().getMetricCode());
                measure.setRawValue(rawValue);
                measure.setDistinctValues(acquisition.getRawValues(object.getId(),
                    entry.getValue().getMetricCode()));
                if ((rawValue == null || rawValue.trim().isEmpty())
                    && acquisition.getObjectMetricError(object.getId(), entry.getValue().getMetricCode()) == null
                    && acquisition.getMetricError(entry.getValue().getMetricCode()) == null) {
                    // 评分侧正常返回空值（例如分母为 0、非关基机构不适用）：统计侧按空值处理，不算失败（决策 B5）。
                    String description = acquisition.getDescription(object.getId(), entry.getValue().getMetricCode());
                    measure.setResultStatus(TechRiskRunStat.STATUS_EMPTY);
                    measure.setErrorMessage(description == null ? "引用评分指标为空值" : description);
                    acquisition.addStatisticMeasures(List.of(measure));
                    continue;
                }
                try {
                    Assert.hasText(rawValue, "引用评分指标未返回有效值");
                    measure.setNumericValue(new BigDecimal(rawValue.trim()));
                    measure.setResultStatus("SUCCESS");
                } catch (RuntimeException exception) {
                    measure.setResultStatus("FAILED"); measure.setErrorMessage(rootMessage(exception));
                }
                acquisition.addStatisticMeasures(List.of(measure));
            }
        }
    }

    private TechRiskMetric statMetricSourceSnapshot(TechRiskModelMetric metric) {
        TechRiskMetric source = new TechRiskMetric();
        source.setId(metric.getMetricId()); source.setMetricCode(metric.getMetricCode());
        source.setMetricName(metric.getMetricName()); source.setDataType(metric.getDataType());
        source.setStatHandlerCode(metric.getStatHandlerCode());
        return source;
    }

    /** 批量加载当前领域有效指标，为公式解析和隐式统计依赖提供候选集合。 */
    private List<TechRiskMetric> loadFormulaCandidateMetrics(Map<String, TechRiskMetric> sources) {
        String domainId = sources.values().stream().map(TechRiskMetric::getDomainId)
            .filter(Objects::nonNull).filter(value -> !value.trim().isEmpty()).findFirst().orElse(null);
        return domainId == null ? Collections.emptyList() : metricDao.selectActiveByDomain(domainId);
    }

    /** 合并模型快照来源和领域候选来源，模型快照优先保留其历史配置。 */
    private Map<String, TechRiskMetric> mergeSources(Map<String, TechRiskMetric> sources,
        List<TechRiskMetric> candidates) {
        Map<String, TechRiskMetric> merged = new LinkedHashMap<>();
        if (candidates != null) {
            candidates.stream().filter(Objects::nonNull).filter(item -> item.getMetricCode() != null)
                .forEach(item -> merged.put(normalize(item.getMetricCode()), item));
        }
        merged.putAll(sources);
        return merged;
    }

    /** 将公式命中的领域指标补入统计执行集合，并一次去重。 */
    private List<TechRiskModelMetric> appendFormulaDependencies(
        List<TechRiskModelMetric> metrics, List<TechRiskMetric> candidates, int metricUsage) {
        Map<String, TechRiskModelMetric> result = indexMetrics(metrics);
        List<TechRiskMetric> availableCandidates = candidates == null
            ? Collections.emptyList() : candidates;
        Set<String> candidateCodes = availableCandidates.stream()
            .filter(Objects::nonNull).map(TechRiskMetric::getMetricCode).filter(Objects::nonNull)
            .map(this::normalize).collect(Collectors.toSet());
        List<TechRiskModelMetric> formulas = new ArrayList<>(metrics);
        for (int index = 0; index < formulas.size(); index++) {
            TechRiskModelMetric formula = formulas.get(index);
            if (formula.getFormulaContent() == null || formula.getFormulaContent().trim().isEmpty()) {
                continue;
            }
            for (String code : references(formula.getFormulaContent(), candidateCodes)) {
                if (result.containsKey(code)) {
                    continue;
                }
                TechRiskMetric source = availableCandidates.stream().filter(Objects::nonNull)
                    .filter(item -> code.equals(normalize(item.getMetricCode()))).findFirst().orElse(null);
                if (source == null) {
                    continue;
                }
                TechRiskModelMetric dependency = new TechRiskModelMetric();
                dependency.setId("DEPENDENCY_" + (source.getId() == null
                    ? source.getMetricCode() : source.getId()));
                dependency.setMetricId(source.getId()); dependency.setMetricCode(source.getMetricCode());
                dependency.setMetricName(source.getMetricName()); dependency.setDataType(source.getDataType());
                dependency.setMetricUsage(metricUsage);
                if (metricUsage == 2) { dependency.setStatAggType("SUM"); }
                dependency.setStatHandlerCode(source.getStatHandlerCode());
                dependency.setStatSourceType(source.getStatSourceType());
                dependency.setReferencedScoringMetricId(source.getReferencedScoringMetricId());
                dependency.setFormulaContent(source.getFormulaContent());
                result.put(code, dependency);
                formulas.add(dependency);
            }
        }
        return new ArrayList<>(result.values());
    }

    private void appendFailedMeasures(List<TechRiskObject> objects, TechRiskModelMetric metric,
        String message, TechRiskMetricAcquisition acquisition) {
        List<TechRiskStatMeasure> measures = new ArrayList<>();
        for (TechRiskObject object : objects) {
            TechRiskStatMeasure measure = new TechRiskStatMeasure();
            measure.setObjectId(object.getId()); measure.setMetricCode(metric.getMetricCode());
            measure.setResultStatus("FAILED"); measure.setErrorMessage(message); measures.add(measure);
        }
        acquisition.addStatisticMeasures(measures);
    }

    private List<TechRiskMetric> distinctSources(List<TechRiskMetric> sources) {
        return new ArrayList<>(sources.stream().collect(Collectors.toMap(
            item -> normalize(item.getMetricCode()), Function.identity(), (left, right) -> left,
            LinkedHashMap::new)).values());
    }

    private void calculateFormulaValues(List<TechRiskObject> objects,
        List<TechRiskModelMetric> formulaMetrics, Map<String, TechRiskModelMetric> metricIndex,
        TechRiskMetricAcquisition acquisition) {
        for (TechRiskObject object : objects) {
            Map<String, String> values = new HashMap<>();
            for (TechRiskModelMetric metric : metricIndex.values()) {
                values.put(normalize(metric.getMetricCode()),
                    acquisition.getValue(object.getId(), metric.getMetricCode()));
            }
            for (TechRiskModelMetric metric : formulaMetrics) {
                String code = normalize(metric.getMetricCode());
                boolean dependencyFailed = references(metric.getFormulaContent(), metricIndex.keySet())
                    .stream().anyMatch(reference -> acquisition.getObjectMetricError(
                        object.getId(), reference) != null);
                if (dependencyFailed) {
                    acquisition.addObjectMetricError(object.getId(), code,
                        TechRiskMetricRunError.of(metric, "公式依赖指标计算失败"));
                    continue;
                }
                try {
                    String value = evaluateFormula(metric, metricIndex, values);
                    values.put(code, value);
                    List<String> descriptions = references(metric.getFormulaContent(), metricIndex.keySet())
                        .stream().map(reference -> acquisition.getDescription(object.getId(), reference))
                        .filter(description -> description != null && !description.trim().isEmpty())
                        .distinct().collect(Collectors.toList());
                    acquisition.putValue(object.getId(), metric.getMetricCode(), value,
                        descriptions.isEmpty() ? null : String.join("；", descriptions));
                } catch (RuntimeException exception) {
                    acquisition.addObjectMetricError(object.getId(), code,
                        TechRiskMetricRunError.of(metric, "指标计算失败：" + rootMessage(exception)));
                }
            }
        }
    }

    private List<TechRiskModelMetric> topologicalFormulaMetrics(List<TechRiskModelMetric> metrics,
        Map<String, TechRiskMetric> sources, Map<String, TechRiskModelMetric> index) {
        List<TechRiskModelMetric> ordered = new ArrayList<>();
        Set<String> visiting = new HashSet<>();
        Set<String> visited = new HashSet<>();
        for (TechRiskModelMetric metric : metrics) {
            if (isFormulaMetric(metric, sources)) {
                visitFormulaMetric(normalize(metric.getMetricCode()), index, sources, visiting,
                    visited, ordered);
            }
        }
        return ordered;
    }

    private void visitFormulaMetric(String code, Map<String, TechRiskModelMetric> index,
        Map<String, TechRiskMetric> sources, Set<String> visiting, Set<String> visited,
        List<TechRiskModelMetric> ordered) {
        if (visited.contains(code)) { return; }
        Assert.isTrue(visiting.add(code), "运算指标存在循环依赖：" + code);
        TechRiskModelMetric metric = index.get(code);
        Assert.notNull(metric, "运算公式引用了模型外指标：" + code);
        for (String dependency : references(metric.getFormulaContent(), index.keySet())) {
            Assert.isTrue(index.containsKey(dependency), "运算公式引用了模型外指标：" + dependency);
            if (isFormulaMetric(index.get(dependency), sources)) {
                visitFormulaMetric(dependency, index, sources, visiting, visited, ordered);
            }
        }
        visiting.remove(code); visited.add(code); ordered.add(metric);
    }

    private boolean isFormulaMetric(TechRiskModelMetric metric, Map<String, TechRiskMetric> sources) {
        TechRiskMetric source = sources.get(normalize(metric.getMetricCode()));
        return hasFormula(metric.getFormulaContent())
            || source != null && "FORMULA".equalsIgnoreCase(source.getSourceType());
    }

    private boolean hasFormula(String formulaContent) {
        return formulaContent != null && !formulaContent.trim().isEmpty();
    }

    private String evaluateFormula(TechRiskModelMetric metric,
        Map<String, TechRiskModelMetric> metricIndex, Map<String, String> values) {
        List<TechRiskMetricFormulaEvaluator.VariableValue> variables = new ArrayList<>();
        for (String reference : references(metric.getFormulaContent(), metricIndex.keySet())) {
            TechRiskModelMetric dependency = metricIndex.get(reference);
            Assert.notNull(dependency, "运算公式引用了模型外指标：" + reference);
            variables.add(toVariableValue(dependency, values.get(reference)));
        }
        return stringify(TechRiskMetricFormulaEvaluator.evaluate(metric.getFormulaContent(), variables));
    }

    private TechRiskMetricFormulaEvaluator.VariableValue toVariableValue(TechRiskModelMetric metric,
        String rawValue) {
        if (rawValue == null || rawValue.trim().isEmpty()) {
            if ("STRING".equalsIgnoreCase(metric.getDataType())) {
                return TechRiskMetricFormulaEvaluator.VariableValue.string(metric.getMetricCode(), null);
            }
            if ("BOOLEAN".equalsIgnoreCase(metric.getDataType())) {
                return TechRiskMetricFormulaEvaluator.VariableValue.bool(metric.getMetricCode(), null);
            }
            return TechRiskMetricFormulaEvaluator.VariableValue.number(metric.getMetricCode(), null);
        }
        if ("STRING".equalsIgnoreCase(metric.getDataType())) {
            return TechRiskMetricFormulaEvaluator.VariableValue.string(metric.getMetricCode(), rawValue);
        }
        if ("BOOLEAN".equalsIgnoreCase(metric.getDataType())) {
            return TechRiskMetricFormulaEvaluator.VariableValue.bool(metric.getMetricCode(),
                Boolean.valueOf(rawValue));
        }
        return TechRiskMetricFormulaEvaluator.VariableValue.number(metric.getMetricCode(),
            new BigDecimal(rawValue.trim()));
    }

    private String stringify(TechRiskMetricFormulaEvaluator.EvaluationResult result) {
        if ("NUMBER".equals(result.getResultType())) {
            return result.getNumberValue() == null ? null
                : result.getNumberValue().stripTrailingZeros().toPlainString();
        }
        if ("BOOLEAN".equals(result.getResultType())) {
            return result.getBooleanValue() == null ? null : String.valueOf(result.getBooleanValue());
        }
        return result.getStringValue();
    }

    private List<String> references(String formula, Collection<String> candidateCodes) {
        if (formula == null || formula.trim().isEmpty()) { return Collections.emptyList(); }
        return TechRiskMetricFormulaRules.extractReferences(formula, candidateCodes).stream()
            .map(this::normalize).collect(Collectors.toList());
    }

    private Map<String, TechRiskMetric> indexSources(List<TechRiskMetric> sources) {
        if (sources == null) { return Collections.emptyMap(); }
        return sources.stream().filter(Objects::nonNull).filter(item -> item.getMetricCode() != null)
            .collect(Collectors.toMap(item -> normalize(item.getMetricCode()), Function.identity(),
                (left, right) -> left));
    }

    private Map<String, TechRiskModelMetric> indexMetrics(List<TechRiskModelMetric> metrics) {
        return metrics.stream().collect(Collectors.toMap(item -> normalize(item.getMetricCode()),
            Function.identity(), (left, right) -> left, LinkedHashMap::new));
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
    }

    private String rootMessage(RuntimeException exception) {
        return exception.getMessage() == null || exception.getMessage().trim().isEmpty()
            ? exception.getClass().getSimpleName() : exception.getMessage();
    }
}
