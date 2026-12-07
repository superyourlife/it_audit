/*
 * <p>文件名称: TechRiskModelVersionServiceImpl.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskModelDao;
import com.szkingdom.audit.module.techrisk.dao.TechRiskModelVersionDao;
import com.szkingdom.audit.module.techrisk.dao.TechRiskDomainDao;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatAggregationCompatibility;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMetricHandler;
import com.szkingdom.audit.module.techrisk.pojo.*;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.*;
import com.szkingdom.audit.module.techrisk.pojo.vo.*;
import com.szkingdom.audit.module.techrisk.service.TechRiskMetricService;
import com.szkingdom.audit.module.techrisk.service.TechRiskModelVersionService;
import com.szkingdom.audit.module.techrisk.service.TechRiskRatingStandardService;
import com.szkingdom.audit.module.techrisk.service.TechRiskSummaryStrategyService;
import com.szkingdom.audit.module.techrisk.service.TechRiskTimeStrategyService;
import com.szkingdom.koca.admin.tenant.holder.TenantIdHolder;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import com.szkingdom.koca.idgenerator.IdGenerator;
import com.szkingdom.koca.core.protocol.PageListResult;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import jakarta.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/** 模型草稿与版本生命周期服务实现。 */
@Service("techRiskModelVersionService")
public class TechRiskModelVersionServiceImpl implements TechRiskModelVersionService {
    @Resource private TechRiskModelDao techRiskModelDao;
    @Resource private TechRiskDomainDao techRiskDomainDao;
    @Resource private TechRiskModelVersionDao techRiskModelVersionDao;
    @Resource private TechRiskMetricService techRiskMetricService;
    @Resource private TechRiskTimeStrategyService techRiskTimeStrategyService;
    @Resource private TechRiskSummaryStrategyService techRiskSummaryStrategyService;
    @Resource private TechRiskRatingStandardService techRiskRatingStandardService;
    @Resource private IdGenerator idGenerator;
    @Autowired(required = false)
    private Map<String, TechRiskStatMetricHandler> statMetricHandlers = Collections.emptyMap();

    /** {@inheritDoc} */
    @Override
    public TechRiskModelDraftVo queryDraft(String modelId) {
        // 第一步：按可信租户确认模型存在。
        String tenantId = currentTenantId();
        TechRiskModel model = requireModel(tenantId, modelId);
        // 第二步：查询草稿版本并批量组装完整指标规则快照。
        TechRiskModelVersion version = techRiskModelVersionDao.selectDraftByModelId(tenantId, modelId);
        return buildDraft(model, version, tenantId);
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void saveDraft(TechRiskModelDraftSaveVo saveVo) {
        // 第一步：读取一次可信上下文并确认模型和外部配置均可用。
        String tenantId = currentTenantId();
        String userNo = currentUserNo();
        TechRiskModel model = requireModel(tenantId, saveVo.getModelId());
        lockDomain(model.getDomainId());
        model = requireModel(tenantId, saveVo.getModelId());
        Assert.isTrue(model.getDomainId().equals(saveVo.getDomainId()), "模型所属领域不允许通过草稿修改");
        validateReferencedResources(saveVo);
        List<TechRiskSummaryStrategy> summaryStrategies = techRiskSummaryStrategyService
            .resolveEnabledSnapshots(saveVo.getSummaryStrategyIds(), model.getDomainId());
        validateSavedSummaryStrategies(saveVo.getMetrics(), summaryStrategies);
        // 第二步：获取或创建当前唯一草稿版本。
        TechRiskModelVersion version = techRiskModelVersionDao.selectDraftByModelId(tenantId, model.getId());
        if (version == null) {
            String versionId = idGenerator.getId("TECH_RISK_MODEL_VERSION");
            version = TechRiskModelVersion.createDraft(versionId, tenantId, model.getId(),
                nextVersionNo(tenantId, model.getId(), saveVo.getVersionType()), saveVo.getVersionName(),
                saveVo.getTimeStrategyId(), saveVo.getRatingStandardId(), saveVo.getTotalScore(), userNo);
            Assert.isTrue(techRiskModelVersionDao.insertVersion(version) == 1, "模型草稿创建失败");
            model.bindDraft(versionId, userNo);
        } else {
            Assert.isTrue(saveVo.getVersionId() == null || version.getId().equals(saveVo.getVersionId()),
                "草稿版本已变化，请刷新后重试");
            version.updateDraft(saveVo.getVersionName(), saveVo.getTimeStrategyId(),
                saveVo.getRatingStandardId(), saveVo.getTotalScore(), userNo);
            Assert.isTrue(techRiskModelVersionDao.updateVersion(version) == 1, "草稿已被其他用户修改，请刷新后重试");
        }
        // 第三步：更新主档并使用批量ID、批量写入替换完整快照。
        model.updateDefinition(saveVo.getModelName(), saveVo.getModelDesc(), userNo);
        Assert.isTrue(techRiskModelDao.update(model) == 1, "模型已被其他用户修改，请刷新后重试");
        replaceSnapshot(tenantId, version.getId(), saveVo.getMetrics());
        replaceSummaryStrategySnapshot(tenantId, version.getId(), summaryStrategies);
        version.replaceSummaryStrategies(summaryStrategies);
        appendLog(tenantId, model.getId(), version.getId(), "SAVE_DRAFT", "保存模型草稿", userNo);
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public TechRiskValidationResultVo validateDraft(String modelId, String versionId) {
        // 第一步：从数据库重新读取租户内草稿，不采信客户端规则内容。
        String tenantId = currentTenantId();
        TechRiskModel model = requireModel(tenantId, modelId);
        lockDomain(model.getDomainId());
        model = requireModel(tenantId, modelId);
        TechRiskModelVersion version = requireVersion(tenantId, versionId, modelId);
        Assert.isTrue("DRAFT".equals(version.getVersionState()), "只有草稿可以校验");
        List<TechRiskModelMetric> metrics = loadMetrics(tenantId, versionId);
        loadSummaryStrategies(tenantId, version);
        // 第二步：执行纯领域规则并返回稳定错误码。
        TechRiskValidationResultVo result = validateWithResourceState(model, version, metrics);
        // 第三步：保存本次权威校验结果，任何草稿变更都会在领域对象中重置该标记。
        if (result.isValid()) {
            version.setValidatedFlag("1");
            version.setModifiedUserNo(currentUserNo());
            version.setGmtModified(new java.sql.Timestamp(System.currentTimeMillis()));
            Assert.isTrue(techRiskModelVersionDao.updateVersion(version) == 1, "草稿已被其他用户修改，请刷新后重试");
        }
        return result;
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void publish(TechRiskModelPublishVo publishVo) {
        // 第一步：重新读取草稿并执行服务端权威校验。
        String tenantId = currentTenantId();
        String userNo = currentUserNo();
        TechRiskModel model = requireModel(tenantId, publishVo.getModelId());
        lockDomain(model.getDomainId());
        model = requireModel(tenantId, publishVo.getModelId());
        TechRiskModelVersion version = requireVersion(tenantId, publishVo.getVersionId(), model.getId());
        loadSummaryStrategies(tenantId, version);
        List<TechRiskModelMetric> metrics = loadMetrics(tenantId, version.getId());
        validateCurrentSummaryStrategyMasters(model, version, metrics);
        TechRiskValidationResultVo validation = validateWithResourceState(model, version, metrics);
        Assert.isTrue(validation.isValid(), firstValidationMessage(validation));
        // 第二步：发布不可变快照并解除草稿引用，但不自动激活。
        version.publish(true, userNo);
        Assert.isTrue(techRiskModelVersionDao.updateVersion(version) == 1, "版本已被其他用户修改，请刷新后重试");
        model.clearDraft(version.getId(), userNo);
        Assert.isTrue(techRiskModelDao.update(model) == 1, "模型已被其他用户修改，请刷新后重试");
        // 第三步：记录发布审计日志。
        appendLog(tenantId, model.getId(), version.getId(), "PUBLISH", "发布版本" + version.getVersionNo(), userNo);
    }

    /** {@inheritDoc} */
    @Override
    public List<TechRiskModelVersionVo> queryVersions(String modelId) {
        // 第一步：确认模型属于当前租户。
        String tenantId = currentTenantId();
        requireModel(tenantId, modelId);
        // 第二步：一次查询版本及关联名称。
        return techRiskModelVersionDao.selectVersions(tenantId, modelId);
    }

    /** 分页查询版本列表并按版本号或名称筛选。 */
    @Override
    public PageListResult<TechRiskModelVersionVo> queryVersionsPage(TechRiskModelVersionQueryVo queryVo) {
        TechRiskModelVersionQueryVo effective = queryVo == null ? new TechRiskModelVersionQueryVo() : queryVo;
        String tenantId = currentTenantId();
        requireModel(tenantId, effective.getModelId());
        return new PageListResult<>(techRiskModelVersionDao.selectVersionsPage(tenantId, effective));
    }

    /** {@inheritDoc} */
    @Override
    public TechRiskModelVersionDetailVo queryVersionDetail(String modelId, String versionId) {
        // 第一步：按可信租户确认模型与版本归属，任何状态版本均以只读方式返回。
        String tenantId = currentTenantId();
        TechRiskModel model = requireModel(tenantId, modelId);
        TechRiskModelVersion version = requireVersion(tenantId, versionId, modelId);
        // 第二步：批量加载完整指标与规则快照并复制到强类型只读详情。
        TechRiskModelVersionDetailVo detail = new TechRiskModelVersionDetailVo();
        detail.setModelId(model.getId()); detail.setModelName(model.getModelName());
        detail.setModelCode(model.getModelCode()); detail.setModelDesc(model.getModelDesc());
        detail.setDomainId(model.getDomainId()); detail.setVersionId(version.getId());
        detail.setVersionNo(version.getVersionNo()); detail.setVersionName(version.getVersionName());
        detail.setVersionState(version.getVersionState()); detail.setTimeStrategyId(version.getTimeStrategyId());
        detail.setRatingStandardId(version.getRatingStandardId());
        detail.setTotalScore(version.getTotalScore());
        detail.setValidated("1".equals(version.getValidatedFlag()));
        detail.setMetrics(loadMetrics(tenantId, version.getId()));
        detail.setSummaryStrategies(loadSummaryStrategies(tenantId, version));
        // 第三步：复用版本列表的关联名称，避免循环查询策略与评级服务。
        TechRiskModelVersionVo summary = techRiskModelVersionDao.selectVersions(tenantId, modelId)
            .stream().filter(item -> versionId.equals(item.getId())).findFirst().orElse(null);
        if (summary != null) {
            detail.setTimeStrategyName(summary.getTimeStrategyName());
            detail.setRatingStandardName(summary.getRatingStandardName());
        }
        return detail;
    }

    /** {@inheritDoc} */
    @Override
    public TechRiskModelVersion queryExecutionVersion(String tenantId, String versionId) {
        // 第一步：按批次固化租户查询版本，异步执行线程不依赖当前登录上下文。
        //Assert.hasText(tenantId, "租户编号不能为空");
        Assert.hasText(versionId, "版本主键不能为空");
        TechRiskModelVersion version = techRiskModelVersionDao.selectById(tenantId, versionId);
        Assert.notNull(version, "运行版本不存在：" + versionId);
        // 第二步：加载不可变策略关联，执行器不得回查当前策略主档。
        loadSummaryStrategies(tenantId, version);
        return version;
    }

    /** {@inheritDoc} */
    @Override
    public List<TechRiskModelMetric> queryExecutionMetrics(String tenantId, String versionId) {
        // 第一步：按批次固化租户加载模型指标和评分规则快照。
       // Assert.hasText(tenantId, "租户编号不能为空");
        Assert.hasText(versionId, "版本主键不能为空");
        List<TechRiskModelMetric> metrics = loadMetrics(tenantId, versionId).stream()
            .filter(TechRiskModelMetric::isScoreMetric).collect(Collectors.toList());
        // 第二步：本期评分执行只接收跑分指标，纯统计版本不得进入评分引擎。
        Assert.notEmpty(metrics, "运行版本没有评分指标快照");
        return metrics;
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String cloneDraft(TechRiskModelDraftCloneVo cloneVo) {
        // 第一步：确认目标模型没有未完成草稿，并加载来源快照。
        String tenantId = currentTenantId();
        String userNo = currentUserNo();
        TechRiskModel model = requireModel(tenantId, cloneVo.getModelId());
        TechRiskModelVersion existingDraft = techRiskModelVersionDao.selectDraftByModelId(
            tenantId, model.getId());
        TechRiskModelVersion source = requireVersion(tenantId, cloneVo.getSourceVersionId(), model.getId());
        Assert.isTrue(!"DRAFT".equals(source.getVersionState()), "请选择已发布的历史版本");
        List<TechRiskModelMetric> sourceMetrics = loadMetrics(tenantId, source.getId());
        assertCurrentMetricResources(model.getDomainId(), sourceMetrics);
        List<TechRiskSummaryStrategy> sourceStrategies = loadSummaryStrategies(tenantId, source);
        List<TechRiskSummaryStrategy> currentStrategies = techRiskSummaryStrategyService
            .resolveEnabledSnapshots(sourceStrategies.stream().map(TechRiskSummaryStrategy::getId)
                .collect(Collectors.toList()), model.getDomainId());
        TechRiskModelMetric.validateSummaryStrategyConfiguration(sourceMetrics, currentStrategies);
        // 第二步：创建下一版本草稿并完整复制指标与规则。
        String nextVersion = nextVersionNo(tenantId, model.getId(), cloneVo.getVersionType());
        String draftId; TechRiskModelVersion draft;
        if (existingDraft == null) {
            draftId = idGenerator.getId("TECH_RISK_MODEL_VERSION");
            draft = TechRiskModelVersion.createDraft(draftId, tenantId, model.getId(),
                nextVersion, cloneVo.getVersionName(), source.getTimeStrategyId(),
                source.getRatingStandardId(), source.getTotalScore(), userNo);
            Assert.isTrue(techRiskModelVersionDao.insertVersion(draft) == 1, "草稿复制失败");
        } else {
            draft = existingDraft; draftId = existingDraft.getId();
            draft.replaceDraft(nextVersion, cloneVo.getVersionName(), source.getTimeStrategyId(),
                source.getRatingStandardId(), source.getTotalScore(), userNo);
            Assert.isTrue(techRiskModelVersionDao.updateVersion(draft) == 1,
                "现有草稿已被其他用户修改，请刷新后重试");
        }
        // 完整替换现有草稿或新草稿的指标与评分规则快照。
        cloneSnapshot(tenantId, draftId, sourceMetrics);
        replaceSummaryStrategySnapshot(tenantId, draftId, currentStrategies);
        draft.replaceSummaryStrategies(currentStrategies);
        // 第三步：绑定草稿并记录来源版本。
        if (existingDraft == null) {
            model.bindDraft(draftId, userNo);
            Assert.isTrue(techRiskModelDao.update(model) == 1, "模型已被其他用户修改，请刷新后重试");
        }
        appendLog(tenantId, model.getId(), draftId, "CLONE_DRAFT", "基于" + source.getVersionNo() + "创建草稿", userNo);
        return draftId;
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void activate(TechRiskModelActivateVo activateVo) {
        // 第一步：读取目标版本和当前激活版本。
        String tenantId = currentTenantId();
        String userNo = currentUserNo();
        TechRiskModel model = requireModel(tenantId, activateVo.getModelId());
        lockDomain(model.getDomainId());
        model = requireModel(tenantId, activateVo.getModelId());
        TechRiskModelVersion target = requireVersion(tenantId, activateVo.getVersionId(), model.getId());
        TechRiskModelVersion active = techRiskModelVersionDao.selectActiveByModelId(tenantId, model.getId());
        Assert.isTrue(active == null || !active.getId().equals(target.getId()), "该版本已经生效");
        // 第二步：任何写入前重新校验目标快照当前引用的指标仍启用且验证正常。
        assertCurrentMetricResources(model.getDomainId(), loadMetrics(tenantId, target.getId()));
        // 第三步：先归档旧运行版本，再激活目标版本。
        if (active != null) {
            active.archive(userNo);
            Assert.isTrue(techRiskModelVersionDao.updateVersion(active) == 1, "当前生效版本已变化，请刷新后重试");
        }
        target.activate(userNo);
        Assert.isTrue(techRiskModelVersionDao.updateVersion(target) == 1, "目标版本已变化，请刷新后重试");
        // 第四步：更新主档指针并记录激活日志。
        model.activateVersion(target.getId(), userNo);
        Assert.isTrue(techRiskModelDao.update(model) == 1, "模型已被其他用户修改，请刷新后重试");
        appendLog(tenantId, model.getId(), target.getId(), "ACTIVATE", "激活版本" + target.getVersionNo(), userNo);
    }

    /** {@inheritDoc} */
    @Override
    public List<TechRiskModelChangeLogVo> queryChangeLogs(String modelId) {
        // 第一步：确认模型属于当前租户。
        String tenantId = currentTenantId();
        requireModel(tenantId, modelId);
        // 第二步：一次查询全量变更记录。
        return techRiskModelVersionDao.selectChangeLogs(tenantId, modelId);
    }

    /** 校验草稿引用的策略、评级和指标均存在且有效。 */
    private void validateReferencedResources(TechRiskModelDraftSaveVo saveVo) {
        // 第一步：通过对应服务校验单值资源，禁止跨模块直接访问Dao。
        com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeStrategyVo strategy =
            techRiskTimeStrategyService.queryById(saveVo.getTimeStrategyId());
        Assert.notNull(strategy, "时间策略不存在");
        Assert.isTrue(saveVo.getDomainId().equals(strategy.getDomainId()), "时间策略不属于模型领域");
        if (saveVo.getRatingStandardId() != null && !saveVo.getRatingStandardId().trim().isEmpty()) {
            com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskRatingStandardVo standard =
                techRiskRatingStandardService.queryById(saveVo.getRatingStandardId());
            Assert.notNull(standard, "评级标准不存在");
            Assert.isTrue(saveVo.getDomainId().equals(standard.getDomainId()), "评级标准不属于模型领域");
        }
        // 第二步：一次查询领域指标并在内存核对全部选择项。
        TechRiskMetricQueryVo queryVo = new TechRiskMetricQueryVo();
        queryVo.setDomainId(saveVo.getDomainId());
        List<TechRiskMetricVo> available = techRiskMetricService.query(queryVo);
        Map<String, TechRiskMetricVo> index = available.stream()
            .collect(Collectors.toMap(TechRiskMetricVo::getId, value -> value, (left, right) -> left));
        Set<String> keys = new HashSet<>();
        for (TechRiskModelMetricSaveVo metric : saveVo.getMetrics()) {
            Integer usage = metric.getMetricUsage() == null ? (Integer) 1 : metric.getMetricUsage();
            String key = metric.getMetricId() + "\u0000" + usage;
            Assert.isTrue(keys.add(key), "模型指标重复：" + metric.getMetricName()
                + (Integer.valueOf(1).equals(usage) ? "（参与评分）" : "（参与统计）"));
            TechRiskMetricVo resource = index.get(metric.getMetricId());
            Assert.notNull(resource, "指标不存在或不属于模型领域：" + metric.getMetricName());
            assertMetricUsable(resource, metric.getMetricName());
            assertMetricPurpose(resource, usage, metric.getMetricName());
            // 指标业务快照来自当前主档，客户端只负责提交用途及模型配置。
            metric.setMetricCode(resource.getMetricCode());
            metric.setMetricName(resource.getMetricName());
            metric.setDataType(resource.getDataType());
            metric.setFormulaContent(resource.getFormulaContent());
            metric.setCategoryName(resource.getTypeName());
            snapshotDetailMetadata(metric, resource, usage);
            metric.setStatHandlerCode(Integer.valueOf(2).equals(usage)
                ? resource.getStatHandlerCode() : null);
            metric.setStatSourceType(Integer.valueOf(2).equals(usage)
                ? resource.getStatSourceType() : null);
            metric.setReferencedScoringMetricId(Integer.valueOf(2).equals(usage)
                ? resource.getReferencedScoringMetricId() : null);
            if (Integer.valueOf(2).equals(usage) && !"FORMULA".equals(resource.getSourceType())) {
                validateStatSnapshot(metric.getStatSourceType(), metric.getStatHandlerCode(),
                    metric.getReferencedScoringMetricId(), metric.getStatAggType(),
                    resource.getMetricName());
            }
        }
    }

    /**
     * 从当前指标主档固化机构风险详情页元数据和两级分类（决策15、A）。
     *
     * @param metric 客户端提交的模型指标配置
     * @param resource 当前指标主档
     * @param usage 模型指标用途
     */
    private void snapshotDetailMetadata(TechRiskModelMetricSaveVo metric, TechRiskMetricVo resource,
        Integer usage) {
        // 第一步：元数据只来自主档，客户端只决定评分模式等模型配置。
        metric.setCalcDesc(resource.getCalcDesc());
        metric.setComplianceRequirement(resource.getComplianceRequirement());
        metric.setComplianceValue(resource.getComplianceValue());
        metric.setResultType(resource.getResultType());
        metric.setEnumOptions(resource.getEnumOptions());
        metric.setMetricDesc(resource.getMetricDesc());
        metric.setDetailVisible(resource.getDetailVisible());
        metric.setCategorySortNo(resource.getTypeSortNo());
        metric.setParentCategoryName(resource.getParentTypeName());
        metric.setParentCategorySortNo(resource.getParentTypeSortNo());
        // 第二步：评分页签展示单位取主档；统计页签保留模型中配置的展示单位，未配置时回落到主档。
        boolean statUsage = Integer.valueOf(2).equals(usage);
        if (!statUsage || metric.getDisplayUnit() == null || metric.getDisplayUnit().trim().isEmpty()) {
            metric.setDisplayUnit(resource.getDisplayUnit());
        }
    }

    /** 批量替换草稿指标和规则快照。 */
    private void replaceSnapshot(String tenantId, String versionId, List<TechRiskModelMetricSaveVo> saveMetrics) {
        // 第一步：一次删除旧规则和旧指标快照。
        techRiskModelVersionDao.deleteRules(tenantId, versionId);
        techRiskModelVersionDao.deleteMetrics(tenantId, versionId);
        // 第二步：一次申请完整指标和规则主键集合。
        int ruleCount = saveMetrics.stream().filter(metric -> Integer.valueOf(1).equals(metric.getMetricUsage())
                && !TechRiskModelMetric.SCORE_MODE_RAW_ONLY.equals(metric.getScoreMode()))
            .mapToInt(metric -> metric.getRules() == null ? 0 : metric.getRules().size()).sum();
        List<String> metricIds = idGenerator.getIdList("TECH_RISK_MODEL_METRIC", saveMetrics.size());
        List<String> ruleIds = ruleCount == 0 ? Collections.emptyList()
            : idGenerator.getIdList("TECH_RISK_SCORE_RULE", ruleCount);
        // 第三步：在内存构建强类型实体并批量入库。
        List<TechRiskModelMetric> metrics = new ArrayList<>();
        List<TechRiskScoreRule> rules = new ArrayList<>();
        int ruleIndex = 0;
        for (int metricIndex = 0; metricIndex < saveMetrics.size(); metricIndex++) {
            TechRiskModelMetricSaveVo saveMetric = saveMetrics.get(metricIndex);
            TechRiskModelMetric metric = TechRiskModelMetric.create(metricIds.get(metricIndex), tenantId,
                versionId, saveMetric);
            metrics.add(metric);
            if (metric.isScoring()) {
                List<TechRiskScoreRuleSaveVo> saveRules = saveMetric.getRules() == null
                    ? Collections.emptyList() : saveMetric.getRules();
                for (TechRiskScoreRuleSaveVo saveRule : saveRules) {
                    rules.add(TechRiskScoreRule.create(ruleIds.get(ruleIndex++), tenantId, metric.getId(), saveRule));
                }
            }
        }
        Assert.isTrue(techRiskModelVersionDao.insertMetrics(metrics) == metrics.size(), "模型指标保存失败");
        if (!rules.isEmpty()) {
            Assert.isTrue(techRiskModelVersionDao.insertRules(rules) == rules.size(), "评分规则保存失败");
        }
    }

    /**
     * 完整替换草稿的有序汇总策略快照。
     *
     * @param tenantId 可信租户编号
     * @param versionId 草稿版本主键
     * @param strategies 服务端解析后的有序策略快照
     */
    private void replaceSummaryStrategySnapshot(String tenantId, String versionId,
        List<TechRiskSummaryStrategy> strategies) {
        // 第一步：清除当前草稿旧关联，保证列表缩减和清空均能生效。
        techRiskModelVersionDao.deleteSummaryStrategies(tenantId, versionId);
        // 第二步：非空快照一次批量写入，并校验完整落库。
        List<TechRiskSummaryStrategy> effective = strategies == null
            ? Collections.emptyList() : strategies;
        if (!effective.isEmpty()) {
            Assert.isTrue(techRiskModelVersionDao.insertSummaryStrategies(
                tenantId, versionId, effective) == effective.size(), "模型汇总策略保存失败");
        }
    }

    /**
     * 加载版本固化的有序汇总策略并绑定到领域快照。
     *
     * @param tenantId 批次或当前上下文固化的租户编号
     * @param version 模型版本
     * @return 有序汇总策略快照
     */
    private List<TechRiskSummaryStrategy> loadSummaryStrategies(String tenantId,
        TechRiskModelVersion version) {
        // 单次查询完整关联并由版本对象执行防御性复制。
        List<TechRiskSummaryStrategy> strategies = techRiskModelVersionDao
            .selectSummaryStrategies(tenantId, version.getId());
        List<TechRiskSummaryStrategy> effective = strategies == null
            ? Collections.emptyList() : strategies;
        version.replaceSummaryStrategies(effective);
        return version.getSummaryStrategies();
    }

    /**
     * 保存写入前按统计用途校验汇总策略数量与启用状态。
     *
     * @param metrics 客户端指标配置
     * @param strategies 服务端解析后的策略快照
     */
    private void validateSavedSummaryStrategies(List<TechRiskModelMetricSaveVo> metrics,
        List<TechRiskSummaryStrategy> strategies) {
        // 保存对象尚未生成指标实体，只读取强类型用途字段执行同一业务约束。
        boolean containsStatMetric = metrics != null && metrics.stream()
            .anyMatch(metric -> Integer.valueOf(2).equals(metric.getMetricUsage()));
        if (containsStatMetric) {
            Assert.notEmpty(strategies, "统计模型至少配置一个启用的汇总策略");
            Assert.isTrue(strategies.stream().allMatch(TechRiskSummaryStrategy::isActive),
                "统计模型只能配置启用的汇总策略");
        }
    }

    /**
     * 发布前按版本中的有序来源主键重新校验当前策略主档。
     *
     * @param model 模型主档
     * @param version 待发布版本及其已保存策略快照
     * @param metrics 待发布指标快照
     */
    private void validateCurrentSummaryStrategyMasters(TechRiskModel model,
        TechRiskModelVersion version, List<TechRiskModelMetric> metrics) {
        // 第一步：仅统计模型需要发布期策略主档校验，并先拒绝没有保存策略的版本。
        boolean containsStatMetric = metrics != null && metrics.stream()
            .anyMatch(TechRiskModelMetric::isStatMetric);
        if (!containsStatMetric) {
            return;
        }
        TechRiskModelMetric.validateSummaryStrategyConfiguration(metrics,
            version.getSummaryStrategies());
        // 第二步：按保存顺序批量解析当前主档；服务负责校验存在、启用、Handler及领域兼容。
        List<String> strategyIds = version.getSummaryStrategies().stream()
            .map(TechRiskSummaryStrategy::getId).collect(Collectors.toList());
        List<TechRiskSummaryStrategy> currentStrategies = techRiskSummaryStrategyService
            .resolveEnabledSnapshots(strategyIds, model.getDomainId());
        TechRiskModelMetric.validateSummaryStrategyConfiguration(metrics, currentStrategies);
        // 当前主档仅用于发布准入，不回写version，历史名称与Handler快照保持不变。
    }

    /** 将已加载的历史快照复制到新草稿。 */
    private void cloneSnapshot(String tenantId, String versionId, List<TechRiskModelMetric> sourceMetrics) {
        // 第一步：将领域快照转换为强类型保存对象。
        List<TechRiskModelMetricSaveVo> saveMetrics = new ArrayList<>();
        for (TechRiskModelMetric source : sourceMetrics) {
            TechRiskModelMetricSaveVo metric = new TechRiskModelMetricSaveVo();
            metric.setMetricId(source.getMetricId()); metric.setMetricCode(source.getMetricCode());
            metric.setMetricName(source.getMetricName()); metric.setDataType(source.getDataType());
            metric.setCategoryName(source.getCategoryName());
            metric.setMetricUsage(source.getMetricUsage()); metric.setStatAggType(source.getStatAggType());
            metric.setDisplayUnit(source.getDisplayUnit()); metric.setDecimalScale(source.getDecimalScale());
            metric.setStatSortNo(source.getStatSortNo());
            metric.setStatHandlerCode(source.getStatHandlerCode());
            metric.setStatSourceType(source.getStatSourceType());
            metric.setReferencedScoringMetricId(source.getReferencedScoringMetricId());
            metric.setScoreMode(source.getScoreMode()); metric.setDetailVisible(source.getDetailVisible());
            metric.setCalcDesc(source.getCalcDesc());
            metric.setComplianceRequirement(source.getComplianceRequirement());
            metric.setComplianceValue(source.getComplianceValue());
            metric.setResultType(source.getResultType()); metric.setEnumOptions(source.getEnumOptions());
            metric.setMetricDesc(source.getMetricDesc());
            metric.setCategorySortNo(source.getCategorySortNo());
            metric.setParentCategoryName(source.getParentCategoryName());
            metric.setParentCategorySortNo(source.getParentCategorySortNo());
            metric.setFormulaContent(source.getFormulaContent()); metric.setWeightValue(source.getWeightValue());
            metric.setSortNo(source.getSortNo()); metric.setEmptyEnabled(Boolean.valueOf("1".equals(source.getEmptyEnabled())));
            metric.setEmptyScore(source.getEmptyScore()); metric.setEmptyColorValue(source.getEmptyColorValue());
            metric.setEmptyVeto(Boolean.valueOf("1".equals(source.getEmptyVeto())));
            metric.setRules(source.isScoreMetric() ? source.getRules().stream()
                .map(this::toSaveRule).collect(Collectors.toList()) : new ArrayList<>());
            saveMetrics.add(metric);
        }
        // 第二步：复用统一批量替换逻辑生成新主键并持久化。
        replaceSnapshot(tenantId, versionId, saveMetrics);
    }

    /** 将评分规则快照转换为复制入参。 */
    private TechRiskScoreRuleSaveVo toSaveRule(TechRiskScoreRule source) {
        TechRiskScoreRuleSaveVo rule = new TechRiskScoreRuleSaveVo();
        rule.setRuleType(source.getRuleType()); rule.setOperatorCode(source.getOperatorCode());
        rule.setMatchValue(source.getMatchValue()); rule.setLowerValue(source.getLowerValue());
        rule.setLowerExpression(source.getLowerExpression());
        rule.setLowerInclusive(Boolean.valueOf("1".equals(source.getLowerInclusive()))); rule.setUpperValue(source.getUpperValue());
        rule.setUpperExpression(source.getUpperExpression());
        rule.setUpperInclusive(Boolean.valueOf("1".equals(source.getUpperInclusive()))); rule.setScoreValue(source.getScoreValue());
        rule.setColorValue(source.getColorValue());
        rule.setVetoFlag(Boolean.valueOf("1".equals(source.getVetoFlag()))); rule.setSortNo(source.getSortNo());
        return rule;
    }

    /** 结合当前资源有效状态执行发布权威校验。 */
    private TechRiskValidationResultVo validateWithResourceState(TechRiskModel model,
        TechRiskModelVersion version, List<TechRiskModelMetric> metrics) {
        // 第一步：校验版本快照引用的指标当前仍启用且通过真实数据验证。
        assertCurrentMetricResources(model.getDomainId(), metrics);
        TechRiskModelMetric.validateSummaryStrategyConfiguration(metrics,
            version.getSummaryStrategies());
        // 第二步：判断已选评级标准是否仍属于当前领域且处于有效状态。
        boolean ratingExists = true;
        if (version.getRatingStandardId() != null && !version.getRatingStandardId().trim().isEmpty()) {
            try {
                com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskRatingStandardVo standard =
                    techRiskRatingStandardService.queryById(version.getRatingStandardId());
                ratingExists = standard != null && standard.isActive()
                    && model.getDomainId().equals(standard.getDomainId());
            } catch (IllegalArgumentException exception) {
                ratingExists = false;
            }
        }
        // 第三步：一次查询领域全部指标，明确收集状态为作废的指标编码。
        TechRiskMetricQueryVo query = new TechRiskMetricQueryVo(); query.setDomainId(model.getDomainId());
        List<TechRiskMetricVo> resources = techRiskMetricService.query(query);
        java.util.Set<String> obsoleteCodes = resources.stream()
            .filter(item -> !item.isActive()).map(TechRiskMetricVo::getMetricCode)
            .filter(java.util.Objects::nonNull).map(value -> value.toUpperCase(java.util.Locale.ROOT))
            .collect(Collectors.toSet());
        // 第四步：由领域校验器形成稳定的RATING_STANDARD和FORMULA_OBSOLETE错误码。
        return TechRiskModelValidationRules.validateDraft(model.getModelName(), model.getDomainId(),
            version.getTimeStrategyId(), version.getRatingStandardId(), metrics,
            ratingExists, obsoleteCodes);
    }

    /** 按当前指标主档重新校验模型快照中的全部指标。 */
    private void assertCurrentMetricResources(String domainId,
        List<TechRiskModelMetric> snapshotMetrics) {
        TechRiskMetricQueryVo query = new TechRiskMetricQueryVo();
        query.setDomainId(domainId);
        Map<String, TechRiskMetricVo> index = techRiskMetricService.query(query).stream()
            .collect(Collectors.toMap(TechRiskMetricVo::getId, value -> value,
                (left, right) -> left));
        for (TechRiskModelMetric snapshot : snapshotMetrics) {
            TechRiskMetricVo resource = index.get(snapshot.getMetricId());
            Assert.notNull(resource, "指标不存在或不属于模型领域：" + snapshot.getMetricName());
            assertMetricUsable(resource, snapshot.getMetricName());
            assertMetricPurpose(resource, snapshot.getMetricUsage(), snapshot.getMetricName());
            if (snapshot.isStatMetric()) {
                if (snapshot.getFormulaContent() == null || snapshot.getFormulaContent().trim().isEmpty()) {
                    validateStatSnapshot(snapshot.getStatSourceType(), snapshot.getStatHandlerCode(),
                        snapshot.getReferencedScoringMetricId(), snapshot.getStatAggType(),
                        snapshot.getMetricName());
                }
                if ("SCORING_METRIC_REFERENCE".equals(snapshot.getStatSourceType())) {
                    TechRiskMetricVo referenced = index.get(snapshot.getReferencedScoringMetricId());
                    Assert.notNull(referenced,
                        "引用的评分指标不存在：" + snapshot.getMetricName());
                    assertMetricUsable(referenced, referenced.getMetricName());
                    Assert.isTrue(TechRiskMetricUsage.supportsScore(referenced.getMetricUsage()),
                        "引用指标不支持评分取值：" + referenced.getMetricName());
                    Assert.isTrue("FIXED".equals(referenced.getSourceType()),
                        "统计指标只能引用固定评分指标：" + referenced.getMetricName());
                    Assert.isTrue(Objects.equals(snapshot.getDataType(), referenced.getDataType()),
                        "引用评分指标的数据类型不一致：" + snapshot.getMetricName());
                }
            }
        }
    }

    /** 校验版本统计处理器快照仍已注册且度量类型与聚合方式兼容。 */
    private void validateStatSnapshot(String sourceType, String handlerCode,
        String referencedScoringMetricId, String aggregationType, String metricName) {
        if ("FORMULA".equals(sourceType)) {
            return;
        }
        if ("SCORING_METRIC_REFERENCE".equals(sourceType)) {
            Assert.hasText(referencedScoringMetricId,
                metricName + "：引用评分指标快照不能为空");
            Assert.isTrue(java.util.Set.of("SUM", "MAX", "MIN", "MEDIAN")
                .contains(aggregationType), metricName + "：引用评分指标仅支持数值聚合");
            return;
        }
        // 第一步：版本必须固化处理器Code，发布时不得回读当前指标主档替代历史快照。
        Assert.hasText(handlerCode, metricName + "：统计处理器快照不能为空");
        TechRiskStatMetricHandler handler = statMetricHandlers.get(handlerCode);
        Assert.notNull(handler, metricName + "：统计处理器未注册：" + handlerCode);
        // 第二步：复用运行期同一兼容性规则，避免保存成功后运行协议不匹配。
        TechRiskStatAggregationCompatibility.validate(handler.getMeasureType(), aggregationType,
            metricName);
    }

    /** 校验模型快照用途仍被当前指标主档支持。 */
    private void assertMetricPurpose(TechRiskMetricVo resource, Integer usage, String fallbackName) {
        String name = resource.getMetricName() == null ? fallbackName : resource.getMetricName();
        Assert.notNull(usage, "模型指标用途不合法");
        Assert.notNull(resource.getMetricUsage(), "指标用途未配置：" + name);
        if (Integer.valueOf(1).equals(usage)) {
            Assert.isTrue(TechRiskMetricUsage.supportsScore(resource.getMetricUsage()),
                "指标不支持参与评分：" + name);
        } else if (Integer.valueOf(2).equals(usage)) {
            Assert.isTrue(TechRiskMetricUsage.supportsStat(resource.getMetricUsage()),
                "指标不支持参与统计：" + name);
        } else {
            throw new IllegalArgumentException("模型指标用途不合法");
        }
    }

    /** 统一限制模型只能引用启用且验证正常的指标。 */
    private void assertMetricUsable(TechRiskMetricVo resource, String fallbackName) {
        String name = resource.getMetricName() == null ? fallbackName : resource.getMetricName();
        Assert.isTrue(resource.isActive(), "指标已作废：" + name);
        Assert.isTrue(resource.isVerified(), "指标未通过数据获取测试：" + name);
    }

    /** 批量读取指标和规则并建立父子关系。 */
    private List<TechRiskModelMetric> loadMetrics(String tenantId, String versionId) {
        // 第一步：批量查询指标，再以完整主键列表批量查询规则。
        List<TechRiskModelMetric> metrics = techRiskModelVersionDao.selectMetrics(tenantId, versionId);
        if (metrics.isEmpty()) {
            return metrics;
        }
        List<String> metricIds = metrics.stream().filter(TechRiskModelMetric::isScoreMetric)
            .map(TechRiskModelMetric::getId).collect(Collectors.toList());
        if (metricIds.isEmpty()) {
            metrics.forEach(metric -> metric.setRules(Collections.emptyList()));
            return metrics;
        }
        List<TechRiskScoreRule> rules = techRiskModelVersionDao.selectRules(tenantId, metricIds);
        // 第二步：在内存按父主键分组并组装快照。
        Map<String, List<TechRiskScoreRule>> ruleIndex = new HashMap<>();
        for (TechRiskScoreRule rule : rules) {
            ruleIndex.computeIfAbsent(rule.getModelMetricId(), key -> new ArrayList<>()).add(rule);
        }
        metrics.forEach(metric -> metric.setRules(ruleIndex.getOrDefault(metric.getId(), Collections.emptyList())));
        return metrics;
    }

    /** 组装模型草稿展示对象。 */
    private TechRiskModelDraftVo buildDraft(TechRiskModel model, TechRiskModelVersion version, String tenantId) {
        TechRiskModelDraftVo draft = new TechRiskModelDraftVo();
        draft.setModelId(model.getId()); draft.setModelName(model.getModelName());
        draft.setModelCode(model.getModelCode()); draft.setModelDesc(model.getModelDesc());
        draft.setDomainId(model.getDomainId());
        if (version != null) {
            draft.setVersionId(version.getId()); draft.setVersionNo(version.getVersionNo());
            draft.setVersionName(version.getVersionName()); draft.setVersionState(version.getVersionState());
            draft.setTimeStrategyId(version.getTimeStrategyId());
            draft.setRatingStandardId(version.getRatingStandardId());
            draft.setTotalScore(version.getTotalScore());
            draft.setValidated("1".equals(version.getValidatedFlag()));
            draft.setMetrics(loadMetrics(tenantId, version.getId()));
            draft.setSummaryStrategies(loadSummaryStrategies(tenantId, version));
        } else {
            draft.setTotalScore(new java.math.BigDecimal("100"));
            draft.setVersionNo(nextVersionNo(tenantId, model.getId(), "MINOR"));
            draft.setVersionState("DRAFT");
        }
        return draft;
    }

    /** 按大版本或小版本交互语义计算下一版本号。 */
    private String nextVersionNo(String tenantId, String modelId, String versionType) {
        // 第一步：从所有标准历史版本中分别找出最大主版本和该主版本最大次版本。
        List<TechRiskModelVersionVo> versions = techRiskModelVersionDao.selectVersions(tenantId, modelId);
        int maximumMajor = 0; int maximumMinor = -1;
        for (TechRiskModelVersionVo version : versions) {
            String normalized = version.getVersionNo() == null ? "" : version.getVersionNo().replace("v", "");
            String[] parts = normalized.split("\\.");
            if (parts.length == 2) {
                try {
                    int major = Integer.parseInt(parts[0]); int minor = Integer.parseInt(parts[1]);
                    if (major > maximumMajor) { maximumMajor = major; maximumMinor = minor; }
                    else if (major == maximumMajor) { maximumMinor = Math.max(maximumMinor, minor); }
                } catch (NumberFormatException ignored) {
                    // 非标准历史版本不参与自动编号，但仍保留在历史列表中。
                }
            }
        }
        // 第二步：首次版本恒为v1.0；大版本主号加一归零，小版本仅次号加一。
        if (maximumMajor == 0) { return "v1.0"; }
        if ("MAJOR".equalsIgnoreCase(versionType)) { return "v" + (maximumMajor + 1) + ".0"; }
        return "v" + maximumMajor + "." + (maximumMinor + 1);
    }

    /** 按租户查询并确认模型存在。 */
    private TechRiskModel requireModel(String tenantId, String modelId) {
        Assert.hasText(modelId, "模型主键不能为空");
        TechRiskModel model = techRiskModelDao.selectById(tenantId, modelId);
        Assert.notNull(model, "模型不存在或无权访问");
        return model;
    }

    /** 锁定领域主档，串行化模型资源校验与同领域指标失效。 */
    private void lockDomain(String domainId) {
        // 第一步：同值更新获取行锁，不依据影响行数判断领域是否存在。
        techRiskDomainDao.lockById(domainId);
        // 第二步：在当前事务内确认领域存在，行锁持续保护后续模型资源校验。
        Assert.notNull(techRiskDomainDao.selectById(domainId), "模型所属领域不存在");
    }

    /** 按租户查询并确认版本属于指定模型。 */
    private TechRiskModelVersion requireVersion(String tenantId, String versionId, String modelId) {
        Assert.hasText(versionId, "版本主键不能为空");
        TechRiskModelVersion version = techRiskModelVersionDao.selectById(tenantId, versionId);
        Assert.notNull(version, "模型版本不存在或无权访问");
        Assert.isTrue(modelId.equals(version.getModelId()), "模型版本归属不正确");
        return version;
    }

    /** 返回第一条服务端校验错误。 */
    private String firstValidationMessage(TechRiskValidationResultVo result) {
        return result.getErrors().isEmpty() ? "模型配置校验未通过" : result.getErrors().get(0).getMessage();
    }

    /** 追加模型变更日志。 */
    private void appendLog(String tenantId, String modelId, String versionId, String type,
        String detail, String userNo) {
        TechRiskModelChangeLog log = TechRiskModelChangeLog.create(
            idGenerator.getId("TECH_RISK_MODEL_CHANGE_LOG"), tenantId, modelId, versionId,
            type, detail, userNo);
        Assert.isTrue(techRiskModelVersionDao.insertChangeLog(log) == 1, "模型变更日志保存失败");
    }

    /** 获取可信租户并在缺失时失败。 */
    private String currentTenantId() {
        String tenantId = TenantIdHolder.getTenantId();
       // Assert.hasText(tenantId, "当前租户上下文不存在");
        return tenantId;
    }

    /** 获取可信用户并在缺失时失败。 */
    private String currentUserNo() {
        TrustedPrincipal principal = AuthContextHolder.getPrincipal();
        Assert.notNull(principal, "当前登录用户不存在");
        Assert.hasText(principal.getUserNo(), "当前登录用户编号不存在");
        return principal.getUserNo();
    }
}
