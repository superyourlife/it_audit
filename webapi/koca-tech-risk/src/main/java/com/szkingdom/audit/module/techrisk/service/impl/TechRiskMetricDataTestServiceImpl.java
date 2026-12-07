/*
 * <p>文件名称: TechRiskMetricDataTestServiceImpl.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskMetricDao;
import com.szkingdom.audit.module.techrisk.dao.TechRiskDomainDao;
import com.szkingdom.audit.module.techrisk.handler.metric.TechRiskMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasure;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasureType;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMetricLoadContext;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetricUsage;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetricFormulaEvaluator;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetricFormulaRules;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunStat;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricDataTestVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricBatchDataTestVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricDataTestItemVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.*;
import com.szkingdom.audit.module.techrisk.service.TechRiskMetricDataTestService;
import com.szkingdom.audit.module.techrisk.service.TechRiskObjectService;
import com.szkingdom.audit.module.techrisk.service.TechRiskTimeStrategyService;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import jakarta.annotation.Resource;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

/** 指标真实对象和时间策略数据测试服务实现。 */
@Service("techRiskMetricDataTestService")
public class TechRiskMetricDataTestServiceImpl implements TechRiskMetricDataTestService {

    @Resource
    private TechRiskMetricDao metricDao;

    @Resource
    private TechRiskDomainDao domainDao;

    @Resource
    private TechRiskObjectService objectService;

    @Resource
    private TechRiskTimeStrategyService timeStrategyService;

    @Autowired
    private Map<String, TechRiskMetricHandler> metricHandlers;

    @Autowired
    private Map<String, TechRiskStatMetricHandler> statMetricHandlers;

    /** {@inheritDoc} */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public TechRiskMetricDataTestResultVo testData(TechRiskMetricDataTestVo testVo) {
        // 第一步：权威加载指标、对象和时间策略，并校验三者启用且属于同一领域。
        TechRiskMetric target = metricDao.selectById(testVo.getMetricId());
        Assert.notNull(target, "指标不存在");
        lockDomain(target.getDomainId());
        target = metricDao.selectById(testVo.getMetricId());
        Assert.notNull(target, "指标不存在");
        Assert.isTrue(target.isActive(), "指标已停用，不能执行数据获取测试");
        validateSingleMetricUsage(target);
        TechRiskObjectVo object = objectService.queryById(testVo.getObjectId());
        Assert.notNull(object, "领域对象不存在");
        Assert.isTrue(object.isActive(), "领域对象已停用");
        TechRiskTimeStrategyVo strategy = timeStrategyService.queryById(
            testVo.getTimeStrategyId());
        Assert.notNull(strategy, "时间策略不存在");
        Assert.isTrue(strategy.isActive(), "时间策略已停用");
        Assert.isTrue(target.getDomainId().equals(object.getDomainId()),
            "领域对象必须属于指标所在领域");
        Assert.isTrue(target.getDomainId().equals(strategy.getDomainId()),
            "时间策略必须属于指标所在领域");

        // 第二步：按指标用途构建依赖拓扑，统计固定叶子由统计处理器取值。
        List<TechRiskMetric> domainMetrics = metricDao.selectActiveByDomain(target.getDomainId());
        Map<String, TechRiskMetric> metricIndex = indexMetrics(domainMetrics);
        Map<String, TechRiskMetric> metricIdIndex = indexMetricsById(domainMetrics);
        LinkedHashMap<String, TechRiskMetric> fixedMetrics = new LinkedHashMap<>();
        List<TechRiskMetric> formulaOrder = new ArrayList<>();
        LinkedHashMap<String, TechRiskMetric> statFixedMetrics = new LinkedHashMap<>();
        List<TechRiskMetric> statFormulaOrder = new ArrayList<>();
        if (supportsScore(target)) {
            collectExecutionGraph(target, target, metricIndex, fixedMetrics, formulaOrder,
                new HashSet<>(), new HashSet<>(), Set.of(normalize(target.getMetricCode())));
        }
        if (isStatMetric(target)) {
            collectStatExecutionGraph(target, metricIndex, statFixedMetrics, statFormulaOrder,
                new HashSet<>(), new HashSet<>(), Set.of(normalize(target.getMetricCode())));
        }
        TechRiskTimeRangeVo timeRange = resolveTimeRange(strategy);
        LoadedValues loadedValues = loadFixedValues(object,
            new ArrayList<>(fixedMetrics.values()), timeRange);
        Map<String, String> values = loadedValues.values;
        StatValues statValues = loadStatValuesForBatch(object,
            new ArrayList<>(statFixedMetrics.values()), metricIdIndex, timeRange);
        calculateStatFormulaValues(statFormulaOrder, metricIndex, statValues);

        // 第三步：按拓扑顺序重算公式，最终值非空且符合声明类型后才写入正常状态。
        for (TechRiskMetric formulaMetric : formulaOrder) {
            values.put(normalize(formulaMetric.getMetricCode()),
                evaluateFormula(formulaMetric, metricIndex, values));
        }
        String code = normalize(target.getMetricCode());
        List<TechRiskMetricDataTestPurposeResultVo> purposeResults = new ArrayList<>();
        if (supportsScore(target)) {
            String scoreValue = values.get(code);
            validateRawValue(target, scoreValue);
            purposeResults.add(scorePurposeResult(target, scoreValue,
                loadedValues.descriptions.get(code), null));
        }
        if (isStatMetric(target)) {
            String statError = statValues.errors.get(code);
            if (statError != null) {
                throw new IllegalArgumentException(statError);
            }
            purposeResults.add(statPurposeResult(target, statValues.measures.get(code),
                statValues.measureTypes.get(code), statValues.handlerCodes.get(code), null));
        }
        String rawValue = primaryRawValue(purposeResults);
        target.setRevision(testVo.getRevision());
        target.markNormal(currentUserNo());
        Assert.isTrue(metricDao.updateVerifyStatus(target) == 1,
            "指标已被其他用户修改，请刷新后重试");
        return result(target, rawValue, testVo.getRevision() + 1,
            loadedValues.descriptions.get(code), purposeResults);
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public TechRiskMetricBatchDataTestResultVo testDataBatch(
        TechRiskMetricBatchDataTestVo testVo) {
        // 第一步：批量权威加载客户所选指标，并校验选择、对象和策略边界。
        lockDomain(testVo.getDomainId());
        List<String> requestedIds = testVo.getMetrics().stream()
            .map(TechRiskMetricDataTestItemVo::getMetricId).collect(java.util.stream.Collectors.toList());
        Assert.isTrue(new LinkedHashSet<>(requestedIds).size() == requestedIds.size(),
            "测试指标不能重复选择");
        List<TechRiskMetric> loadedTargets = metricDao.selectByIds(requestedIds);
        Map<String, TechRiskMetric> targetById = loadedTargets == null
            ? Collections.emptyMap() : loadedTargets.stream().collect(java.util.stream.Collectors.toMap(
                TechRiskMetric::getId, java.util.function.Function.identity()));
        Assert.isTrue(targetById.size() == requestedIds.size(), "部分测试指标不存在");
        List<TechRiskMetric> targets = requestedIds.stream().map(targetById::get)
            .collect(java.util.stream.Collectors.toList());
        String domainId = testVo.getDomainId();
        Assert.isTrue(targets.stream().allMatch(TechRiskMetric::isActive),
            "已停用指标不能执行数据获取测试");
        targets.forEach(this::validateSingleMetricUsage);
        Assert.isTrue(targets.stream().allMatch(metric -> domainId.equals(metric.getDomainId())),
            "批量测试指标必须属于同一领域");
        TechRiskObjectVo object = objectService.queryById(testVo.getObjectId());
        TechRiskTimeStrategyVo strategy = timeStrategyService.queryById(testVo.getTimeStrategyId());
        Assert.notNull(object, "领域对象不存在");
        Assert.notNull(strategy, "时间策略不存在");
        Assert.isTrue(object.isActive(), "领域对象已停用");
        Assert.isTrue(strategy.isActive(), "时间策略已停用");
        Assert.isTrue(domainId.equals(object.getDomainId()), "领域对象必须属于指标所在领域");
        Assert.isTrue(domainId.equals(strategy.getDomainId()), "时间策略必须属于指标所在领域");

        // 第二步：合并评分和统计依赖图，并按各自处理器批量加载叶子值。
        List<TechRiskMetric> domainMetrics = metricDao.selectActiveByDomain(domainId);
        Map<String, TechRiskMetric> metricIndex = indexMetrics(domainMetrics);
        Map<String, TechRiskMetric> metricIdIndex = indexMetricsById(domainMetrics);
        Map<String, TechRiskMetricDataTestItemVo> requestById = testVo.getMetrics().stream()
            .collect(java.util.stream.Collectors.toMap(
                TechRiskMetricDataTestItemVo::getMetricId, java.util.function.Function.identity()));
        Set<String> conflictIds = targets.stream()
            .filter(metric -> !Objects.equals(metric.getRevision(),
                requestById.get(metric.getId()).getRevision()))
            .map(TechRiskMetric::getId).collect(java.util.stream.Collectors.toSet());
        Set<String> selectedCodes = targets.stream().filter(metric -> !conflictIds.contains(metric.getId()))
            .map(metric -> normalize(metric.getMetricCode()))
            .collect(java.util.stream.Collectors.toSet());
        LinkedHashMap<String, TechRiskMetric> fixedMetrics = new LinkedHashMap<>();
        List<TechRiskMetric> formulaOrder = new ArrayList<>();
        LinkedHashMap<String, TechRiskMetric> statFixedMetrics = new LinkedHashMap<>();
        List<TechRiskMetric> statFormulaOrder = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        Set<String> statVisited = new HashSet<>();
        Map<String, String> graphErrors = new HashMap<>();
        for (TechRiskMetric target : targets) {
            if (conflictIds.contains(target.getId())) {
                graphErrors.put(target.getId(), "指标已被其他用户修改，请刷新后重试");
                continue;
            }
            try {
                if (supportsScore(target)) {
                    collectExecutionGraph(target, target, metricIndex, fixedMetrics, formulaOrder,
                        new HashSet<>(), visited, selectedCodes);
                }
                if (isStatMetric(target)) {
                    collectStatExecutionGraph(target, metricIndex, statFixedMetrics,
                        statFormulaOrder, new HashSet<>(), statVisited, selectedCodes);
                }
            } catch (IllegalArgumentException exception) {
                graphErrors.put(target.getId(), exception.getMessage());
            }
        }
        TechRiskTimeRangeVo timeRange = resolveTimeRange(strategy);
        BatchValues batchValues = loadFixedValuesForBatch(object,
            new ArrayList<>(fixedMetrics.values()), timeRange);
        StatValues statValues = loadStatValuesForBatch(object,
            new ArrayList<>(statFixedMetrics.values()), metricIdIndex, timeRange);
        calculateStatFormulaValues(statFormulaOrder, metricIndex, statValues);
        Map<String, String> values = batchValues.values;
        Map<String, String> valueErrors = batchValues.errors;
        for (TechRiskMetric formulaMetric : formulaOrder) {
            try {
                values.put(normalize(formulaMetric.getMetricCode()),
                    evaluateFormula(formulaMetric, metricIndex, values));
            } catch (IllegalArgumentException exception) {
                valueErrors.put(normalize(formulaMetric.getMetricCode()), exception.getMessage());
            }
        }

        // 第三步：逐项形成可见结果，只批量持久化真正通过的指标。
        List<TechRiskMetricDataTestItemResultVo> results = new ArrayList<>();
        List<TechRiskMetric> succeeded = new ArrayList<>();
        String userNo = currentUserNo();
        for (int index = 0; index < targets.size(); index++) {
            TechRiskMetric target = targets.get(index);
            TechRiskMetricDataTestItemVo requestItem = testVo.getMetrics().get(index);
            String code = normalize(target.getMetricCode());
            List<TechRiskMetricDataTestPurposeResultVo> purposeResults = new ArrayList<>();
            String scoreError = graphErrors.get(target.getId());
            boolean revisionConflict = conflictIds.contains(target.getId());
            if (scoreError == null && supportsScore(target)) scoreError = valueErrors.get(code);
            if (scoreError == null && supportsScore(target)) {
                try {
                    validateRawValue(target, values.get(code));
                } catch (IllegalArgumentException exception) {
                    scoreError = exception.getMessage();
                }
            }
            if (supportsScore(target)) {
                purposeResults.add(scorePurposeResult(target, values.get(code),
                    batchValues.descriptions.get(code), scoreError));
            }
            String statError = statValues.errors.get(code);
            if (isStatMetric(target)) {
                purposeResults.add(statPurposeResult(target, statValues.measures.get(code),
                    statValues.measureTypes.get(code), statValues.handlerCodes.get(code), statError));
            }
            String error = combinePurposeErrors(purposeResults);
            if (revisionConflict) {
                results.add(batchConflictResult(target, graphErrors.get(target.getId())));
                continue;
            }
            target.setRevision(requestItem.getRevision());
            if (error == null) {
                target.markNormal(userNo);
                succeeded.add(target);
            }
            results.add(batchResult(target, primaryRawValue(purposeResults),
                requestItem.getRevision(), error, batchValues.descriptions.get(code), purposeResults));
        }
        if (!succeeded.isEmpty()) {
            Assert.isTrue(metricDao.markNormalBatch(succeeded) == succeeded.size(),
                "部分指标已被其他用户修改，请刷新后重试");
        }
        TechRiskMetricBatchDataTestResultVo batchResult = new TechRiskMetricBatchDataTestResultVo();
        batchResult.setResults(results);
        return batchResult;
    }

    /** 创建因乐观锁版本过期而未执行的数据测试展示行。 */
    private TechRiskMetricDataTestItemResultVo batchConflictResult(TechRiskMetric metric,
        String error) {
        TechRiskMetricDataTestItemResultVo item = new TechRiskMetricDataTestItemResultVo();
        item.setMetricId(metric.getId());
        item.setMetricCode(metric.getMetricCode());
        item.setMetricName(metric.getMetricName());
        item.setDataType(metric.getDataType());
        item.setSuccess(false);
        item.setErrorMessage(error);
        item.setVerifyStatus(metric.getVerifyStatus());
        item.setRevision(metric.getRevision());
        return item;
    }

    /** 递归构建真实固定叶子集合和公式拓扑顺序。 */
    private void collectExecutionGraph(TechRiskMetric metric, TechRiskMetric target,
        Map<String, TechRiskMetric> metricIndex,
        LinkedHashMap<String, TechRiskMetric> fixedMetrics,
        List<TechRiskMetric> formulaOrder, Set<String> visiting, Set<String> visited,
        Set<String> selectedCodes) {
        String code = normalize(metric.getMetricCode());
        Assert.isTrue(visiting.add(code), "运算指标存在循环依赖：" + code);
        if ("FIXED".equalsIgnoreCase(metric.getSourceType())) {
            fixedMetrics.putIfAbsent(code, metric);
        } else {
            Assert.isTrue("FORMULA".equalsIgnoreCase(metric.getSourceType()),
                "不支持的指标来源类型：" + metric.getSourceType());
            for (String reference : TechRiskMetricFormulaRules.extractReferences(
                metric.getFormulaContent(), metricIndex.keySet())) {
                TechRiskMetric dependency = metricIndex.get(normalize(reference));
                Assert.notNull(dependency, "运算指标引用了不可用指标：" + reference);
                Assert.isTrue(dependency.isActive(), "依赖指标已停用：" + reference);
                Assert.isTrue(supportsScore(dependency), "运算指标不能引用统计指标：" + reference);
                Assert.isTrue(dependency.isVerified() || selectedCodes.contains(normalize(reference)),
                    "依赖指标尚未通过真实数据验证：" + reference);
                if (!visited.contains(normalize(reference))) {
                    collectExecutionGraph(dependency, target, metricIndex, fixedMetrics,
                        formulaOrder, visiting, visited, selectedCodes);
                }
            }
            formulaOrder.add(metric);
        }
        visiting.remove(code);
        visited.add(code);
    }

    /** 递归构建统计固定叶子集合和统计公式拓扑顺序。 */
    private void collectStatExecutionGraph(TechRiskMetric metric,
        Map<String, TechRiskMetric> metricIndex,
        LinkedHashMap<String, TechRiskMetric> fixedMetrics,
        List<TechRiskMetric> formulaOrder, Set<String> visiting, Set<String> visited,
        Set<String> selectedCodes) {
        String code = normalize(metric.getMetricCode());
        if (visited.contains(code)) {
            return;
        }
        Assert.isTrue(visiting.add(code), "统计运算指标存在循环依赖：" + code);
        if ("FIXED".equalsIgnoreCase(metric.getSourceType())) {
            fixedMetrics.putIfAbsent(code, metric);
        } else {
            Assert.isTrue("FORMULA".equalsIgnoreCase(metric.getSourceType()),
                "不支持的统计指标来源类型：" + metric.getSourceType());
            for (String reference : TechRiskMetricFormulaRules.extractReferences(
                metric.getFormulaContent(), metricIndex.keySet())) {
                TechRiskMetric dependency = metricIndex.get(normalize(reference));
                Assert.notNull(dependency, "统计运算指标引用了不可用指标：" + reference);
                Assert.isTrue(dependency.isActive(), "统计运算指标依赖指标已停用：" + reference);
                Assert.isTrue(isStatMetric(dependency),
                    "统计运算指标不能引用非统计指标：" + reference);
                Assert.isTrue(dependency.isVerified() || selectedCodes.contains(normalize(reference)),
                    "依赖指标尚未通过真实数据验证：" + reference);
                collectStatExecutionGraph(dependency, metricIndex, fixedMetrics, formulaOrder,
                    visiting, visited, selectedCodes);
            }
            formulaOrder.add(metric);
        }
        visiting.remove(code);
        visited.add(code);
    }

    /** 批量加载固定指标，单项缺值或类型错误只影响依赖该值的目标。 */
    private BatchValues loadFixedValuesForBatch(TechRiskObjectVo object,
        List<TechRiskMetric> fixedMetrics, TechRiskTimeRangeVo timeRange) {
        Map<String, List<TechRiskMetric>> grouped = new LinkedHashMap<>();
        Map<String, String> errors = new HashMap<>();
        Map<String, String> descriptions = new HashMap<>();
        for (TechRiskMetric metric : fixedMetrics) {
            String code = normalize(metric.getMetricCode());
            if (metric.getHandlerCode() == null || !metricHandlers.containsKey(metric.getHandlerCode())) {
                errors.put(code, "未注册指标取数处理器：" + metric.getMetricCode());
            } else {
                grouped.computeIfAbsent(metric.getHandlerCode(), key -> new ArrayList<>()).add(metric);
            }
        }
        Map<String, String> values = new HashMap<>();
        for (Map.Entry<String, List<TechRiskMetric>> entry : grouped.entrySet()) {
            List<TechRiskMetricValueVo> loaded;
            try {
                loaded = metricHandlers.get(entry.getKey()).batchLoad(new TechRiskMetricLoadContext(
                    entry.getKey(), List.of(object), entry.getValue(), timeRange));
            } catch (RuntimeException exception) {
                entry.getValue().forEach(metric -> errors.put(normalize(metric.getMetricCode()),
                    "指标真实取数失败：" + metric.getMetricCode()));
                continue;
            }
            List<TechRiskMetricValueVo> safeValues = loaded == null ? Collections.emptyList() : loaded;
            for (TechRiskMetric metric : entry.getValue()) {
                String code = normalize(metric.getMetricCode());
                TechRiskMetricValueVo matched = safeValues.stream().filter(Objects::nonNull)
                    .filter(value -> object.getId().equals(value.getObjectId()))
                    .filter(value -> metric.getMetricCode().equalsIgnoreCase(value.getMetricCode()))
                    .findFirst().orElse(null);
                try {
                    Assert.notNull(matched, "未取得指标真实值：" + metric.getMetricCode());
                    // 已取得的原始值始终用于测试结果展示，类型校验只决定验证是否通过。
                    values.put(code, matched.getRawValue());
                    if (matched.getValueDescription() != null) {
                        descriptions.put(code, matched.getValueDescription());
                    }
                    if (matched.getDataType() != null && !matched.getDataType().trim().isEmpty()) {
                        Assert.isTrue(metric.getDataType().equalsIgnoreCase(matched.getDataType()),
                            "指标返回类型与定义不一致：" + metric.getMetricCode());
                    }
                    validateRawValue(metric, matched.getRawValue());
                } catch (IllegalArgumentException exception) {
                    errors.put(code, exception.getMessage());
                }
            }
        }
        return new BatchValues(values, errors, descriptions);
    }

    /** 按统计处理器批量读取并校验统计用途指标。 */
    private StatValues loadStatValuesForBatch(TechRiskObjectVo object,
        List<TechRiskMetric> metrics, Map<String, TechRiskMetric> metricIdIndex,
        TechRiskTimeRangeVo timeRange) {
        // 第一步：按处理器分组，并把配置错误记录到对应指标。
        Map<String, List<TechRiskMetric>> grouped = new LinkedHashMap<>();
        Map<TechRiskMetric, TechRiskMetric> references = new LinkedHashMap<>();
        Map<String, String> errors = new HashMap<>();
        Map<String, TechRiskStatMeasure> measures = new HashMap<>();
        Map<String, TechRiskStatMeasureType> measureTypes = new HashMap<>();
        Map<String, String> handlerCodes = new HashMap<>();
        for (TechRiskMetric metric : metrics) {
            String code = normalize(metric.getMetricCode());
            if ("SCORING_METRIC_REFERENCE".equals(metric.getStatSourceType())) {
                try {
                    TechRiskMetric referenced = metricIdIndex.get(metric.getReferencedScoringMetricId());
                    validateReferencedScoringMetric(metric, referenced);
                    references.put(metric, referenced);
                } catch (IllegalArgumentException exception) {
                    errors.put(code, exception.getMessage());
                }
                continue;
            }
            if (metric.getStatHandlerCode() == null
                || !statMetricHandlers.containsKey(metric.getStatHandlerCode())) {
                errors.put(code, "未注册统计指标取数处理器：" + metric.getMetricCode());
            } else {
                grouped.computeIfAbsent(metric.getStatHandlerCode(), key -> new ArrayList<>())
                    .add(metric);
            }
        }
        // 第二步：同一处理器批量取数，单个处理器异常只影响其负责的指标。
        for (Map.Entry<String, List<TechRiskMetric>> entry : grouped.entrySet()) {
            TechRiskStatMetricHandler statHandler = statMetricHandlers.get(entry.getKey());
            List<TechRiskStatMeasure> loaded;
            try {
                loaded = statHandler.batchLoad(
                    new TechRiskStatMetricLoadContext(entry.getKey(), List.of(object),
                        entry.getValue(), timeRange));
            } catch (RuntimeException exception) {
                entry.getValue().forEach(metric -> errors.put(normalize(metric.getMetricCode()),
                    "统计指标真实取数失败：" + metric.getMetricCode()));
                continue;
            }
            List<TechRiskStatMeasure> safeValues = loaded == null
                ? Collections.emptyList() : loaded;
            for (TechRiskMetric metric : entry.getValue()) {
                String code = normalize(metric.getMetricCode());
                TechRiskStatMeasure matched = safeValues.stream().filter(Objects::nonNull)
                    .filter(value -> object.getId().equals(value.getObjectId()))
                    .filter(value -> metric.getMetricCode().equalsIgnoreCase(value.getMetricCode()))
                    .findFirst().orElse(null);
                try {
                    Assert.notNull(matched, "未取得统计指标真实值：" + metric.getMetricCode());
                    measures.put(code, matched);
                    TechRiskStatMeasureType measureType = statHandler.getMeasureType();
                    measureTypes.put(code, measureType);
                    handlerCodes.put(code, entry.getKey());
                    validateStatMeasure(metric, matched, measureType);
                } catch (IllegalArgumentException exception) {
                    errors.put(code, exception.getMessage());
                }
            }
        }
        // 第三步：引用来源按评分指标最新处理器批量取值，再映射为统计指标编码。
        List<TechRiskMetric> referencedMetrics = new ArrayList<>(references.values().stream()
            .collect(java.util.stream.Collectors.toMap(
                metric -> normalize(metric.getMetricCode()),
                java.util.function.Function.identity(), (left, right) -> left,
                LinkedHashMap::new)).values());
        BatchValues referencedValues = loadFixedValuesForBatch(object, referencedMetrics, timeRange);
        for (Map.Entry<TechRiskMetric, TechRiskMetric> entry : references.entrySet()) {
            TechRiskMetric target = entry.getKey();
            TechRiskMetric referenced = entry.getValue();
            String targetCode = normalize(target.getMetricCode());
            String referencedCode = normalize(referenced.getMetricCode());
            String error = referencedValues.errors.get(referencedCode);
            if (error != null) {
                errors.put(targetCode, error);
                continue;
            }
            String rawValue = referencedValues.values.get(referencedCode);
            try {
                validateRawValue(target, rawValue);
                TechRiskStatMeasure measure = new TechRiskStatMeasure();
                measure.setObjectId(object.getId());
                measure.setMetricCode(target.getMetricCode());
                measure.setRawValue(rawValue);
                measure.setNumericValue(new BigDecimal(rawValue.trim()));
                measure.setResultStatus("SUCCESS");
                measures.put(targetCode, measure);
                measureTypes.put(targetCode, TechRiskStatMeasureType.NUMBER);
                handlerCodes.put(targetCode, referenced.getHandlerCode());
            } catch (IllegalArgumentException exception) {
                errors.put(targetCode, exception.getMessage());
            }
        }
        return new StatValues(measures, measureTypes, handlerCodes, errors);
    }

    /** 按统计公式拓扑顺序计算统计度量，并把失败隔离到当前公式指标。 */
    private void calculateStatFormulaValues(List<TechRiskMetric> formulaOrder,
        Map<String, TechRiskMetric> metricIndex, StatValues statValues) {
        Map<String, String> values = new HashMap<>();
        for (Map.Entry<String, TechRiskStatMeasure> entry : statValues.measures.entrySet()) {
            TechRiskStatMeasure measure = entry.getValue();
            if (measure != null && measure.getNumericValue() != null) {
                values.put(entry.getKey(), measure.getNumericValue().toPlainString());
            }
        }
        for (TechRiskMetric formulaMetric : formulaOrder) {
            String code = normalize(formulaMetric.getMetricCode());
            try {
                for (String reference : TechRiskMetricFormulaRules.extractReferences(
                    formulaMetric.getFormulaContent(), metricIndex.keySet())) {
                    Assert.isTrue(!statValues.errors.containsKey(normalize(reference)),
                        "统计公式依赖指标取值失败：" + reference);
                }
                String rawValue = evaluateFormula(formulaMetric, metricIndex, values);
                TechRiskStatMeasure measure = new TechRiskStatMeasure();
                measure.setObjectId(null);
                measure.setMetricCode(formulaMetric.getMetricCode());
                measure.setRawValue(rawValue);
                measure.setNumericValue(new BigDecimal(rawValue.trim()));
                measure.setResultStatus("SUCCESS");
                statValues.measures.put(code, measure);
                statValues.measureTypes.put(code, TechRiskStatMeasureType.NUMBER);
                statValues.handlerCodes.put(code, "FORMULA");
                values.put(code, rawValue);
            } catch (IllegalArgumentException exception) {
                statValues.errors.put(code, exception.getMessage());
            }
        }
    }

    /** 校验统计指标引用的评分指标仍满足当前最新取值约束。 */
    private void validateReferencedScoringMetric(TechRiskMetric target,
        TechRiskMetric referenced) {
        Assert.notNull(referenced, "引用的评分指标不存在：" + target.getMetricCode());
        Assert.isTrue(referenced.isActive(), "引用的评分指标已作废：" + target.getMetricCode());
        Assert.isTrue(referenced.isVerified(),
            "引用的评分指标未通过数据获取测试：" + target.getMetricCode());
        Assert.isTrue(Objects.equals(target.getDomainId(), referenced.getDomainId()),
            "引用的评分指标必须属于同一领域：" + target.getMetricCode());
        Assert.isTrue(referenced.getMetricUsage() != null
                && TechRiskMetricUsage.supportsScore(referenced.getMetricUsage()),
            "引用指标不支持评分取值：" + target.getMetricCode());
        Assert.isTrue("FIXED".equalsIgnoreCase(referenced.getSourceType()),
            "统计指标只能引用固定评分指标：" + target.getMetricCode());
        Assert.isTrue(target.getDataType() != null
                && target.getDataType().equalsIgnoreCase(referenced.getDataType()),
            "引用评分指标的数据类型不一致：" + target.getMetricCode());
    }

    /** 创建一个批量测试展示行。 */
    private TechRiskMetricDataTestItemResultVo batchResult(TechRiskMetric metric,
        String rawValue, int revision, String error, String description,
        List<TechRiskMetricDataTestPurposeResultVo> purposeResults) {
        TechRiskMetricDataTestItemResultVo item = new TechRiskMetricDataTestItemResultVo();
        item.setMetricId(metric.getId());
        item.setMetricCode(metric.getMetricCode());
        item.setMetricName(metric.getMetricName());
        item.setDataType(metric.getDataType());
        item.setRawValue(rawValue);
        item.setValueDescription(description);
        item.setSuccess(error == null);
        item.setErrorMessage(error);
        item.setVerifyStatus(error == null ? "NORMAL" : metric.getVerifyStatus());
        item.setRevision(error == null ? revision + 1 : revision);
        item.setPurposeResults(purposeResults);
        return item;
    }

    /** 批量取数过程中的有效值和逐项错误。 */
    private static final class BatchValues {
        private final Map<String, String> values;
        private final Map<String, String> errors;
        private final Map<String, String> descriptions;

        /** 保存批量取数中可继续计算的数据。 */
        private BatchValues(Map<String, String> values, Map<String, String> errors,
            Map<String, String> descriptions) {
            this.values = values;
            this.errors = errors;
            this.descriptions = descriptions;
        }
    }

    /** 批量统计取数中的强类型度量、类型和逐项错误。 */
    private static final class StatValues {
        private final Map<String, TechRiskStatMeasure> measures;
        private final Map<String, TechRiskStatMeasureType> measureTypes;
        private final Map<String, String> handlerCodes;
        private final Map<String, String> errors;

        /** 保存统计取数结果并保持错误与指标编码一一对应。 */
        private StatValues(Map<String, TechRiskStatMeasure> measures,
            Map<String, TechRiskStatMeasureType> measureTypes,
            Map<String, String> handlerCodes, Map<String, String> errors) {
            this.measures = measures;
            this.measureTypes = measureTypes;
            this.handlerCodes = handlerCodes;
            this.errors = errors;
        }
    }

    /** 按处理器分组加载固定指标，并只接受指定对象和指标的精确返回值。 */
    private LoadedValues loadFixedValues(TechRiskObjectVo object,
        List<TechRiskMetric> fixedMetrics, TechRiskTimeRangeVo timeRange) {
        Map<String, List<TechRiskMetric>> grouped = new LinkedHashMap<>();
        for (TechRiskMetric metric : fixedMetrics) {
            Assert.hasText(metric.getHandlerCode(), "固定指标未配置取数处理器：" + metric.getMetricCode());
            Assert.isTrue(metricHandlers.containsKey(metric.getHandlerCode()),
                "未注册指标取数处理器：" + metric.getHandlerCode());
            grouped.computeIfAbsent(metric.getHandlerCode(), key -> new ArrayList<>()).add(metric);
        }
        Map<String, String> values = new HashMap<>();
        Map<String, String> descriptions = new HashMap<>();
        for (Map.Entry<String, List<TechRiskMetric>> entry : grouped.entrySet()) {
            List<TechRiskMetricValueVo> loaded = metricHandlers.get(entry.getKey()).batchLoad(
                new TechRiskMetricLoadContext(entry.getKey(), List.of(object),
                    entry.getValue(), timeRange));
            List<TechRiskMetricValueVo> safeValues = loaded == null
                ? Collections.emptyList() : loaded;
            for (TechRiskMetric metric : entry.getValue()) {
                TechRiskMetricValueVo matched = safeValues.stream()
                    .filter(Objects::nonNull)
                    .filter(value -> object.getId().equals(value.getObjectId()))
                    .filter(value -> metric.getMetricCode().equalsIgnoreCase(value.getMetricCode()))
                    .findFirst().orElse(null);
                Assert.notNull(matched, "未取得指标真实值：" + metric.getMetricCode());
                if (matched.getDataType() != null && !matched.getDataType().trim().isEmpty()) {
                    Assert.isTrue(metric.getDataType().equalsIgnoreCase(matched.getDataType()),
                        "指标返回类型与定义不一致：" + metric.getMetricCode());
                }
                validateRawValue(metric, matched.getRawValue());
                values.put(normalize(metric.getMetricCode()), matched.getRawValue());
                if (matched.getValueDescription() != null) {
                    descriptions.put(normalize(metric.getMetricCode()), matched.getValueDescription());
                }
            }
        }
        return new LoadedValues(values, descriptions);
    }

    /** 判断指标是否参与评分，兼容用途为空的历史评分指标。 */
    private boolean supportsScore(TechRiskMetric metric) {
        return metric.getMetricUsage() == null
            || TechRiskMetricUsage.supportsScore(metric.getMetricUsage());
    }

    /** 判断指标是否参与统计。 */
    private boolean isStatMetric(TechRiskMetric metric) {
        return metric.getMetricUsage() != null
            && TechRiskMetricUsage.supportsStat(metric.getMetricUsage());
    }

    /** 数据获取测试只允许单一评分或统计用途。 */
    private void validateSingleMetricUsage(TechRiskMetric metric) {
        Integer usage = metric.getMetricUsage();
        Assert.isTrue(usage == null || TechRiskMetricUsage.isSingleUsage(usage),
            "指标用途只能是评分或统计");
    }

    /** 校验统计处理器返回状态及其声明的强类型度量字段。 */
    private void validateStatMeasure(TechRiskMetric metric, TechRiskStatMeasure measure,
        TechRiskStatMeasureType measureType) {
        // 第零步：处理器明确判定的空值 / 不适用（例如非关基机构、分母为 0）是正常结果，试算通过（决策 B5）。
        if (TechRiskRunStat.STATUS_EMPTY.equalsIgnoreCase(measure.getResultStatus())) {
            return;
        }
        // 第一步：确认处理器明确报告成功，并返回可展示的原始值。
        Assert.isTrue("SUCCESS".equalsIgnoreCase(measure.getResultStatus()),
            measure.getErrorMessage() == null ? "统计指标真实取数失败："
                + metric.getMetricCode() : measure.getErrorMessage());
        Assert.hasText(measure.getRawValue(), "统计指标真实值为空：" + metric.getMetricCode());
        Assert.notNull(measureType, "统计指标度量类型为空：" + metric.getMetricCode());
        // 第二步：按度量协议校验聚合所需字段，避免只有展示文本却无法统计。
        switch (measureType) {
            case NUMBER -> {
                Assert.notNull(measure.getNumericValue(),
                    "统计指标数值为空：" + metric.getMetricCode());
                validateRawValue(metric, measure.getRawValue());
            }
            case MATCH -> Assert.notNull(measure.getMatchedFlag(),
                "统计指标匹配标志为空：" + metric.getMetricCode());
            case RATIO -> {
                Assert.notNull(measure.getNumeratorValue(),
                    "统计指标比例分子为空：" + metric.getMetricCode());
                Assert.notNull(measure.getDenominatorValue(),
                    "统计指标比例分母为空：" + metric.getMetricCode());
            }
            case AVERAGE -> {
                Assert.notNull(measure.getNumericValue(),
                    "统计指标机构平均值为空：" + metric.getMetricCode());
                Assert.notNull(measure.getNumeratorValue(),
                    "统计指标底层总和为空：" + metric.getMetricCode());
                Assert.notNull(measure.getDenominatorValue(),
                    "统计指标有效数量为空：" + metric.getMetricCode());
            }
            case DISTINCT_SET -> {
                Assert.notNull(measure.getNumericValue(),
                    "统计指标去重数量为空：" + metric.getMetricCode());
                Assert.notNull(measure.getDistinctValues(),
                    "统计指标去重内容为空：" + metric.getMetricCode());
                validateRawValue(metric, measure.getRawValue());
            }
            default -> throw new IllegalArgumentException(
                "不支持的统计指标度量类型：" + measureType);
        }
    }

    /** 创建评分用途的独立测试结果。 */
    private TechRiskMetricDataTestPurposeResultVo scorePurposeResult(TechRiskMetric metric,
        String rawValue, String description, String error) {
        // 评分用途保留现有原始值和处理器解释，供页面独立展示。
        TechRiskMetricDataTestPurposeResultVo result = new TechRiskMetricDataTestPurposeResultVo();
        result.setPurpose("SCORE");
        result.setHandlerCode(metric.getHandlerCode());
        result.setRawValue(rawValue);
        result.setValueDescription(description);
        result.setSuccess(error == null);
        result.setErrorMessage(error);
        return result;
    }

    /** 创建统计用途的独立强类型测试结果。 */
    private TechRiskMetricDataTestPurposeResultVo statPurposeResult(TechRiskMetric metric,
        TechRiskStatMeasure measure, TechRiskStatMeasureType measureType,
        String handlerCode, String error) {
        // 统计用途同时返回展示值和聚合组成字段，便于客户判断具体失败环节。
        TechRiskMetricDataTestPurposeResultVo result = new TechRiskMetricDataTestPurposeResultVo();
        result.setPurpose("STAT");
        result.setHandlerCode(handlerCode);
        result.setMeasureType(measureType == null ? null : measureType.name());
        if (measure != null) {
            result.setRawValue(measure.getRawValue() == null
                && TechRiskRunStat.STATUS_EMPTY.equalsIgnoreCase(measure.getResultStatus())
                ? "空值：" + measure.getErrorMessage() : measure.getRawValue());
            result.setNumericValue(measure.getNumericValue());
            result.setMatchedFlag(measure.getMatchedFlag());
            result.setNumeratorValue(measure.getNumeratorValue());
            result.setDenominatorValue(measure.getDenominatorValue());
        }
        result.setSuccess(error == null);
        result.setErrorMessage(error);
        return result;
    }

    /** 合并各用途失败原因，任一用途失败即判定指标失败。 */
    private String combinePurposeErrors(List<TechRiskMetricDataTestPurposeResultVo> results) {
        // 按评分、统计顺序形成稳定且可定位的总体错误信息。
        List<String> errors = results.stream().filter(result -> !result.isSuccess())
            .map(result -> ("SCORE".equals(result.getPurpose()) ? "评分取值：" : "统计取值：")
                + result.getErrorMessage())
            .collect(java.util.stream.Collectors.toList());
        return errors.isEmpty() ? null : String.join("；", errors);
    }

    /** 返回兼容旧接口的主展示值，双用途时优先使用评分值。 */
    private String primaryRawValue(List<TechRiskMetricDataTestPurposeResultVo> results) {
        // 先查评分用途；显式遍历允许失败结果保留空值。
        for (TechRiskMetricDataTestPurposeResultVo result : results) {
            if ("SCORE".equals(result.getPurpose())) {
                return result.getRawValue();
            }
        }
        // 纯统计指标回退到统计展示值，无结果时保持兼容空值。
        return results.isEmpty() ? null : results.get(0).getRawValue();
    }

    /** 使用已经取得的真实依赖值执行单个公式指标。 */
    private String evaluateFormula(TechRiskMetric metric,
        Map<String, TechRiskMetric> metricIndex, Map<String, String> values) {
        List<TechRiskMetricFormulaEvaluator.VariableValue> variables = new ArrayList<>();
        for (String reference : TechRiskMetricFormulaRules.extractReferences(
            metric.getFormulaContent(), metricIndex.keySet())) {
            TechRiskMetric dependency = metricIndex.get(normalize(reference));
            String rawValue = values.get(normalize(reference));
            Assert.notNull(rawValue, "缺少指标真实值：" + reference);
            variables.add(toVariable(dependency, rawValue));
        }
        TechRiskMetricFormulaEvaluator.EvaluationResult evaluated =
            TechRiskMetricFormulaEvaluator.evaluate(metric.getFormulaContent(), variables);
        Assert.isTrue(metric.getDataType().equalsIgnoreCase(evaluated.getResultType()),
            "公式结果类型与指标定义不一致：" + metric.getMetricCode());
        if ("NUMBER".equalsIgnoreCase(metric.getDataType())) {
            return evaluated.getNumberValue().stripTrailingZeros().toPlainString();
        }
        if ("STRING".equalsIgnoreCase(metric.getDataType())) {
            return evaluated.getStringValue();
        }
        return String.valueOf(evaluated.getBooleanValue());
    }

    /** 将已校验的原始值转换成公式执行器强类型变量。 */
    private TechRiskMetricFormulaEvaluator.VariableValue toVariable(TechRiskMetric metric,
        String rawValue) {
        if ("NUMBER".equalsIgnoreCase(metric.getDataType())) {
            return TechRiskMetricFormulaEvaluator.VariableValue.number(metric.getMetricCode(),
                new BigDecimal(rawValue.trim()));
        }
        if ("STRING".equalsIgnoreCase(metric.getDataType())) {
            return TechRiskMetricFormulaEvaluator.VariableValue.string(metric.getMetricCode(),
                rawValue);
        }
        return TechRiskMetricFormulaEvaluator.VariableValue.bool(metric.getMetricCode(),
            Boolean.valueOf(rawValue.trim()));
    }

    /** 严格校验非空值是否符合指标声明的数据类型。 */
    private void validateRawValue(TechRiskMetric metric, String rawValue) {
        Assert.hasText(rawValue, "指标真实值为空：" + metric.getMetricCode());
        String trimmed = rawValue.trim();
        if ("NUMBER".equalsIgnoreCase(metric.getDataType())) {
            try {
                new BigDecimal(trimmed);
            } catch (NumberFormatException exception) {
                throw new IllegalArgumentException("指标真实值不是有效数值：" + metric.getMetricCode());
            }
            return;
        }
        if ("BOOLEAN".equalsIgnoreCase(metric.getDataType())) {
            Assert.isTrue("true".equalsIgnoreCase(trimmed)
                    || "false".equalsIgnoreCase(trimmed),
                "指标真实值不是有效布尔值：" + metric.getMetricCode());
            return;
        }
        Assert.isTrue("STRING".equalsIgnoreCase(metric.getDataType()),
            "不支持的指标数据类型：" + metric.getDataType());
    }

    /** 根据固定或动态时间策略解析本次测试取数范围。 */
    private TechRiskTimeRangeVo resolveTimeRange(TechRiskTimeStrategyVo strategy) {
        if ("DYNAMIC".equalsIgnoreCase(strategy.getStrategyType())) {
            TechRiskTimeRangeVo range = timeStrategyService.calculate(strategy.getHandlerCode(),
                LocalDateTime.now());
            Assert.notNull(range, "动态时间策略未返回时间范围");
            return range;
        }
        if ("POINT".equalsIgnoreCase(strategy.getFixedMode())) {
            return TechRiskTimeRangeVo.fixedPoint(strategy.getTimePoint());
        }
        return new TechRiskTimeRangeVo(strategy.getStartTime(), strategy.getEndTime());
    }

    /**
     * 锁定领域主档并确认存在，串行化当前事务内的指标数据测试。
     *
     * @param domainId 领域主键
     */
    private void lockDomain(String domainId) {
        // 第一步：同值更新获取行锁，不依据影响行数判断领域是否存在。
        domainDao.lockById(domainId);
        // 第二步：在当前事务内确认领域存在，锁持续保护后续验证状态写入。
        Assert.notNull(domainDao.selectById(domainId), "所属领域不存在");
    }

    /** 按标准化指标编码建立当前领域启用指标索引。 */
    private Map<String, TechRiskMetric> indexMetrics(List<TechRiskMetric> metrics) {
        Map<String, TechRiskMetric> index = new LinkedHashMap<>();
        if (metrics != null) {
            for (TechRiskMetric metric : metrics) {
                if (metric != null && metric.getMetricCode() != null) {
                    index.putIfAbsent(normalize(metric.getMetricCode()), metric);
                }
            }
        }
        return index;
    }

    /** 按指标主键建立当前领域启用指标索引。 */
    private Map<String, TechRiskMetric> indexMetricsById(List<TechRiskMetric> metrics) {
        Map<String, TechRiskMetric> index = new LinkedHashMap<>();
        if (metrics != null) {
            for (TechRiskMetric metric : metrics) {
                if (metric != null && metric.getId() != null) {
                    index.putIfAbsent(metric.getId(), metric);
                }
            }
        }
        return index;
    }

    /** 创建不持久化测试明细的接口结果。 */
    private TechRiskMetricDataTestResultVo result(TechRiskMetric metric, String rawValue,
        int revision, String description,
        List<TechRiskMetricDataTestPurposeResultVo> purposeResults) {
        TechRiskMetricDataTestResultVo result = new TechRiskMetricDataTestResultVo();
        result.setMetricId(metric.getId());
        result.setDataType(metric.getDataType());
        result.setRawValue(rawValue);
        result.setValueDescription(description);
        result.setVerifyStatus(metric.getVerifyStatus());
        result.setRevision(revision);
        result.setPurposeResults(purposeResults);
        return result;
    }

    /** 保存单项真实取数结果及处理器解释。 */
    private static final class LoadedValues {
        private final Map<String, String> values;
        private final Map<String, String> descriptions;

        private LoadedValues(Map<String, String> values, Map<String, String> descriptions) {
            this.values = values;
            this.descriptions = descriptions;
        }
    }

    private String normalize(String metricCode) {
        return metricCode == null ? "" : metricCode.toUpperCase(Locale.ROOT);
    }

    protected String currentUserNo() {
        TrustedPrincipal principal = AuthContextHolder.getPrincipal();
        Assert.notNull(principal, "当前登录用户不存在");
        Assert.hasText(principal.getUserNo(), "当前登录用户编号不存在");
        return principal.getUserNo();
    }
}
