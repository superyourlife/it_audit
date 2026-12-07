/*
 * <p>文件名称: TechRiskRunBatchExecutorImpl.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.config.TechRiskAsyncConfig;
import com.szkingdom.audit.module.techrisk.dao.TechRiskRunDao;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasure;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatAggregationCompatibility;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMetricLoadContext;
import com.szkingdom.audit.module.techrisk.handler.summary.TechRiskSummaryStrategyHandler;
import com.szkingdom.audit.module.techrisk.pojo.*;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskModelVersionService;
import com.szkingdom.audit.module.techrisk.service.TechRiskMetricAcquisitionService;
import com.szkingdom.audit.module.techrisk.service.TechRiskRunBatchExecutor;
import com.szkingdom.audit.module.techrisk.service.TechRiskScoringEngine;
import com.szkingdom.audit.module.techrisk.service.TechRiskStatisticsEngine;
import com.szkingdom.audit.module.techrisk.service.TechRiskTimeStrategyService;
import com.szkingdom.koca.idgenerator.IdGenerator;
import org.springframework.scheduling.annotation.Async;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;
import org.springframework.util.Assert;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import jakarta.annotation.Resource;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 已持久化科技风险批次的默认异步执行器。 */
@Service("techRiskRunBatchExecutor")
public class TechRiskRunBatchExecutorImpl implements TechRiskRunBatchExecutor {
    private static final Logger LOGGER = LoggerFactory.getLogger(TechRiskRunBatchExecutorImpl.class);
    private static final int CHUNK_SIZE = 100;
    private static final int ERROR_LIMIT = 1900;
    @Resource private TechRiskRunDao runDao;
    @Resource private TechRiskModelVersionService modelVersionService;
    @Resource private TechRiskTimeStrategyService timeStrategyService;
    @Resource private TechRiskScoringEngine scoringEngine;
    @Resource private TechRiskMetricAcquisitionService metricAcquisitionService;
    @Resource private TechRiskStatisticsEngine statisticsEngine;
    @Resource private TechRiskRunRegionResolver runRegionResolver;
    @Autowired(required = false)
    private Map<String, TechRiskStatMetricHandler> statMetricHandlers = Collections.emptyMap();
    @Autowired(required = false)
    private Map<String, TechRiskSummaryStrategyHandler> summaryStrategyHandlers = Collections.emptyMap();
    @Resource private IdGenerator idGenerator;
    @Resource private TransactionTemplate transactionTemplate;

    /** 异步加载持久化批次并按固定大小分块评分；使用跑分专用线程池，提交请求和定时回调可立即返回。 */
    @Async(TechRiskAsyncConfig.RUN_EXECUTOR)
    @Override
    public void executeAsync(String batchId) {
        TechRiskRunBatch batch = null;
        try {
            // 第一步：加载批次上下文并原子取得执行权，重复调度不会重复评分。
            batch = runDao.selectBatchForExecution(batchId);
            Assert.notNull(batch, "运行批次不存在：" + batchId);
            if (!"PENDING".equals(batch.getBatchStatus())) { return; }
            batch.setGmtStarted(new Timestamp(System.currentTimeMillis()));
            Assert.isTrue(runDao.startBatch(batch) == 1, "运行批次已被其他执行器处理");
            batch.setBatchStatus("RUNNING");
            final TechRiskRunBatch executingBatch = batch;
            // 第二步：一次构建版本不可变快照、时间范围和待处理对象队列。
            TechRiskModelVersionSnapshot snapshot = loadSnapshot(executingBatch);
            TechRiskTimeRangeVo timeRange = resolveTimeRange(executingBatch);
            List<TechRiskRunObject> pendingObjects = runDao.selectPendingObjects(
                executingBatch.getTenantId(), executingBatch.getId());
            snapshotRegions(pendingObjects);
            // 第三步：一次使用全部待处理对象评分，保证动态聚合样本不被持久化分块截断。
            if (terminationRequested(executingBatch)) {
                finish(executingBatch, "TERMINATED", null);
                return;
            }
            List<TechRiskObject> acquisitionObjects = pendingObjects.stream().map(this::toRiskObject)
                .collect(Collectors.toList());
            TechRiskMetricAcquisition acquisition = metricAcquisitionService == null ? null
                : metricAcquisitionService.acquire(snapshot, acquisitionObjects, timeRange);
            // 第三步：统一取值后先评分；评分基础设施失败仍继续独立统计分支。
            List<TechRiskModelMetric> scoreMetrics = snapshot.getMetrics().stream()
                .filter(TechRiskModelMetric::isScoreMetric).collect(Collectors.toList());
            boolean scoringEnabled = !scoreMetrics.isEmpty() || snapshot.getMetrics().isEmpty();
            TechRiskScoringResult scoringResult = TechRiskScoringResult.of(
                Collections.emptyList(), Collections.emptyList());
            RuntimeException scoringFailure = null;
            if (scoringEnabled) {
                try {
                    scoringResult = scoreAll(executingBatch, scoringSnapshot(snapshot, scoreMetrics),
                        timeRange, acquisition, pendingObjects);
                } catch (RuntimeException exception) {
                    scoringFailure = exception;
                    pendingObjects.forEach(object -> object.markFailed(concise(exception)));
                }
            }
            // 第四步：评分完成后计算机构、分类和全部统计，状态与评分相互独立。
            TechRiskStatisticsCalculation statistics = executeStatistics(executingBatch, snapshot,
                timeRange, acquisition, pendingObjects);
            if (!scoringEnabled) {
                scoringResult = completeWithoutScoring(pendingObjects, statistics);
            }
            // 第四步：评分完成的对象仍按固定大小分事务持久化。
            for (int start = 0; start < pendingObjects.size(); start += CHUNK_SIZE) {
                if (terminationRequested(executingBatch)) {
                    finish(executingBatch, "TERMINATED", null);
                    return;
                }
                int end = Math.min(start + CHUNK_SIZE, pendingObjects.size());
                List<TechRiskRunObject> chunk = new ArrayList<>(pendingObjects.subList(start, end));
                int successCount = (int) chunk.stream()
                        .filter(item -> "SUCCESS".equals(item.getResultStatus())).count();
                int failureCount = chunk.size() - successCount;
                transactionTemplate.executeWithoutResult(status -> persistChunk(
                        executingBatch, chunk, successCount, failureCount));
            }
            // 第五步：所有对象处理完毕后根据失败数形成成功或部分失败状态。
            TechRiskRunBatch current = runDao.selectBatch(
                executingBatch.getTenantId(), executingBatch.getId());
            String finalState = scoringFailure != null ? "FAILED" : scoreMetrics.isEmpty()
                ? statisticsFinalState(current.getStatisticsStatus())
                : scoringResult.getMetricErrors().isEmpty() ? "SUCCESS" : "PARTIAL_SUCCESS";
            finish(current, finalState, scoringFailure == null
                ? summarizeMetricErrors(scoringResult.getMetricErrors()) : concise(scoringFailure));
        } catch (Exception exception) {
            // 执行基础设施或快照加载失败时，记录明确失败状态供页面诊断。
            if (batch != null) {
                LOGGER.error("科技风险批次执行失败，batchId={}", batch.getId(), exception);
                finish(batch, "FAILED", concise(exception));
            }
        }
    }

    /**
     * 将机构所属证监局固化到本批次对象（详情页按证监局筛选依赖此快照）。
     * 证监局只是展示维度，解析或写入失败只记录日志，不影响评分和统计。
     *
     * @param pendingObjects 待处理对象，辖区名称已由查询从机构主档补齐
     */
    private void snapshotRegions(List<TechRiskRunObject> pendingObjects) {
        if (runRegionResolver == null || pendingObjects == null || pendingObjects.isEmpty()) {
            return;
        }
        try {
            // 第一步：辖区名称唯一映射为证监局组织编码，名称缺失的机构保持为空。
            runRegionResolver.resolve(pendingObjects);
            // 第二步：一次批量写回编码和名称，后续机构主档变化不影响本批次。
            transactionTemplate.executeWithoutResult(status ->
                runDao.updateRunObjectRegions(pendingObjects));
        } catch (RuntimeException exception) {
            LOGGER.warn("科技风险批次证监局快照失败，继续执行评分和统计，原因：{}", concise(exception));
        }
    }

    /** 一次加载版本指标、规则、来源与评级分段并组装只读执行快照。 */
    private TechRiskModelVersionSnapshot loadSnapshot(TechRiskRunBatch batch) {
        // 第一步：通过模型版本服务确认批次版本属于可信租户且仍存在。
        TechRiskModelVersion version = modelVersionService.queryExecutionVersion(
            batch.getTenantId(), batch.getVersionId());
        // 第二步：通过模型版本服务批量加载指标和规则快照。
        List<TechRiskModelMetric> metrics = runDao.selectExecutionMetrics(
            batch.getTenantId(), batch.getVersionId());
        if (metrics == null || metrics.isEmpty()) {
            // 兼容只提供旧评分查询契约的调用方和历史测试装配。
            metrics = modelVersionService.queryExecutionMetrics(batch.getTenantId(), batch.getVersionId());
        } else if (metrics.stream().anyMatch(TechRiskModelMetric::isScoreMetric)) {
            // 评分规则由版本服务完整装配；统计快照继续使用运行DAO一次查询结果。
            List<TechRiskModelMetric> scoreMetrics = modelVersionService.queryExecutionMetrics(
                batch.getTenantId(), batch.getVersionId());
            List<TechRiskModelMetric> merged = metrics.stream().filter(TechRiskModelMetric::isStatMetric)
                .collect(Collectors.toCollection(ArrayList::new));
            merged.addAll(scoreMetrics); metrics = merged;
        }
        // 第三步：一次加载指标来源和评级分段，执行期间不再重复访问配置表。
        TechRiskModelVersionSnapshot snapshot = new TechRiskModelVersionSnapshot();
        snapshot.setVersionId(version.getId()); snapshot.setModelId(version.getModelId());
        snapshot.setTotalScore(version.getTotalScore());
        snapshot.setRatingStandardId(version.getRatingStandardId()); snapshot.setMetrics(metrics);
        // 模型版本服务返回的策略已经是服务器端不可变快照；执行期间不回查当前主档。
        snapshot.setSummaryStrategies(version.getSummaryStrategies());
        snapshot.setMetricSources(runDao.selectExecutionMetricSources(
            batch.getTenantId(), batch.getVersionId()));
        snapshot.setRatingSegments(version.getRatingStandardId() == null
            ? Collections.emptyList()
            : runDao.selectExecutionRatingSegments(version.getRatingStandardId()));
        return snapshot;
    }

    /** 执行统计处理器、三级汇总和独立持久化，统计失败不终止评分分支。 */
    private TechRiskStatisticsCalculation executeStatistics(TechRiskRunBatch batch,
        TechRiskModelVersionSnapshot snapshot,
        TechRiskTimeRangeVo timeRange, TechRiskMetricAcquisition acquisition,
        List<TechRiskRunObject> persistedObjects) {
        // 第一步：没有统计快照时保持NONE状态，不产生空统计结果。
        List<TechRiskModelMetric> statMetrics = snapshot.getMetrics().stream()
            .filter(TechRiskModelMetric::isStatMetric).collect(Collectors.toList());
        if (statMetrics.isEmpty()) { return null; }
        batch.setStatisticsStatus("RUNNING"); batch.setStatisticsErrorSummary(null);
        runDao.updateBatchStatisticsStatus(batch);
        try {
            // 第二步：统计消费统一取值中的度量；兼容旧测试装配时保留原处理器入口。
            List<TechRiskObject> objects = persistedObjects.stream().map(this::toRiskObject)
                .collect(Collectors.toList());
            List<TechRiskStatMeasure> measures = acquisition == null
                ? loadStatisticMeasures(statMetrics, objects, timeRange)
                : acquisition.getStatisticMeasures();
            List<TechRiskModelMetric> effectiveStatMetrics = acquisition == null
                || acquisition.getStatisticMetrics().isEmpty() ? statMetrics : acquisition.getStatisticMetrics();
            // 第三步：在本次新批次中一次发现并固化所有汇总策略、分组和成员交集。
            SummaryExecutionData summaryData = prepareSummarySnapshots(batch, snapshot,
                persistedObjects);
            // 第四步：统计引擎在执行阶段一次生成机构明细及全部策略分组结果。
            Assert.notEmpty(summaryData.strategies, "批次汇总策略快照不能为空");
            TechRiskStatisticsCalculation calculation = statisticsEngine.calculateWithSummaryStrategies(
                batch.getId(), batch.getTenantId(), statMetrics,
                effectiveStatMetrics.stream().filter(metric -> !statMetrics.contains(metric))
                    .collect(Collectors.toList()), persistedObjects, measures,
                summaryData.strategies, summaryData.groups, summaryData.members);
            updateSummaryStatuses(summaryData, calculation);
            bindStatisticPersistence(batch, calculation);
            transactionTemplate.executeWithoutResult(status -> {
                // 每次执行均使用全新batchId；历史批次及其统计快照不得删除或覆盖。
                Assert.isTrue(runDao.insertRunSummaryStrategies(summaryData.strategies)
                    == summaryData.strategies.size(), "汇总策略快照保存失败");
                if (!summaryData.groups.isEmpty()) {
                    Assert.isTrue(runDao.insertRunSummaryGroups(summaryData.groups)
                        == summaryData.groups.size(), "汇总分组快照保存失败");
                }
                if (!summaryData.members.isEmpty()) {
                    Assert.isTrue(runDao.insertRunSummaryMembers(summaryData.members)
                        == summaryData.members.size(), "汇总成员快照保存失败");
                }
                if (!calculation.getDetails().isEmpty()) { runDao.insertRunStats(calculation.getDetails()); }
                if (!calculation.getResults().isEmpty()) { runDao.insertRunStatResults(calculation.getResults()); }
                batch.setStatisticsStatus(calculation.getStatisticsStatus());
                batch.setStatisticsErrorSummary(statisticErrorSummary(calculation));
                runDao.updateBatchStatisticsStatus(batch);
            });
            return calculation;
        } catch (RuntimeException exception) {
            // 第四步：统计基础设施失败只推进统计状态，现有评分结果仍可继续产生。
            LOGGER.error("科技风险批次统计失败，batchId={}", batch.getId(), exception);
            batch.setStatisticsStatus("FAILED"); batch.setStatisticsErrorSummary(concise(exception));
            runDao.updateBatchStatisticsStatus(batch);
            return null;
        }
    }

    /**
     * 在一次批次执行中发现汇总分组并固化对象交集，Handler失败只隔离当前策略。
     *
     * @param batch 当前运行批次
     * @param snapshot 模型版本执行快照
     * @param persistedObjects 批次运行对象快照
     * @return 待持久化的策略、分组和成员快照
     */
    private SummaryExecutionData prepareSummarySnapshots(TechRiskRunBatch batch,
        TechRiskModelVersionSnapshot snapshot, List<TechRiskRunObject> persistedObjects) {
        List<TechRiskSummaryStrategy> configured = snapshot.getSummaryStrategies();
        SummaryExecutionData data = new SummaryExecutionData();
        if (configured == null || configured.isEmpty()) {
            return data;
        }
        String domainId = runDao.selectBatchDomainId(batch.getTenantId(), batch.getId());
        Assert.hasText(domainId, "批次所属领域不存在");
        List<TechRiskSummaryBatchObject> summaryObjects = persistedObjects.stream()
            .map(this::toSummaryBatchObject).collect(Collectors.toList());
        TechRiskSummaryStrategyContext context = new TechRiskSummaryStrategyContext(
            batch.getTenantId(), domainId, batch.getId(),
            LocalDateTime.now(), summaryObjects);
        List<String> strategyIds = idGenerator.getIdList("TECH_RISK_RUN_SUM_STRATEGY",
            configured.size());
        Map<String, TechRiskRunSummaryStrategy> runBySource = new LinkedHashMap<>();
        for (int index = 0; index < configured.size(); index++) {
            TechRiskSummaryStrategy source = configured.get(index);
            TechRiskRunSummaryStrategy run = new TechRiskRunSummaryStrategy();
            run.setId(strategyIds.get(index)); run.setTenantId(batch.getTenantId());
            run.setBatchId(batch.getId()); run.setSourceStrategyId(source.getId());
            run.setStrategyName(source.getStrategyName()); run.setHandlerCode(source.getHandlerCode());
            run.setSortNo(source.getSortNo() == null ? index : source.getSortNo());
            run.setResultStatus("RUNNING"); run.setGmtCreated(new Timestamp(System.currentTimeMillis()));
            data.strategies.add(run); runBySource.put(source.getId(), run);
        }
        Map<String, TechRiskRunObject> objectIndex = new LinkedHashMap<>();
        for (TechRiskRunObject object : persistedObjects) {
            if (object != null && object.getObjectId() != null) {
                objectIndex.putIfAbsent(object.getObjectId(), object);
            }
        }
        List<SummaryGroupPlan> plans = new ArrayList<>();
        for (TechRiskSummaryStrategy source : configured) {
            TechRiskRunSummaryStrategy run = runBySource.get(source.getId());
            TechRiskSummaryStrategyHandler handler = summaryStrategyHandlers.get(source.getHandlerCode());
            if (handler == null) {
                markSummaryFailure(run, "汇总策略处理器未注册：" + source.getHandlerCode());
                continue;
            }
            try {
                List<TechRiskSummaryGroupDefinition> definitions = handler.listGroups(context);
                List<TechRiskSummaryGroupMembers> resolved = handler.resolveMembers(context,
                    definitions == null ? Collections.emptyList() : definitions);
                Map<String, TechRiskSummaryGroupMembers> membersByGroup = resolved == null
                    ? Collections.emptyMap() : resolved.stream().filter(Objects::nonNull)
                    .collect(Collectors.toMap(TechRiskSummaryGroupMembers::getGroupId,
                        Function.identity(), (first, ignored) -> first, LinkedHashMap::new));
                if (definitions != null) {
                    for (TechRiskSummaryGroupDefinition definition : definitions) {
                        if (definition == null) { continue; }
                        TechRiskSummaryGroupMembers resolvedMembers = membersByGroup.get(definition.getGroupId());
                        LinkedHashSet<String> objectIds = new LinkedHashSet<>();
                        if (resolvedMembers != null) {
                            for (String objectId : resolvedMembers.getObjectIds()) {
                                if (objectIndex.containsKey(objectId)) { objectIds.add(objectId); }
                            }
                        }
                        plans.add(new SummaryGroupPlan(run, definition, objectIds, objectIndex));
                    }
                }
                if (definitions == null || definitions.isEmpty()) {
                    run.setResultStatus("SUCCESS");
                }
            } catch (RuntimeException exception) {
                markSummaryFailure(run, concise(exception));
            }
        }
        List<String> groupIds = plans.isEmpty() ? Collections.emptyList()
            : idGenerator.getIdList("TECH_RISK_RUN_SUM_GROUP", plans.size());
        List<String> memberIds = plans.stream().mapToInt(plan -> plan.objectIds.size())
            .sum() == 0 ? Collections.emptyList() : idGenerator.getIdList(
                "TECH_RISK_RUN_SUM_MEMBER", plans.stream().mapToInt(plan -> plan.objectIds.size()).sum());
        int memberIndex = 0;
        for (int index = 0; index < plans.size(); index++) {
            SummaryGroupPlan plan = plans.get(index);
            TechRiskRunSummaryGroup group = new TechRiskRunSummaryGroup();
            group.setId(groupIds.get(index)); group.setTenantId(batch.getTenantId());
            group.setBatchId(batch.getId()); group.setSummaryStrategyId(plan.strategy.getId());
            group.setGroupCode(plan.definition.getGroupId()); group.setGroupName(plan.definition.getGroupName());
            group.setGroupType(plan.definition.getGroupType()); group.setMemberCount(plan.objectIds.size());
            group.setSuccessCount(0); group.setResultStatus("RUNNING");
            group.setGmtCreated(new Timestamp(System.currentTimeMillis())); data.groups.add(group);
            for (String objectId : plan.objectIds) {
                TechRiskRunObject object = plan.objectIndex.get(objectId);
                TechRiskRunSummaryMember member = new TechRiskRunSummaryMember();
                member.setId(memberIds.get(memberIndex++)); member.setTenantId(batch.getTenantId());
                member.setBatchId(batch.getId()); member.setSummaryGroupId(group.getId());
                member.setRunObjectId(object.getId()); member.setObjectId(object.getObjectId());
                member.setObjectCode(object.getObjectCode()); member.setObjectName(object.getObjectName());
                member.setCategoryCode(object.getCategoryCode()); member.setCategoryName(object.getInstitutionTypeName());
                member.setRegionCode(object.getRegionCode()); member.setRegionName(object.getRegionName());
                member.setGmtCreated(new Timestamp(System.currentTimeMillis())); data.members.add(member);
            }
        }
        return data;
    }

    /** 将运行对象转换成供Handler使用的不可变对象快照。 */
    private TechRiskSummaryBatchObject toSummaryBatchObject(TechRiskRunObject object) {
        return new TechRiskSummaryBatchObject(object.getId(), object.getObjectId(), object.getObjectCode(),
            object.getObjectName(), object.getCategoryCode(), object.getInstitutionTypeName(),
            object.getRegionCode(), object.getRegionName());
    }

    /** 按执行结果更新分组及策略状态，空分组也保留明确状态。 */
    private void updateSummaryStatuses(SummaryExecutionData data,
        TechRiskStatisticsCalculation calculation) {
        Map<String, List<TechRiskRunStatResult>> byGroup = calculation.getResults().stream()
            .filter(item -> item.getSummaryGroupId() != null)
            .collect(Collectors.groupingBy(TechRiskRunStatResult::getSummaryGroupId,
                LinkedHashMap::new, Collectors.toList()));
        for (TechRiskRunSummaryGroup group : data.groups) {
            List<TechRiskRunStatResult> results = byGroup.getOrDefault(group.getId(), Collections.emptyList());
            // 空值结果（范围内全部为空值 / 不适用）不是失败，和成功一样计入分组成功数。
            long success = results.stream().filter(item -> "SUCCESS".equals(item.getResultStatus())
                || TechRiskStatisticsEngineImpl.STATUS_EMPTY.equals(item.getResultStatus())).count();
            group.setSuccessCount((int) success);
            String status = results.isEmpty() || success == 0 ? "FAILED"
                : success == results.size() ? "SUCCESS" : "PARTIAL_SUCCESS";
            group.setResultStatus(status);
            if (!"SUCCESS".equals(status)) {
                group.setErrorMessage(limit(results.stream().map(TechRiskRunStatResult::getErrorMessage)
                    .filter(Objects::nonNull).findFirst().orElse("范围内没有可汇总的成功机构度量")));
            }
        }
        for (TechRiskRunSummaryStrategy strategy : data.strategies) {
            List<TechRiskRunSummaryGroup> owned = data.groups.stream()
                .filter(group -> strategy.getId().equals(group.getSummaryStrategyId())).collect(Collectors.toList());
            if ("FAILED".equals(strategy.getResultStatus())) { continue; }
            long success = owned.stream().filter(group -> "SUCCESS".equals(group.getResultStatus())).count();
            strategy.setResultStatus(owned.isEmpty() || success == 0 ? "FAILED"
                : success == owned.size() ? "SUCCESS" : "PARTIAL_SUCCESS");
            if (!"SUCCESS".equals(strategy.getResultStatus())) {
                strategy.setErrorMessage(limit(owned.stream().map(TechRiskRunSummaryGroup::getErrorMessage)
                    .filter(Objects::nonNull).findFirst().orElse(null)));
            }
        }
        boolean anySuccess = data.strategies.stream().anyMatch(item -> "SUCCESS".equals(item.getResultStatus()));
        boolean allSuccess = data.strategies.stream().allMatch(item -> "SUCCESS".equals(item.getResultStatus()));
        if (calculation.getStatisticsStatus() == null || "SUCCESS".equals(calculation.getStatisticsStatus())) {
            calculation.setStatisticsStatus(anySuccess ? (allSuccess ? "SUCCESS" : "PARTIAL_SUCCESS") : "FAILED");
        }
    }

    /** 标记单个策略失败并限制错误内容长度。 */
    private void markSummaryFailure(TechRiskRunSummaryStrategy strategy, String message) {
        strategy.setResultStatus("FAILED"); strategy.setErrorMessage(limit(message));
    }

    /** 汇总策略执行准备结果。 */
    private static final class SummaryExecutionData {
        private final List<TechRiskRunSummaryStrategy> strategies = new ArrayList<>();
        private final List<TechRiskRunSummaryGroup> groups = new ArrayList<>();
        private final List<TechRiskRunSummaryMember> members = new ArrayList<>();
    }

    /** 尚未分配数据库主键的分组成员计划。 */
    private static final class SummaryGroupPlan {
        private final TechRiskRunSummaryStrategy strategy;
        private final TechRiskSummaryGroupDefinition definition;
        private final Set<String> objectIds;
        private final Map<String, TechRiskRunObject> objectIndex;

        private SummaryGroupPlan(TechRiskRunSummaryStrategy strategy,
            TechRiskSummaryGroupDefinition definition, Set<String> objectIds,
            Map<String, TechRiskRunObject> objectIndex) {
            this.strategy = strategy; this.definition = definition;
            this.objectIds = objectIds; this.objectIndex = objectIndex;
        }
    }

    /** 按统计处理器分组批量加载机构级强类型度量。 */
    private List<TechRiskStatMeasure> loadStatisticMeasures(List<TechRiskModelMetric> statMetrics,
        List<TechRiskObject> objects, TechRiskTimeRangeVo timeRange) {
        // 第一步：严格使用版本快照中的处理器Code分组，运行时不得回读当前指标主档配置。
        Map<String, List<TechRiskModelMetric>> byHandler = new java.util.LinkedHashMap<>();
        List<TechRiskStatMeasure> measures = new ArrayList<>();
        for (TechRiskModelMetric metric : statMetrics) {
            if (isStatisticFormulaMetric(metric)) {
                continue;
            }
            if (metric.getStatHandlerCode() == null) {
                appendFailedMeasures(measures, objects, metric, "统计指标未配置可用处理器");
                continue;
            }
            byHandler.computeIfAbsent(metric.getStatHandlerCode(), ignored -> new ArrayList<>()).add(metric);
        }
        // 第二步：处理器异常转换为该组指标的机构级失败，其他处理器继续执行。
        for (Map.Entry<String, List<TechRiskModelMetric>> entry : byHandler.entrySet()) {
            TechRiskStatMetricHandler handler = statMetricHandlers.get(entry.getKey());
            if (handler == null) {
                entry.getValue().forEach(metric -> appendFailedMeasures(measures, objects, metric,
                    "统计处理器未注册：" + entry.getKey()));
                continue;
            }
            try {
                for (TechRiskModelMetric metric : entry.getValue()) {
                    TechRiskStatAggregationCompatibility.validate(handler.getMeasureType(),
                        metric.getStatAggType(), metric.getMetricName() == null
                            ? metric.getMetricCode() : metric.getMetricName());
                }
                List<TechRiskMetric> handlerMetrics = entry.getValue().stream()
                    .map(this::statMetricSourceSnapshot).collect(Collectors.toList());
                List<TechRiskStatMeasure> loaded = handler.batchLoad(new TechRiskStatMetricLoadContext(
                    entry.getKey(), objects, handlerMetrics, timeRange));
                if (loaded != null) { measures.addAll(loaded); }
            } catch (RuntimeException exception) {
                entry.getValue().forEach(metric -> appendFailedMeasures(measures, objects, metric,
                    concise(exception)));
            }
        }
        return measures;
    }

    private boolean isStatisticFormulaMetric(TechRiskModelMetric metric) {
        return metric.getFormulaContent() != null && !metric.getFormulaContent().trim().isEmpty();
    }

    /** 将模型统计指标快照转换为处理器只读指标输入。 */
    private TechRiskMetric statMetricSourceSnapshot(TechRiskModelMetric metric) {
        // 处理器所需代码、名称和数据类型全部来自不可变版本快照。
        TechRiskMetric source = new TechRiskMetric();
        source.setId(metric.getMetricId()); source.setMetricCode(metric.getMetricCode());
        source.setMetricName(metric.getMetricName()); source.setDataType(metric.getDataType());
        source.setStatHandlerCode(metric.getStatHandlerCode());
        return source;
    }

    /** 为一个统计指标补齐所有机构的可隔离失败度量。 */
    private void appendFailedMeasures(List<TechRiskStatMeasure> measures, List<TechRiskObject> objects,
        TechRiskModelMetric metric, String message) {
        // 每个机构保留独立失败记录，汇总引擎据此形成FAILED或PARTIAL_SUCCESS。
        for (TechRiskObject object : objects) {
            TechRiskStatMeasure measure = new TechRiskStatMeasure();
            measure.setObjectId(object.getId()); measure.setMetricCode(metric.getMetricCode());
            measure.setResultStatus("FAILED"); measure.setErrorMessage(message); measures.add(measure);
        }
    }

    /** 批量绑定统计明细和结果主键及公共持久化字段。 */
    private void bindStatisticPersistence(TechRiskRunBatch batch,
        TechRiskStatisticsCalculation calculation) {
        // 第一步：一次申请全部机构明细主键。
        List<String> detailIds = calculation.getDetails().isEmpty() ? Collections.emptyList()
            : idGenerator.getIdList("TECH_RISK_RUN_STAT", calculation.getDetails().size());
        for (int index = 0; index < calculation.getDetails().size(); index++) {
            TechRiskRunStat detail = calculation.getDetails().get(index);
            detail.setId(detailIds.get(index));
            detail.setErrorMessage(limit(detail.getErrorMessage()));
            detail.setGmtCreated(new Timestamp(System.currentTimeMillis()));
        }
        // 第二步：一次申请全部三级结果主键并补齐批次、租户字段。
        List<String> resultIds = calculation.getResults().isEmpty() ? Collections.emptyList()
            : idGenerator.getIdList("TECH_RISK_STAT_RESULT", calculation.getResults().size());
        for (int index = 0; index < calculation.getResults().size(); index++) {
            TechRiskRunStatResult result = calculation.getResults().get(index);
            result.setId(resultIds.get(index)); result.setTenantId(batch.getTenantId());
            result.setBatchId(batch.getId()); result.setGmtCreated(new Timestamp(System.currentTimeMillis()));
            result.setErrorMessage(limit(result.getErrorMessage()));
        }
    }

    /** 从统计计算结果提取批次级失败摘要。 */
    private String statisticErrorSummary(TechRiskStatisticsCalculation calculation) {
        // 成功不保存错误；部分成功和失败使用首个明细错误供批次页面快速诊断。
        if ("SUCCESS".equals(calculation.getStatisticsStatus())) { return null; }
        // 只取失败明细的原因：空值 / 未报送也带说明文字（如“引用评分指标为空值”），但不是失败原因。
        String detailError = calculation.getDetails().stream().filter(TechRiskRunStat::isFailed)
            .map(item -> item.getMetricCode() + "：" + item.getErrorMessage())
            .filter(message -> !message.endsWith("：null")).findFirst().orElse(null);
        String resultError = calculation.getResults().stream()
            .filter(item -> "FAILED".equals(item.getResultStatus()))
            .map(TechRiskRunStatResult::getErrorMessage).filter(Objects::nonNull).findFirst().orElse(null);
        return limit(detailError != null ? detailError
            : resultError != null ? resultError : "统计存在失败明细");
    }

    /** 为评分分支创建仅包含评分指标及其主档来源的执行快照。 */
    private TechRiskModelVersionSnapshot scoringSnapshot(TechRiskModelVersionSnapshot source,
        List<TechRiskModelMetric> scoreMetrics) {
        // 第一步：复制版本级稳定配置。
        TechRiskModelVersionSnapshot result = new TechRiskModelVersionSnapshot();
        result.setVersionId(source.getVersionId()); result.setModelId(source.getModelId());
        result.setTotalScore(source.getTotalScore()); result.setRatingStandardId(source.getRatingStandardId());
        result.setRatingSegments(source.getRatingSegments()); result.setMetrics(scoreMetrics);
        // 第二步：排除纯统计主档，防止统计处理器配置进入评分取值链。
        java.util.Set<String> metricIds = scoreMetrics.stream().map(TechRiskModelMetric::getMetricId)
            .collect(Collectors.toSet());
        result.setMetricSources(source.getMetricSources().stream()
            .filter(item -> metricIds.contains(item.getId())).collect(Collectors.toList()));
        return result;
    }

    /** 纯统计模型将机构队列标记完成但不构造评分明细。 */
    private TechRiskScoringResult completeWithoutScoring(List<TechRiskRunObject> objects,
        TechRiskStatisticsCalculation calculation) {
        // 第一步：统计基础设施整体失败时所有纯统计对象明确失败。
        if (calculation == null) {
            for (TechRiskRunObject object : objects) {
                object.markFailed("统计运行失败");
            }
            return TechRiskScoringResult.of(objects, Collections.emptyList());
        }
        // 第二步：按机构明细判断对象状态，任一统计指标失败即保留机构失败原因。
        Map<String, List<TechRiskRunStat>> details = calculation.getDetails().stream()
            .collect(Collectors.groupingBy(TechRiskRunStat::getRunObjectId));
        for (TechRiskRunObject object : objects) {
            List<TechRiskRunStat> objectDetails = details.getOrDefault(object.getId(), Collections.emptyList());
            // 空值 / 不适用 / 未报送不算对象失败（决策 B5）。
            TechRiskRunStat failed = objectDetails.stream().filter(TechRiskRunStat::isFailed).findFirst()
                .orElse(null);
            if (objectDetails.isEmpty() || failed != null) {
                object.markFailed(failed == null ? "统计处理器未返回机构结果" : failed.getErrorMessage());
            } else {
                object.markStatisticsOnlySuccess();
            }
        }
        return TechRiskScoringResult.of(objects, Collections.emptyList());
    }

    /** 将纯统计状态转换为批次统一终态。 */
    private String statisticsFinalState(String statisticsStatus) {
        // 纯统计批次不得在统计失败时伪装成SUCCESS。
        if ("SUCCESS".equals(statisticsStatus)) { return "SUCCESS"; }
        if ("PARTIAL_SUCCESS".equals(statisticsStatus)) { return "PARTIAL_SUCCESS"; }
        return "FAILED";
    }

    /** 根据批次固化的时间策略计算本次统一取数范围。 */
    private TechRiskTimeRangeVo resolveTimeRange(TechRiskRunBatch batch) {
        // 第一步：通过时间策略服务查询批次指定策略，防止执行时接受客户端时间范围。
        TechRiskTimeStrategy strategy = timeStrategyService.queryById(batch.getTimeStrategyId());
        Assert.notNull(strategy, "运行时间策略不存在：" + batch.getTimeStrategyId());
        // 第二步：固定策略直接固化范围，动态策略由已注册业务处理器计算。
        if ("DYNAMIC".equals(strategy.getStrategyType())) {
            return timeStrategyService.calculate(strategy.getHandlerCode(), LocalDateTime.now());
        }
        if ("POINT".equals(strategy.getFixedMode())) {
            // 固定时间点保持为原始查询值，例如REPORT_YEAR=2025。
            return TechRiskTimeRangeVo.fixedPoint(strategy.getTimePoint());
        }
        return new TechRiskTimeRangeVo(strategy.getStartTime(), strategy.getEndTime());
    }

    /** 使用全体待处理对象一次评分，并将结果映射回持久化快照。 */
    private TechRiskScoringResult scoreAll(TechRiskRunBatch batch, TechRiskModelVersionSnapshot snapshot,
        TechRiskTimeRangeVo timeRange, TechRiskMetricAcquisition acquisition,
        List<TechRiskRunObject> persistedObjects) {
        // 第一步：转换全部对象身份后只调用一次评分引擎。
        List<TechRiskObject> objects = persistedObjects.stream().map(this::toRiskObject)
            .collect(Collectors.toList());
        TechRiskScoringResult scoringResult;
        try {
            scoringResult = acquisition == null ? scoringEngine.score(snapshot, objects, timeRange)
                : scoringEngine.score(snapshot, objects, acquisition);
        } catch (RuntimeException exception) {
            // 不可隔离的评分基础设施异常不能静默转为成功，交由外层统一结束为FAILED。
            throw exception;
        }
        List<TechRiskRunObject> scored = scoringResult.getObjects();
        Map<String, TechRiskRunObject> scoredIndex = scored.stream().collect(Collectors.toMap(
            TechRiskRunObject::getObjectId, Function.identity()));
        for (TechRiskRunObject persisted : persistedObjects) {
            TechRiskRunObject result = scoredIndex.get(persisted.getObjectId());
            if (result == null) { persisted.markFailed("评分引擎未返回对象结果"); }
            else { persisted.applyScoredResult(result); }
        }
        return scoringResult;
    }

    /** 批量绑定评分明细主键并持久化一个完整分块。 */
    private void persistChunk(TechRiskRunBatch batch, List<TechRiskRunObject> persistedObjects,
        int successCount, int failureCount) {
        // 第一步：一次申请本分块全部评分明细主键并在内存中绑定。
        List<TechRiskRunScore> scores = persistedObjects.stream()
            .flatMap(item -> item.getScores().stream()).collect(Collectors.toList());
        List<String> scoreIds = scores.isEmpty() ? Collections.emptyList()
            : idGenerator.getIdList("TECH_RISK_RUN_SCORE", scores.size());
        int scoreIndex = 0;
        for (TechRiskRunObject object : persistedObjects) {
            for (TechRiskRunScore score : object.getScores()) {
                score.bindPersistence(scoreIds.get(scoreIndex++), batch.getTenantId(), object.getId());
            }
        }
        // 第二步：批量写明细、批量更新对象并原子累加批次进度。
        if (!scores.isEmpty()) { runDao.insertRunScores(scores); }
        runDao.updateRunObjects(persistedObjects);
        runDao.updateBatchProgress(batch, persistedObjects.size(), successCount, failureCount);
    }

    /** 将持久化对象快照转换为评分引擎输入对象。 */
    private TechRiskObject toRiskObject(TechRiskRunObject runObject) {
        // 只传递评分需要的稳定对象身份和展示字段。
        TechRiskObject object = new TechRiskObject(); object.setId(runObject.getObjectId());
        object.setObjectCode(runObject.getObjectCode()); object.setObjectName(runObject.getObjectName());
        object.setCategoryId(runObject.getInstitutionTypeId());
        object.setCategoryCode(runObject.getCategoryCode());
        object.setCategoryName(runObject.getInstitutionTypeName());
        return object;
    }

    /** 在分块边界重新读取终止信号。 */
    private boolean terminationRequested(TechRiskRunBatch batch) {
        // 批次状态以数据库最新值为准，避免异步线程使用过期对象。
        TechRiskRunBatch current = runDao.selectBatch(batch.getTenantId(), batch.getId());
        return current == null || "1".equals(current.getTerminateFlag())
            || "TERMINATING".equals(current.getBatchStatus());
    }

    /** 统一结束批次并写入完成时间及错误摘要。 */
    private void finish(TechRiskRunBatch batch, String state, String errorSummary) {
        // 第一步：固化终态、结束时间及安全长度的错误摘要。
        batch.setBatchStatus(state); batch.setGmtFinished(new Timestamp(System.currentTimeMillis()));
        batch.setErrorSummary(limit(errorSummary));
        // 第二步：仅允许运行中的批次进入终态，重复回调不会覆盖结果。
        runDao.finishBatch(batch);
    }

    /** 提取异常根因并限制持久化长度。 */
    private String concise(Exception exception) {
        // 优先记录根因消息，避免持久化堆栈和敏感上下文。
        Throwable cause = exception; while (cause.getCause() != null) { cause = cause.getCause(); }
        String message = cause.getMessage() == null ? cause.getClass().getSimpleName() : cause.getMessage();
        return limit(message);
    }

    /** 按指标顺序汇总共享错误，避免写入每个运行对象。 */
    private String summarizeMetricErrors(List<TechRiskMetricRunError> errors) {
        if (errors == null || errors.isEmpty()) return null;
        StringBuilder summary = new StringBuilder();
        for (TechRiskMetricRunError error : errors) {
            if (summary.length() > 0) summary.append('\n');
            String item = error.getMetricName() + "（" + error.getMetricCode() + "）：" + error.getMessage();
            int remaining = ERROR_LIMIT - summary.length();
            if (item.length() > remaining) {
                break;
            }
            summary.append(item);
        }
        return limit(summary.toString());
    }

    /** 将错误摘要限制在数据库字段安全长度内。 */
    private String limit(String message) {
        // 空错误保持为空，超长错误按字符截断。
        if (message == null) { return null; }
        return message.length() <= ERROR_LIMIT ? message : message.substring(0, ERROR_LIMIT);
    }
}
