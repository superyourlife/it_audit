/*
 * <p>文件名称: TechRiskScoringEngineImpl.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.handler.metric.TechRiskMetricHandler;
import com.szkingdom.audit.module.techrisk.pojo.*;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricLoadContext;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricValueVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskScoringEngine;
import com.szkingdom.audit.module.techrisk.service.TechRiskMetricAcquisitionService;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 科技风险批量评分引擎默认实现。 */
@Service("techRiskScoringEngine")
public class TechRiskScoringEngineImpl implements TechRiskScoringEngine {
    private static final int SCORE_SCALE = 8;
    private final Map<String, TechRiskMetricHandler> handlers;
    private final TechRiskMetricAcquisitionService acquisitionService;

    /** 使用Spring Bean编码索引初始化取数扩展点。 */
    public TechRiskScoringEngineImpl(Map<String, TechRiskMetricHandler> handlers) {
        // 防御性复制处理器索引，避免运行期间外部修改注册关系。
        this.handlers = handlers == null ? Collections.emptyMap() : new HashMap<>(handlers);
        this.acquisitionService = new TechRiskMetricAcquisitionServiceImpl(this.handlers);
    }

    /** 批量取数后按公式依赖顺序完成评分。 */
    @Override
    public TechRiskScoringResult score(TechRiskModelVersionSnapshot snapshot,
        List<TechRiskObject> objects, TechRiskTimeRangeVo timeRange) {
        return score(snapshot, objects, acquisitionService.acquire(snapshot, objects, timeRange));
    }

    /** {@inheritDoc} */
    @Override
    public TechRiskScoringResult score(TechRiskModelVersionSnapshot snapshot,
        List<TechRiskObject> objects, TechRiskMetricAcquisition acquisition) {
        // 第一步：校验快照并读取统一取值结果，不再访问指标处理器。
        Assert.notNull(snapshot, "模型版本快照不能为空");
        Assert.notEmpty(snapshot.getMetrics(), "模型版本没有可执行指标");
        Assert.notNull(acquisition, "统一指标取值结果不能为空");
        List<TechRiskObject> targetObjects = objects == null ? Collections.emptyList() : objects;
        if (targetObjects.isEmpty()) {
            return TechRiskScoringResult.of(Collections.emptyList(), Collections.emptyList());
        }
        LinkedHashMap<String, TechRiskMetricRunError> metricErrors = new LinkedHashMap<>();
        Map<ValueKey, TechRiskMetricRunError> objectMetricErrors = new HashMap<>();
        acquisition.getMetricErrors().forEach(error ->
            metricErrors.putIfAbsent(normalize(error.getMetricCode()), error));
        Map<ValueKey, String> values = new HashMap<>();
        Map<ValueKey, String> valueDescriptions = new HashMap<>();
        for (TechRiskObject object : targetObjects) {
            for (TechRiskModelMetric metric : snapshot.getMetrics()) {
                ValueKey key = new ValueKey(object.getId(), metric.getMetricCode());
                values.put(key, acquisition.getValue(object.getId(), metric.getMetricCode()));
                String description = acquisition.getDescription(object.getId(), metric.getMetricCode());
                if (description != null) { valueDescriptions.put(key, description); }
                TechRiskMetricRunError error = acquisition.getObjectMetricError(
                    object.getId(), metric.getMetricCode());
                if (error != null) { objectMetricErrors.put(key, error); }
            }
        }
        // 第二步：全部对象取值完成后，按每个指标的整批样本一次性解析动态范围。
        Map<String, List<TechRiskResolvedScoreRule>> resolvedRules = resolveRangeRules(
                targetObjects, snapshot.getMetrics(), values, metricErrors);
        // 第三步：按模型原始指标顺序统一过规则、汇总分数、否决和评级。
        // 只取原始值的指标不进入权重分母；模型全部为只取值指标时不产生总分和评级。
        boolean scoringRequired = snapshot.getMetrics().stream().anyMatch(TechRiskModelMetric::isScoring);
        BigDecimal totalWeight = snapshot.getMetrics().stream().filter(TechRiskModelMetric::isScoring)
            .map(TechRiskModelMetric::getWeightValue)
            .filter(Objects::nonNull).filter(value -> value.signum() > 0)
            .reduce(BigDecimal.ZERO, BigDecimal::add);
        Assert.isTrue(!scoringRequired || totalWeight.signum() > 0, "模型指标正权重总和必须大于0");
        List<TechRiskRunObject> results = new ArrayList<>();
        for (TechRiskObject object : targetObjects) {
            TechRiskRunObject scored = scoreObject(object, snapshot.getMetrics(), values, resolvedRules,
                valueDescriptions, metricErrors, objectMetricErrors, totalWeight,
                snapshot.getTotalScore() == null ? new BigDecimal("100") : snapshot.getTotalScore(),
                snapshot.getRatingSegments());
            scored.getScores().forEach(score -> score.setSingleValue(
                acquisition.getSingleValue(object.getId(), score.getMetricCode())));
            results.add(scored);
        }
        return TechRiskScoringResult.of(results, new ArrayList<>(metricErrors.values()));
    }

    /** 将指标来源快照按编码建立大小写不敏感索引。 */
    private Map<String, TechRiskMetric> indexSources(List<TechRiskMetric> sourceList) {
        // 忽略空来源项，由后续缺失来源校验给出业务错误。
        if (sourceList == null) { return Collections.emptyMap(); }
        return sourceList.stream().filter(Objects::nonNull)
            .filter(item -> item.getMetricCode() != null)
            .collect(Collectors.toMap(item -> normalize(item.getMetricCode()), Function.identity(), (left, right) -> left));
    }

    /** 将模型指标快照按编码建立大小写不敏感索引。 */
    private Map<String, TechRiskModelMetric> indexMetrics(List<TechRiskModelMetric> metrics) {
        // 后续公式依赖、变量类型和输出顺序均以版本指标快照为准。
        return metrics.stream().collect(Collectors.toMap(item -> normalize(item.getMetricCode()),
            Function.identity(), (left, right) -> left, LinkedHashMap::new));
    }

    /** 按处理器分组执行固定指标批量取数并返回对象指标值池。 */
    private FixedValues batchLoadFixedValues(List<TechRiskObject> objects,
        List<TechRiskModelMetric> metrics, Map<String, TechRiskMetric> sources,
        TechRiskTimeRangeVo timeRange, Map<String, TechRiskMetricRunError> metricErrors) {
        // 第一步：收集固定指标并按handlerCode分组，公式指标不访问数据源。
        Map<String, List<TechRiskMetric>> metricsByHandler = new LinkedHashMap<>();
        for (TechRiskModelMetric metric : metrics) {
            TechRiskMetric source = sources.get(normalize(metric.getMetricCode()));
            if (source == null) {
                metricErrors.putIfAbsent(normalize(metric.getMetricCode()),
                    TechRiskMetricRunError.of(metric, "模型指标缺少来源快照"));
                continue;
            }
            if ("FIXED".equalsIgnoreCase(source.getSourceType())) {
                if (source.getHandlerCode() == null || source.getHandlerCode().trim().isEmpty()
                    || !handlers.containsKey(source.getHandlerCode())) {
                    metricErrors.putIfAbsent(normalize(metric.getMetricCode()),
                        TechRiskMetricRunError.of(metric, "未注册指标取数处理器：" + source.getHandlerCode()));
                    continue;
                }
                metricsByHandler.computeIfAbsent(source.getHandlerCode(), key -> new ArrayList<>())
                    .add(source);
            }
        }
        // 第二步：每个处理器一次接收完整对象和指标集合，返回值统一写入内存索引。
        Map<ValueKey, String> values = new HashMap<>();
        Map<ValueKey, String> descriptions = new HashMap<>();
        for (Map.Entry<String, List<TechRiskMetric>> entry : metricsByHandler.entrySet()) {
            TechRiskMetricHandler handler = handlers.get(entry.getKey());
            if (handler == null) {
                entry.getValue().forEach(metric -> metricErrors.putIfAbsent(normalize(metric.getMetricCode()),
                    TechRiskMetricRunError.of(metric, "未注册指标取数处理器：" + entry.getKey())));
                continue;
            }
            List<TechRiskMetricValueVo> loaded;
            try {
                loaded = handler.batchLoad(new TechRiskMetricLoadContext(
                    entry.getKey(), objects, entry.getValue(), timeRange));
            } catch (RuntimeException exception) {
                String message = "指标取数失败：" + rootMessage(exception);
                entry.getValue().forEach(metric -> metricErrors.putIfAbsent(normalize(metric.getMetricCode()),
                    TechRiskMetricRunError.of(metric, message)));
                continue;
            }
            if (loaded == null) { continue; }
            for (TechRiskMetricValueVo value : loaded) {
                if (value != null && value.getObjectId() != null && value.getMetricCode() != null) {
                    values.put(new ValueKey(value.getObjectId(), value.getMetricCode()), value.getRawValue());
                    if (value.getValueDescription() != null && !value.getValueDescription().trim().isEmpty()) {
                        descriptions.put(new ValueKey(value.getObjectId(), value.getMetricCode()),
                            value.getValueDescription());
                    }
                }
            }
        }
        return new FixedValues(values, descriptions);
    }

    /** 按拓扑顺序计算运算指标并补齐对象指标值池。 */
    private void calculateFormulaValues(List<TechRiskObject> objects,
        List<TechRiskModelMetric> formulaMetrics, Map<String, TechRiskModelMetric> metricIndex,
        Map<ValueKey, String> values, Map<ValueKey, String> valueDescriptions,
        Map<String, TechRiskMetricRunError> metricErrors,
        Map<ValueKey, TechRiskMetricRunError> objectMetricErrors) {
        // 第一步：逐个对象复用同一拓扑序，确保依赖指标先于当前运算指标进入值池。
        for (TechRiskObject object : objects) {
            Map<String, String> objectValues = collectObjectValues(object, values);
            for (TechRiskModelMetric metric : formulaMetrics) {
                String code = normalize(metric.getMetricCode());
                boolean dependencyFailed = references(metric.getFormulaContent(), metricIndex.keySet()).stream()
                    .map(this::normalize)
                    .anyMatch(dependency -> objectMetricErrors.containsKey(
                        new ValueKey(object.getId(), dependency)));
                if (dependencyFailed) {
                    TechRiskMetricRunError error = TechRiskMetricRunError.of(metric, "公式依赖指标计算失败");
                    objectMetricErrors.put(new ValueKey(object.getId(), code), error);
                    continue;
                }
                String formulaValue;
                try {
                    formulaValue = evaluateFormula(metric, metricIndex, objectValues);
                } catch (RuntimeException exception) {
                    TechRiskMetricRunError error = TechRiskMetricRunError.of(metric,
                        "指标计算失败：" + rootMessage(exception));
                    objectMetricErrors.put(new ValueKey(object.getId(), code), error);
                    continue;
                }
                // 写入的目的是，
                objectValues.put(normalize(metric.getMetricCode()), formulaValue);
                values.put(new ValueKey(object.getId(), metric.getMetricCode()), formulaValue);
                List<String> dependencyDescriptions = references(metric.getFormulaContent(), metricIndex.keySet())
                    .stream().map(reference -> valueDescriptions.get(new ValueKey(object.getId(), reference)))
                    .filter(description -> description != null && !description.trim().isEmpty())
                    .distinct().collect(Collectors.toList());
                if (!dependencyDescriptions.isEmpty()) {
                    valueDescriptions.put(new ValueKey(object.getId(), metric.getMetricCode()),
                        String.join("；", dependencyDescriptions));
                }
            }
        }
    }

    /** 汇总单个对象当前已经取得或计算出的指标值。 */
    private Map<String, String> collectObjectValues(TechRiskObject object, Map<ValueKey, String> values) {
        // 内存值池使用复合键存储，这里转换为公式执行器需要的单对象指标编码索引。
        Map<String, String> objectValues = new HashMap<>();
        for (Map.Entry<ValueKey, String> entry : values.entrySet()) {
            if (Objects.equals(object.getId(), entry.getKey().objectId)) {
                objectValues.put(entry.getKey().metricCode, entry.getValue());
            }
        }
        return objectValues;
    }

    /** 计算一个对象的全部指标并聚合最终结果。 */
    private TechRiskRunObject scoreObject(TechRiskObject object, List<TechRiskModelMetric> metrics,
        Map<ValueKey, String> loadedValues,
        Map<String, List<TechRiskResolvedScoreRule>> resolvedRules,
        Map<ValueKey, String> valueDescriptions,
        Map<String, TechRiskMetricRunError> metricErrors,
        Map<ValueKey, TechRiskMetricRunError> objectMetricErrors,
        BigDecimal totalWeight, BigDecimal totalScore,
        List<TechRiskRatingSegment> segments) {
        // 第一步：按模型指标顺序统一读取值池并执行评分规则。
        List<TechRiskRunScore> scores = new ArrayList<>();
        BigDecimal rawScore = BigDecimal.ZERO;
        boolean veto = false;
        for (TechRiskModelMetric metric : metrics) {
            String rawValue = loadedValues.get(new ValueKey(object.getId(), metric.getMetricCode()));
            String valueDescription = valueDescriptions.get(new ValueKey(object.getId(), metric.getMetricCode()));
            TechRiskMetricRunError objectMetricError = objectMetricErrors.get(
                new ValueKey(object.getId(), metric.getMetricCode()));
            if (objectMetricError != null) {
                scores.add(TechRiskRunScore.failed(metric, rawValue, objectMetricError.getMessage()));
                continue;
            }
            if (metricErrors.containsKey(normalize(metric.getMetricCode()))) {
                scores.add(TechRiskRunScore.failed(metric, rawValue));
                continue;
            }
            if (metric.isRawOnly()) {
                // 只取原始值：保留原始值和取值说明，不匹配规则、不计分、不参与否决。
                scores.add(TechRiskRunScore.rawOnly(metric, rawValue, valueDescription));
                continue;
            }
            RuleMatch match = match(metric, rawValue,
                    resolvedRules.getOrDefault(normalize(metric.getMetricCode()), Collections.emptyList()));
            BigDecimal weighted = match.score.multiply(metric.getWeightValue())
                .divide(totalWeight, SCORE_SCALE, RoundingMode.HALF_UP)
                .multiply(totalScore).divide(new BigDecimal("100"), SCORE_SCALE, RoundingMode.HALF_UP);
            rawScore = rawScore.add(weighted);
            veto = veto || match.veto;
            scores.add(TechRiskRunScore.scored(metric, rawValue, match.score, weighted,
                appendValueDescription(match.description, valueDescription), match.color, match.veto));
        }
        // 第二步：原始加权分固定八位，否决后的最终分用于评级映射。
        if (totalWeight.signum() == 0) {
            // 全部为只取值指标：不伪造0分和评级。
            return TechRiskRunObject.success(object, scores, null, false, null);
        }
        rawScore = rawScore.setScale(SCORE_SCALE, RoundingMode.HALF_UP);
        BigDecimal finalScore = veto ? BigDecimal.ZERO : rawScore;
        return TechRiskRunObject.success(object, scores, rawScore, veto,
            findGrade(finalScore, segments));
    }

    /** 在命中规则之后追加处理器提供的真实取值依据。 */
    private String appendValueDescription(String ruleDescription, String valueDescription) {
        if (valueDescription == null || valueDescription.trim().isEmpty()) {
            return ruleDescription;
        }
        if (ruleDescription == null || ruleDescription.trim().isEmpty()) {
            return "取值说明：" + valueDescription;
        }
        return ruleDescription + "；取值说明：" + valueDescription;
    }

    /** 固定指标批量取数值及其解释说明。 */
    private static final class FixedValues {
        private final Map<ValueKey, String> values;
        private final Map<ValueKey, String> descriptions;

        private FixedValues(Map<ValueKey, String> values, Map<ValueKey, String> descriptions) {
            this.values = values;
            this.descriptions = descriptions;
        }
    }

    /** 根据数据类型及规则类型匹配第一条有效规则。 */
    private RuleMatch match(TechRiskModelMetric metric, String rawValue,
            List<TechRiskResolvedScoreRule> resolvedRules) {
        // 第一步：空值优先应用指标级空值得分和否决规则。
        if ((rawValue == null || rawValue.trim().isEmpty())
            && "1".equals(metric.getEmptyEnabled())) {
            return new RuleMatch(metric.getEmptyScore(), "EMPTY", metric.getEmptyColorValue(),
                "1".equals(metric.getEmptyVeto()));
        }
        // 第二步：按配置顺序返回首个命中的范围、固定值、布尔或字符串规则。
        List<TechRiskScoreRule> rules = metric.getRules() == null
            ? Collections.emptyList() : new ArrayList<>(metric.getRules());
        rules.sort(Comparator.comparing(TechRiskScoreRule::getSortNo,
            Comparator.nullsLast(Integer::compareTo)));
        for (TechRiskScoreRule rule : rules) {
            if ("RANGE".equalsIgnoreCase(rule.getRuleType())) {
                if (rawValue == null || rawValue.trim().isEmpty()) continue;
                TechRiskResolvedScoreRule resolved = findResolved(resolvedRules, rule);
                if (resolved != null && resolved.matches(new BigDecimal(rawValue.trim()))) {
                    return new RuleMatch(rule.getScoreValue(), resolved.getDescription(),
                            rule.getColorValue(), "1".equals(rule.getVetoFlag()));
                }
                continue;
            }
            if (matchesRule(rule, rawValue, metric.getDataType())) {
                return new RuleMatch(rule.getScoreValue(), describe(rule), rule.getColorValue(),
                    "1".equals(rule.getVetoFlag()));
            }
        }
        return new RuleMatch(BigDecimal.ZERO, "NO_MATCH", null, false);
    }

    private TechRiskResolvedScoreRule findResolved(List<TechRiskResolvedScoreRule> rules,
            TechRiskScoreRule source) {
        for (TechRiskResolvedScoreRule resolved : rules) {
            if (resolved.getSource() == source || Objects.equals(resolved.getSource().getId(), source.getId())) {
                return resolved;
            }
        }
        return null;
    }

    /** 以当前运行全部所选对象为样本，按指标解析并校验实际评分区间。 */
    private Map<String, List<TechRiskResolvedScoreRule>> resolveRangeRules(
            List<TechRiskObject> objects, List<TechRiskModelMetric> metrics,
            Map<ValueKey, String> values,
            Map<String, TechRiskMetricRunError> metricErrors) {
        Map<String, List<TechRiskResolvedScoreRule>> result = new HashMap<>();
        for (TechRiskModelMetric metric : metrics) {
            List<TechRiskScoreRule> rangeRules = metric.getRules() == null
                    ? Collections.emptyList() : metric.getRules().stream()
                    .filter(rule -> "RANGE".equalsIgnoreCase(rule.getRuleType()))
                    .collect(Collectors.toList());
            if (rangeRules.isEmpty()) continue;
            try {
                List<String> samples = objects.stream()
                        .map(object -> values.get(new ValueKey(object.getId(), metric.getMetricCode())))
                        .collect(Collectors.toList());
                TechRiskMetricAggregateContext context = TechRiskMetricAggregateContext.from(samples);
                boolean dynamic = rangeRules.stream().anyMatch(this::hasDynamicBound);
                if (context.isEmpty() && dynamic) {
                    result.put(normalize(metric.getMetricCode()), Collections.emptyList());
                    continue;
                }
                List<TechRiskResolvedScoreRule> resolved = rangeRules.stream()
                        .map(rule -> TechRiskResolvedScoreRule.resolve(rule, context))
                        .sorted(this::compareResolvedLower)
                        .collect(Collectors.toList());
                validateResolvedRanges(metric, resolved);
                result.put(normalize(metric.getMetricCode()), resolved);
            } catch (RuntimeException exception) {
                metricErrors.putIfAbsent(normalize(metric.getMetricCode()),
                    TechRiskMetricRunError.of(metric, rootMessage(exception)));
            }
        }
        return result;
    }

    /** 提取指标错误最深层的安全业务描述。 */
    private String rootMessage(RuntimeException exception) {
        // 范围异常本身已经包含指标和解析上下文，优先保留最外层业务描述。
        String message = exception.getMessage();
        return message == null || message.trim().isEmpty()
            ? exception.getClass().getSimpleName() : message;
    }

    private boolean hasDynamicBound(TechRiskScoreRule rule) {
        return isDynamic(rule.getEffectiveLowerExpression()) || isDynamic(rule.getEffectiveUpperExpression());
    }

    private boolean isDynamic(String expression) {
        return expression != null && !expression.trim().isEmpty()
                && !TechRiskRangeBoundExpression.parse(expression).isConstant();
    }

    private int compareResolvedLower(TechRiskResolvedScoreRule left,
            TechRiskResolvedScoreRule right) {
        if (left.getLowerValue() == null) return right.getLowerValue() == null ? 0 : -1;
        return right.getLowerValue() == null ? 1 : left.getLowerValue().compareTo(right.getLowerValue());
    }

    private void validateResolvedRanges(TechRiskModelMetric metric,
            List<TechRiskResolvedScoreRule> rules) {
        for (TechRiskResolvedScoreRule rule : rules) {
            if (rule.getLowerValue() != null && rule.getUpperValue() != null
                    && rule.getLowerValue().compareTo(rule.getUpperValue()) >= 0) {
                throw invalidResolvedRange(metric, rule, "范围下限必须小于上限");
            }
        }
        for (int index = 1; index < rules.size(); index++) {
            TechRiskResolvedScoreRule previous = rules.get(index - 1);
            TechRiskResolvedScoreRule current = rules.get(index);
            if (previous.getUpperValue() == null || current.getLowerValue() == null) {
                throw invalidResolvedRange(metric, current, "评分区间存在重叠");
            }
            int comparison = previous.getUpperValue().compareTo(current.getLowerValue());
            boolean bothInclusive = "1".equals(previous.getSource().getUpperInclusive())
                    && "1".equals(current.getSource().getLowerInclusive());
            boolean bothExclusive = !"1".equals(previous.getSource().getUpperInclusive())
                    && !"1".equals(current.getSource().getLowerInclusive());
            if (comparison > 0 || comparison == 0 && bothInclusive) {
                throw invalidResolvedRange(metric, current, "评分区间存在重叠");
            }
            if (comparison < 0 || comparison == 0 && bothExclusive) {
                throw invalidResolvedRange(metric, current, "评分区间存在断档");
            }
        }
    }

    private IllegalArgumentException invalidResolvedRange(TechRiskModelMetric metric,
            TechRiskResolvedScoreRule rule, String reason) {
        return new IllegalArgumentException(metric.getMetricName() + "（" + metric.getMetricCode()
                + "）：" + rule.getDescription() + "，" + reason);
    }

    /**
     * 判断原始值是否命中单条强类型评分规则。
     *
     * @param rule 评分规则
     * @param rawValue 指标原始值
     * @param dataType 指标数据类型
     * @return true表示命中，false表示未命中
     */
    private boolean matchesRule(TechRiskScoreRule rule, String rawValue, String dataType) {
        // 范围规则使用BigDecimal比较并尊重上下界包含设置。
        if ("RANGE".equalsIgnoreCase(rule.getRuleType())) {
            BigDecimal value = new BigDecimal(rawValue.trim());
            boolean lowerMatched = rule.getLowerValue() == null
                || value.compareTo(rule.getLowerValue()) > 0
                || value.compareTo(rule.getLowerValue()) == 0 && "1".equals(rule.getLowerInclusive());
            boolean upperMatched = rule.getUpperValue() == null
                || value.compareTo(rule.getUpperValue()) < 0
                || value.compareTo(rule.getUpperValue()) == 0 && "1".equals(rule.getUpperInclusive());
            return lowerMatched && upperMatched;
        }
        String operator = normalize(rule.getOperatorCode());
        String expected = rule.getMatchValue();
        boolean empty = rawValue == null || rawValue.trim().isEmpty();
        if ("IS_NULL".equals(operator)) { return empty; }
        if ("NOT_NULL".equals(operator)) { return !empty; }
        if (empty) { return false; }
        if ("NUMBER".equalsIgnoreCase(dataType)
            && ("FIXED".equalsIgnoreCase(rule.getRuleType())
            || "DISCRETE".equalsIgnoreCase(rule.getRuleType()))
            && ("EQ".equals(operator) || "EQUALS".equals(operator))
            && isDecimal(rawValue) && isDecimal(expected)) {
            return new BigDecimal(rawValue.trim()).compareTo(new BigDecimal(expected.trim())) == 0;
        }
        if ("EQ".equals(operator) || "EQUALS".equals(operator)) { return rawValue.equalsIgnoreCase(expected); }
        if ("NE".equals(operator) || "NOT_EQUALS".equals(operator)) { return !rawValue.equalsIgnoreCase(expected); }
        if ("CONTAINS".equals(operator)) { return rawValue.contains(expected); }
        if ("NOT_CONTAINS".equals(operator)) { return !rawValue.contains(expected); }
        if ("STARTS_WITH".equals(operator)) { return rawValue.startsWith(expected); }
        if ("ENDS_WITH".equals(operator)) { return rawValue.endsWith(expected); }
        throw new IllegalArgumentException("不支持的评分比较方式：" + rule.getOperatorCode());
    }

    /**
     * 判断文本能否作为BigDecimal进行精确数值比较。
     *
     * @param value 待判断文本
     * @return true表示合法十进制数，false表示非数值
     */
    private boolean isDecimal(String value) {
        // 空文本不是合法数值，其他文本交由BigDecimal进行严格解析。
        if (value == null || value.trim().isEmpty()) {
            return false;
        }
        try {
            new BigDecimal(value.trim());
            return true;
        } catch (NumberFormatException exception) {
            return false;
        }
    }

    /** 将规则转换为可持久化、可追溯的简洁命中说明。 */
    private String describe(TechRiskScoreRule rule) {
        // 范围和离散规则分别保留其核心匹配条件。
        if ("RANGE".equalsIgnoreCase(rule.getRuleType())) {
            String lower = rule.getLowerValue() == null ? "-∞" : rule.getLowerValue().toPlainString();
            String upper = rule.getUpperValue() == null ? "+∞" : rule.getUpperValue().toPlainString();
            return ("1".equals(rule.getLowerInclusive()) ? "[" : "(") + lower
                + "," + upper + ("1".equals(rule.getUpperInclusive()) ? "]" : ")");
        }
        return rule.getOperatorCode() + ":" + (rule.getMatchValue() == null ? "" : rule.getMatchValue());
    }

    /** 按最终分匹配评级分段，无评级标准或未命中时返回null。 */
    private TechRiskRatingSegment findGrade(BigDecimal score, List<TechRiskRatingSegment> segments) {
        // 按快照顺序应用分段边界规则。
        if (segments == null) { return null; }
        for (TechRiskRatingSegment segment : segments) {
            // 空下限表示 -∞、空上限表示 +∞；无穷端不参与 BigDecimal 比较。
            boolean aboveLower = segment.getLowerScore() == null
                || score.compareTo(segment.getLowerScore()) > 0
                || score.compareTo(segment.getLowerScore()) == 0 && segment.isLowerInclusive();
            boolean belowUpper = segment.getUpperScore() == null
                || score.compareTo(segment.getUpperScore()) < 0
                || score.compareTo(segment.getUpperScore()) == 0 && segment.isUpperInclusive();
            if (aboveLower && belowUpper) {
                return segment;
            }
        }
        return null;
    }

    /** 根据公式引用生成运算指标执行拓扑序并拒绝循环依赖。 */
    private List<TechRiskModelMetric> topologicalFormulaMetrics(List<TechRiskModelMetric> metrics,
        Map<String, TechRiskMetric> sources, Map<String, TechRiskModelMetric> index) {
        // 第一步：仅运算指标参与拓扑输出，固定指标已经在取数阶段进入值池。
        List<TechRiskModelMetric> ordered = new ArrayList<>();
        Set<String> visiting = new HashSet<>(); Set<String> visited = new HashSet<>();
        for (TechRiskModelMetric metric : metrics) {
            if (isFormulaMetric(metric, sources)) {
                visitFormulaMetric(normalize(metric.getMetricCode()), index, sources, visiting,
                    visited, ordered);
            }
        }
        return ordered;
    }

    /** 深度优先访问一个指标的全部公式依赖。 */
    private void visitFormulaMetric(String code, Map<String, TechRiskModelMetric> index,
        Map<String, TechRiskMetric> sources, Set<String> visiting, Set<String> visited,
        List<TechRiskModelMetric> ordered) {
        // 第一步：根据访问状态判定已完成或循环依赖。
        if (visited.contains(code)) { return; }
        Assert.isTrue(visiting.add(code), "运算指标存在循环依赖：" + code);
        TechRiskModelMetric metric = index.get(code);
        Assert.notNull(metric, "运算公式引用了模型外指标：" + code);
        TechRiskMetric source = sources.get(code);
        Assert.notNull(source, "模型指标缺少来源快照：" + code);
        // 第二步：公式指标先访问其运算依赖，再将当前指标加入执行序列。
        for (String dependency : references(source.getFormulaContent(), index.keySet())) {
            Assert.isTrue(index.containsKey(dependency), "运算公式引用了模型外指标：" + dependency);
            if (isFormulaMetric(index.get(dependency), sources)) {
                visitFormulaMetric(dependency, index, sources, visiting, visited, ordered);
            }
        }
        visiting.remove(code); visited.add(code); ordered.add(metric);
    }

    /** 判断模型指标是否为运算指标。 */
    private boolean isFormulaMetric(TechRiskModelMetric metric, Map<String, TechRiskMetric> sources) {
        // 指标类型完全信任来源快照的sourceType，空公式也仍按运算指标返回空值。
        TechRiskMetric source = sources.get(normalize(metric.getMetricCode()));
        Assert.notNull(source, "模型指标缺少来源快照：" + metric.getMetricCode());
        return "FORMULA".equalsIgnoreCase(source.getSourceType());
    }

    /** 提取公式中的指标编码引用。 */
    private List<String> references(String formula, Collection<String> candidateCodes) {
        // 空公式表示无依赖，具体取值在公式计算阶段按空值处理。
        if (formula == null || formula.trim().isEmpty()) {
            return Collections.emptyList();
        }
        // 复用指标编辑的公式规则，避免函数名或字符串字面量被误识别为指标依赖。
        return TechRiskMetricFormulaRules.extractReferences(formula, candidateCodes).stream()
            .map(this::normalize).collect(Collectors.toList());
    }

    /** 使用指标编辑同款受限公式执行器计算运算指标值。 */
    private String evaluateFormula(TechRiskModelMetric metric,
        Map<String, TechRiskModelMetric> metricIndex, Map<String, String> values) {
        // 第一步：按公式引用收集强类型变量，确保变量类型沿用版本指标快照。
        List<TechRiskMetricFormulaEvaluator.VariableValue> variables = new ArrayList<>();
        for (String reference : references(metric.getFormulaContent(), metricIndex.keySet())) {
            TechRiskModelMetric dependency = metricIndex.get(reference);
            Assert.notNull(dependency, "运算公式引用了模型外指标：" + reference);
            variables.add(toVariableValue(dependency, values.get(reference)));
        }
        // 第二步：执行公共公式引擎并转成统一原始值文本，供后续评分规则处理。
        return stringify(TechRiskMetricFormulaEvaluator.evaluate(metric.getFormulaContent(), variables));
    }

    /** 将指标值文本转换为公式执行器强类型变量。 */
    private TechRiskMetricFormulaEvaluator.VariableValue toVariableValue(TechRiskModelMetric metric,
        String rawValue) {
        // 空值保留为空变量，由公式中的空值函数或类型校验决定后续结果。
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

    /** 将公式执行结果转换为评分规则使用的原始值文本。 */
    private String stringify(TechRiskMetricFormulaEvaluator.EvaluationResult result) {
        // 与指标编辑试算结果类型保持一致，统一落为可持久化文本。
        if ("NUMBER".equals(result.getResultType())) {
            return result.getNumberValue() == null ? null
                : result.getNumberValue().stripTrailingZeros().toPlainString();
        }
        if ("BOOLEAN".equals(result.getResultType())) {
            return result.getBooleanValue() == null ? null : String.valueOf(result.getBooleanValue());
        }
        return result.getStringValue();
    }

    /** 将业务编码统一转换为大小写不敏感索引键。 */
    private String normalize(String value) {
        // 业务编码以ROOT区域大写，规避服务器区域差异。
        return value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
    }

    /** 对象与指标的内存复合索引键。 */
    private static final class ValueKey {
        private final String objectId; private final String metricCode;
        /** 创建大小写不敏感指标编码的复合键。 */
        private ValueKey(String objectId, String metricCode) { this.objectId = objectId; this.metricCode = metricCode == null ? "" : metricCode.toUpperCase(Locale.ROOT); }
        /** 比较对象主键及指标编码。 */
        @Override public boolean equals(Object other) { if (this == other) { return true; } if (!(other instanceof ValueKey)) { return false; } ValueKey key = (ValueKey) other; return Objects.equals(objectId, key.objectId) && Objects.equals(metricCode, key.metricCode); }
        /** 生成与相等规则一致的散列值。 */
        @Override public int hashCode() { return Objects.hash(objectId, metricCode); }
    }

    /** 内部规则匹配结果。 */
    private static final class RuleMatch {
        private final BigDecimal score; private final String description; private final String color;
        private final boolean veto;
        /** 固化规则得分、说明、展示颜色和否决状态。 */
        private RuleMatch(BigDecimal score, String description, String color, boolean veto) {
            this.score = score == null ? BigDecimal.ZERO : score;
            this.description = description; this.color = color; this.veto = veto;
        }
    }
}
