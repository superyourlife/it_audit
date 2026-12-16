/*
 * <p>文件名称: TechRiskMetricServiceImpl.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskMetricDao;
import com.szkingdom.audit.module.techrisk.dao.TechRiskModelVersionDao;
import com.szkingdom.audit.module.techrisk.dao.TechRiskDomainDao;
import com.szkingdom.audit.module.techrisk.handler.metric.TechRiskMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMetricHandler;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetricUsage;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetricFormulaEvaluator;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetricFormulaRules;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.*;
import com.szkingdom.audit.module.techrisk.pojo.vo.*;
import com.szkingdom.audit.module.techrisk.service.TechRiskDomainService;
import com.szkingdom.audit.module.techrisk.service.TechRiskMetricDependencyService;
import com.szkingdom.audit.module.techrisk.service.TechRiskMetricDataTestService;
import com.szkingdom.audit.module.techrisk.service.TechRiskMetricService;
import com.szkingdom.audit.module.techrisk.service.TechRiskMetricTypeService;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import com.szkingdom.koca.core.protocol.PageListResult;
import com.szkingdom.koca.idgenerator.IdGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import jakarta.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

/** 科技风险指标服务实现。 */
@Service("techRiskMetricService")
public class TechRiskMetricServiceImpl implements TechRiskMetricService {

    @Resource
    private TechRiskMetricDao techRiskMetricDao;

    @Resource
    private TechRiskDomainDao techRiskDomainDao;

    @Resource
    private TechRiskDomainService domainService;

    @Resource
    private TechRiskMetricTypeService metricTypeService;

    @Resource
    private TechRiskMetricDependencyService metricDependencyService;

    @Resource
    private TechRiskMetricDataTestService metricDataTestService;

    @Resource
    private TechRiskModelVersionDao modelVersionDao;

    @Resource
    private IdGenerator idGenerator;

    @Autowired
    private Map<String, TechRiskMetricHandler> metricHandlers;

    @Autowired(required = false)
    private Map<String, TechRiskStatMetricHandler> statMetricHandlers = Collections.emptyMap();

    /** 跑批开关，互联网配 false：指标取数测试会读指标明细，互联网是密文（见 {@link TechRiskRunSwitch}）。 */
    @Value("${techrisk.run.enabled:true}")
    private boolean runEnabled = true;

    @Override
    public List<TechRiskMetricVo> query(TechRiskMetricQueryVo queryVo) {
        TechRiskMetricQuery effectiveQuery = queryVo == null ? new TechRiskMetricQueryVo() : queryVo;
        return techRiskMetricDao.selectByQuery(effectiveQuery);
    }

    @Override
    public PageListResult<TechRiskMetricVo> queryPage(TechRiskMetricPageQueryVo queryVo) {
        TechRiskMetricPageQueryVo effectiveQuery = queryVo == null
            ? new TechRiskMetricPageQueryVo() : queryVo;
        return new PageListResult<>(techRiskMetricDao.selectPageByQuery(effectiveQuery));
    }

    @Override
    public TechRiskMetricVo queryById(String id) {
        TechRiskMetric metric = techRiskMetricDao.selectById(id);
        Assert.notNull(metric, "指标不存在");
        return TechRiskMetricVo.from(metric);
    }

    /** {@inheritDoc} */
    @Override
    public List<TechRiskMetricHandlerVo> queryHandlers(TechRiskMetricHandlerQueryVo queryVo) {
        TechRiskMetricHandlerQueryVo effectiveQuery = queryVo == null
            ? new TechRiskMetricHandlerQueryVo() : queryVo;
        String keyword = effectiveQuery.getKeyword() == null ? ""
            : effectiveQuery.getKeyword().trim().toLowerCase(Locale.ROOT);
        TechRiskDomainVo domain = domainService.queryById(effectiveQuery.getDomainId());
        Assert.isTrue(domain.isActive(), "所属领域已停用");
        String domainCode = domain.getDomainCode().toUpperCase(Locale.ROOT);
        int limit = effectiveQuery.getLimit() == null ? 10
            : Math.max(1, Math.min(effectiveQuery.getLimit(), 10));
        return metricHandlers.entrySet().stream()
            .filter(entry -> supportsDomain(entry.getValue(), domainCode))
            .filter(entry -> keyword.isEmpty()
                || entry.getKey().toLowerCase(Locale.ROOT).contains(keyword)
                || entry.getValue().getDisplayName().toLowerCase(Locale.ROOT).contains(keyword))
            .sorted(Comparator
                .comparingInt((Map.Entry<String, TechRiskMetricHandler> entry) ->
                    entry.getValue().getSortNo())
                .thenComparing(Map.Entry::getKey))
            .limit(limit)
            .map(entry -> TechRiskMetricHandlerVo.from(entry.getKey(), entry.getValue()))
            .collect(Collectors.toList());
    }

    /** {@inheritDoc} */
    @Override
    public List<TechRiskMetricHandlerVo> queryStatHandlers(TechRiskStatHandlerQueryVo queryVo) {
        // 第一步：解析领域并拒绝为停用领域暴露统计处理器。
        TechRiskStatHandlerQueryVo effectiveQuery = queryVo == null
            ? new TechRiskStatHandlerQueryVo() : queryVo;
        TechRiskDomainVo domain = domainService.queryById(effectiveQuery.getDomainId());
        Assert.isTrue(domain.isActive(), "所属领域已停用");
        String domainCode = domain.getDomainCode().toUpperCase(Locale.ROOT);

        // 第二步：按领域和关键词筛选，再按业务排序号稳定返回有限目录。
        String keyword = effectiveQuery.getKeyword() == null ? ""
            : effectiveQuery.getKeyword().trim().toLowerCase(Locale.ROOT);
        int limit = effectiveQuery.getLimit() == null ? 10
            : Math.max(1, Math.min(effectiveQuery.getLimit(), 10));
        return statMetricHandlers.entrySet().stream()
            .filter(entry -> supportsStatDomain(entry.getValue(), domainCode))
            .filter(entry -> keyword.isEmpty()
                || entry.getKey().toLowerCase(Locale.ROOT).contains(keyword)
                || entry.getValue().getDisplayName().toLowerCase(Locale.ROOT).contains(keyword))
            .sorted(Comparator
                .comparingInt((Map.Entry<String, TechRiskStatMetricHandler> entry) ->
                    entry.getValue().getSortNo())
                .thenComparing(Map.Entry::getKey))
            .limit(limit)
            .map(entry -> TechRiskMetricHandlerVo.from(entry.getKey(), entry.getValue()))
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String add(TechRiskMetricAddVo addVo) {
        validateSingleMetricUsage(addVo.getMetricUsage());
        assertActiveDomain(addVo.getDomainId());
        assertActiveMetricType(addVo.getDomainId(), addVo.getTypeId(), addVo.getMetricUsage());
        Assert.isNull(techRiskMetricDao.selectByDomainAndCode(addVo.getDomainId(), addVo.getMetricCode()),
            "指标编码已存在");
        if ("FORMULA".equals(addVo.getSourceType())) {
            validateFormulaContent(addVo.getDomainId(), addVo.getMetricCode(),
                addVo.getFormulaContent(), null, addVo.getMetricUsage());
        } else if (TechRiskMetricUsage.supportsScore(addVo.getMetricUsage())) {
            validateHandler(addVo.getHandlerCode(), addVo.getDomainId());
        }
        validateStatSourceConfiguration(addVo.getMetricUsage(), addVo.getSourceType(),
            addVo.getStatSourceType(),
            addVo.getStatHandlerCode(), addVo.getReferencedScoringMetricId(), addVo.getDataType(),
            addVo.getDomainId(), null);
        TechRiskMetric entity = TechRiskMetric.createFrom(addVo, currentUserNo(), idGenerator);
        Assert.isTrue(techRiskMetricDao.insert(entity) == 1, "指标新增失败");
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TechRiskMetricMutationResultVo modify(TechRiskMetricModifyVo modifyVo) {
        if (modifyVo.getMetricUsage() != null) {
            validateSingleMetricUsage(modifyVo.getMetricUsage());
        }
        TechRiskMetric existing = techRiskMetricDao.selectById(modifyVo.getId());
        Assert.notNull(existing, "指标不存在");
        lockDomain(existing.getDomainId());
        existing = techRiskMetricDao.selectById(modifyVo.getId());
        Assert.notNull(existing, "指标不存在");
        Assert.isTrue(existing.isActive(), "指标已停用，不允许修改");
        assertActiveDomain(existing.getDomainId());
        // 兼容服务层历史调用：未传用途时保留原用途，旧数据缺失时按评分指标处理。
        if (modifyVo.getMetricUsage() == null) {
            modifyVo.setMetricUsage(existing.getMetricUsage() == null
                ? TechRiskMetricUsage.SCORE : existing.getMetricUsage());
        }
        validateSingleMetricUsage(modifyVo.getMetricUsage());
        assertActiveMetricType(existing.getDomainId(), modifyVo.getTypeId(),
            modifyVo.getMetricUsage());
        if (!existing.getMetricCode().equals(modifyVo.getMetricCode())) {
            TechRiskMetric duplicate = techRiskMetricDao.selectByDomainAndCode(
                existing.getDomainId(), modifyVo.getMetricCode());
            Assert.isTrue(duplicate == null || existing.getId().equals(duplicate.getId()),
                "指标编码已存在");
        }
        if ("FORMULA".equals(modifyVo.getSourceType())) {
            validateFormulaContent(existing.getDomainId(), modifyVo.getMetricCode(),
                modifyVo.getFormulaContent(), existing.getId(), modifyVo.getMetricUsage());
        } else if (TechRiskMetricUsage.supportsScore(modifyVo.getMetricUsage())) {
            validateHandler(modifyVo.getHandlerCode(), existing.getDomainId());
        }
        validateStatSourceConfiguration(modifyVo.getMetricUsage(), modifyVo.getSourceType(),
            modifyVo.getStatSourceType(),
            modifyVo.getStatHandlerCode(), modifyVo.getReferencedScoringMetricId(),
            modifyVo.getDataType(), existing.getDomainId(), existing.getId());

        // 第一步：来源配置变化会使当前指标和全部下游公式指标失效。
        boolean verificationInvalidated = isVerificationInvalidated(existing, modifyVo);
        boolean lifecycleInvalidated = existing.isActive() && "0".equals(modifyVo.getState());
        List<TechRiskMetric> invalidatedMetrics = Collections.emptyList();
        if (verificationInvalidated || lifecycleInvalidated) {
            invalidatedMetrics = metricDependencyService.resolveInvalidatedMetrics(
                existing.getDomainId(), existing);
            List<TechRiskMetricImpactVo> impacts = queryActiveModelImpacts(
                existing, invalidatedMetrics);
            // 第二步：未确认时只返回影响清单，事务内不执行任何写入。
            if (!impacts.isEmpty() && !modifyVo.isForced()) {
                return TechRiskMetricMutationResultVo.confirmation(impacts);
            }
        }

        // 第三步：完成目标指标修改，并将受来源变化影响的指标统一转为待验证。
        modifyVo.setDomainId(existing.getDomainId());
        existing.updateFrom(modifyVo, currentUserNo());
        if (verificationInvalidated || lifecycleInvalidated) {
            existing.markPending(currentUserNo());
            markPending(invalidatedMetrics);
        }
        Assert.isTrue(techRiskMetricDao.update(existing) == 1, "指标已被其他用户修改，请刷新后重试");
        updateInvalidatedMetrics(invalidatedMetrics);
        return TechRiskMetricMutationResultVo.changed();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TechRiskMetricMutationResultVo remove(TechRiskMetricDelVo delVo) {
        TechRiskMetric existing = techRiskMetricDao.selectById(delVo.getId());
        Assert.notNull(existing, "指标不存在");
        lockDomain(existing.getDomainId());
        existing = techRiskMetricDao.selectById(delVo.getId());
        Assert.notNull(existing, "指标不存在");

        // 第一步：作废目标指标时，同步计算全部下游公式指标和激活模型影响。
        List<TechRiskMetric> invalidatedMetrics = metricDependencyService
            .resolveInvalidatedMetrics(existing.getDomainId(), existing);
        List<TechRiskMetricImpactVo> impacts = queryActiveModelImpacts(existing,
            invalidatedMetrics);
        if (!impacts.isEmpty() && !delVo.isForced()) {
            return TechRiskMetricMutationResultVo.confirmation(impacts);
        }

        // 第二步：客户确认后原子作废目标指标，并级联将下游公式指标置为待验证。
        existing.setRevision(delVo.getRevision());
        existing.markPending(currentUserNo());
        existing.markDeleted(currentUserNo());
        markPending(invalidatedMetrics);
        Assert.isTrue(techRiskMetricDao.deactivate(existing) == 1,
            "指标已被其他用户修改，请刷新后重试");
        updateInvalidatedMetrics(invalidatedMetrics);
        return TechRiskMetricMutationResultVo.changed();
    }

    /** 恢复作废指标并保留待验证保护，避免未经验证的指标直接进入模型。 */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public TechRiskMetricMutationResultVo restore(TechRiskMetricDelVo delVo) {
        TechRiskMetric existing = techRiskMetricDao.selectById(delVo.getId());
        Assert.notNull(existing, "指标不存在");
        Assert.isTrue(!existing.isActive(), "指标当前未作废，无需恢复");
        lockDomain(existing.getDomainId());
        existing = techRiskMetricDao.selectById(delVo.getId());
        Assert.notNull(existing, "指标不存在");
        Assert.isTrue(!existing.isActive(), "指标当前未作废，无需恢复");
        existing.setRevision(delVo.getRevision());
        existing.restore(currentUserNo());
        Assert.isTrue(techRiskMetricDao.reactivate(existing) == 1,
            "指标已被其他用户修改，请刷新后重试");
        return TechRiskMetricMutationResultVo.changed();
    }

    /** 判断修改内容是否改变真实取数或公式计算定义。 */
    private boolean isVerificationInvalidated(TechRiskMetric existing,
        TechRiskMetricModifyVo modifyVo) {
        return !Objects.equals(existing.getMetricCode(), modifyVo.getMetricCode())
            || !Objects.equals(existing.getDataType(), modifyVo.getDataType())
            || !Objects.equals(existing.getSourceType(), modifyVo.getSourceType())
            || !Objects.equals(existing.getMetricUsage(), modifyVo.getMetricUsage())
            || !Objects.equals(existing.getHandlerCode(), modifyVo.getHandlerCode())
            || !Objects.equals(existing.getStatHandlerCode(), modifyVo.getStatHandlerCode())
            || !Objects.equals(existing.getStatSourceType(), modifyVo.getStatSourceType())
            || !Objects.equals(existing.getReferencedScoringMetricId(),
                modifyVo.getReferencedScoringMetricId())
            || !Objects.equals(existing.getFormulaContent(), modifyVo.getFormulaContent());
    }

    /** 查询目标指标及其下游公式指标在激活模型版本中的引用。 */
    private List<TechRiskMetricImpactVo> queryActiveModelImpacts(TechRiskMetric target,
        List<TechRiskMetric> invalidatedMetrics) {
        List<String> metricIds = new ArrayList<>();
        metricIds.add(target.getId());
        invalidatedMetrics.stream().map(TechRiskMetric::getId).forEach(metricIds::add);
        return modelVersionDao.selectActiveMetricImpacts(metricIds);
    }

    /** 在内存中将全部下游公式指标标记为待验证。 */
    private void markPending(List<TechRiskMetric> invalidatedMetrics) {
        String userNo = currentUserNo();
        invalidatedMetrics.forEach(metric -> metric.markPending(userNo));
    }

    /** 使用乐观锁批量持久化下游公式指标的待验证状态。 */
    private void updateInvalidatedMetrics(List<TechRiskMetric> invalidatedMetrics) {
        if (invalidatedMetrics.isEmpty()) {
            return;
        }
        Assert.isTrue(techRiskMetricDao.updateVerifyStatuses(invalidatedMetrics)
                == invalidatedMetrics.size(),
            "依赖指标已被其他用户修改，请刷新后重试");
    }

    /** 锁定领域主档，防止模型激活与指标失效交叉通过旧状态检查。 */
    private void lockDomain(String domainId) {
        // 第一步：同值更新获取行锁，不依据影响行数判断领域是否存在。
        techRiskDomainDao.lockById(domainId);
        // 第二步：在当前事务内确认领域存在，行锁持续保护后续指标变更。
        Assert.notNull(techRiskDomainDao.selectById(domainId), "所属领域不存在");
    }

    @Override
    public void validateFormula(TechRiskMetricFormulaValidateVo validateVo) {
        assertActiveDomain(validateVo.getDomainId());
        validateFormulaContent(validateVo.getDomainId(), validateVo.getMetricCode(),
            validateVo.getFormulaContent(), null, validateVo.getMetricUsage());
    }

    /**
     * 校验领域引用和变量类型后执行公式试算。
     *
     * @param testVo 公式及测试变量
     * @return 公式执行结果
     */
    @Override
    public TechRiskMetricFormulaTestResultVo testFormula(TechRiskMetricFormulaTestVo testVo) {
        // 第一步：确认领域有效，并复用公式规则校验引用范围和循环依赖。
        assertActiveDomain(testVo.getDomainId());
        List<TechRiskMetric> availableMetrics = techRiskMetricDao
            .selectActiveByDomain(testVo.getDomainId()).stream()
            .filter(metric -> testVo.getMetricUsage() == null
                ? isScoreMetric(metric)
                : Objects.equals(metric.getMetricUsage(), testVo.getMetricUsage()))
            .collect(Collectors.toList());
        TechRiskMetricFormulaRules.validate(testVo.getFormulaContent(), testVo.getMetricCode(),
            availableMetrics);

        // 第二步：校验请求变量与公式引用完全一致，且类型与指标定义一致。
        Map<String, TechRiskMetric> metricIndex = new HashMap<>();
        for (TechRiskMetric metric : availableMetrics) {
            metricIndex.put(metric.getMetricCode().toUpperCase(Locale.ROOT), metric);
        }
        List<String> references = TechRiskMetricFormulaRules.extractReferences(
            testVo.getFormulaContent(), metricIndex.keySet());
        Set<String> submittedCodes = new HashSet<>();
        List<TechRiskMetricFormulaEvaluator.VariableValue> variables = new ArrayList<>();
        for (TechRiskMetricFormulaVariableVo variable : testVo.getVariables()) {
            String code = variable.getMetricCode().toUpperCase(Locale.ROOT);
            Assert.isTrue(submittedCodes.add(code), "试算变量编码重复：" + code);
            TechRiskMetric metric = metricIndex.get(code);
            Assert.notNull(metric, "试算变量不是当前领域有效指标：" + code);
            Assert.isTrue(variable.getDataType().equalsIgnoreCase(metric.getDataType()),
                "试算变量类型与指标定义不一致：" + code);
            variables.add(toVariableValue(variable));
        }
        Assert.isTrue(submittedCodes.equals(new HashSet<>(references)),
            "试算变量必须与公式引用指标完全一致");

        // 第三步：调用公共受限执行器并转换为接口出参。
        TechRiskMetricFormulaEvaluator.EvaluationResult result =
            TechRiskMetricFormulaEvaluator.evaluate(testVo.getFormulaContent(), variables);
        return TechRiskMetricFormulaTestResultVo.from(result,
            buildSubstitution(testVo.getFormulaContent(), variables));
    }

    /** {@inheritDoc} */
    @Override
    public TechRiskMetricDataTestResultVo testData(TechRiskMetricDataTestVo testVo) {
        TechRiskRunSwitch.check(runEnabled);
        return metricDataTestService.testData(testVo);
    }

    /** {@inheritDoc} */
    @Override
    public TechRiskMetricBatchDataTestResultVo testDataBatch(
        TechRiskMetricBatchDataTestVo testVo) {
        TechRiskRunSwitch.check(runEnabled);
        return metricDataTestService.testDataBatch(testVo);
    }

    /** 将强类型入参转换为执行器变量。 */
    private TechRiskMetricFormulaEvaluator.VariableValue toVariableValue(
        TechRiskMetricFormulaVariableVo variable) {
        if ("NUMBER".equalsIgnoreCase(variable.getDataType())) {
            Assert.notNull(variable.getNumberValue(), "数值试算值不能为空：" + variable.getMetricCode());
            Assert.isTrue(variable.getStringValue() == null && variable.getBooleanValue() == null,
                "数值试算变量只能填写数值字段：" + variable.getMetricCode());
            return TechRiskMetricFormulaEvaluator.VariableValue.number(variable.getMetricCode(),
                variable.getNumberValue());
        }
        if ("STRING".equalsIgnoreCase(variable.getDataType())) {
            Assert.notNull(variable.getStringValue(), "字符串试算值不能为空：" + variable.getMetricCode());
            Assert.isTrue(variable.getNumberValue() == null && variable.getBooleanValue() == null,
                "字符串试算变量只能填写字符串字段：" + variable.getMetricCode());
            return TechRiskMetricFormulaEvaluator.VariableValue.string(variable.getMetricCode(),
                variable.getStringValue());
        }
        Assert.notNull(variable.getBooleanValue(), "布尔试算值不能为空：" + variable.getMetricCode());
        Assert.isTrue(variable.getNumberValue() == null && variable.getStringValue() == null,
            "布尔试算变量只能填写布尔字段：" + variable.getMetricCode());
        return TechRiskMetricFormulaEvaluator.VariableValue.bool(variable.getMetricCode(),
            variable.getBooleanValue());
    }

    /** 构造不包含变量原始值的安全代入过程。 */
    private String buildSubstitution(String formulaContent,
        List<TechRiskMetricFormulaEvaluator.VariableValue> variables) {
        StringBuilder substitution = new StringBuilder(formulaContent);
        for (TechRiskMetricFormulaEvaluator.VariableValue variable : variables) {
            substitution.append(" ").append(variable.getMetricCode()).append("=已提供");
        }
        return substitution.toString();
    }

    private void assertActiveDomain(String domainId) {
        TechRiskDomainVo domain = domainService.queryById(domainId);
        Assert.isTrue(domain.isActive(), "所属领域已停用");
    }

    private void assertActiveMetricType(String domainId, String typeId, Integer metricUsage) {
        TechRiskMetricTypeVo metricType = metricTypeService.queryById(typeId);
        Assert.isTrue(metricType.isActive(), "指标类型已停用");
        Assert.isTrue(domainId.equals(metricType.getDomainId()), "指标类型必须属于所属领域");
        Assert.isTrue(metricUsage.equals(metricType.getTypeUsage()),
            "指标用途必须与指标分类用途一致");
    }

    private void validateFormulaContent(String domainId, String metricCode,
        String formulaContent) {
        validateFormulaContent(domainId, metricCode, formulaContent, null, TechRiskMetricUsage.SCORE);
    }

    private void validateFormulaContent(String domainId, String metricCode,
        String formulaContent, String excludedMetricId, Integer metricUsage) {
        List<TechRiskMetric> availableMetrics = techRiskMetricDao.selectActiveByDomain(domainId)
            .stream()
            .filter(metric -> metricUsage == null
                ? isScoreMetric(metric)
                : Objects.equals(metric.getMetricUsage(), metricUsage))
            .collect(Collectors.toList());
        if (excludedMetricId != null) {
            availableMetrics = availableMetrics.stream()
                .filter(metric -> metric == null || !excludedMetricId.equals(metric.getId()))
                .collect(Collectors.toList());
        }
        TechRiskMetricFormulaRules.validate(formulaContent, metricCode, availableMetrics);
    }

    /**
     * 校验固定指标选择的是系统当前已注册的处理 Bean。
     *
     * @param handlerCode Spring Bean Code
     */
    private void validateHandler(String handlerCode, String domainId) {
        TechRiskMetricHandler handler = metricHandlers.get(handlerCode);
        Assert.notNull(handler, "未注册的指标处理类：" + handlerCode);
        TechRiskDomainVo domain = domainService.queryById(domainId);
        Assert.isTrue(supportsDomain(handler, domain.getDomainCode()),
            "指标处理类不支持当前领域：" + handlerCode);
    }

    /**
     * 校验统计用途选择的是系统当前已注册且支持所属领域的处理 Bean。
     *
     * @param metricUsage 指标用途
     * @param statHandlerCode 统计处理器 Bean Code
     * @param domainId 所属领域主键
     */
    private void validateStatSourceConfiguration(Integer metricUsage, String sourceType,
        String statSourceType,
        String statHandlerCode, String referencedMetricId, String dataType, String domainId,
        String currentMetricId) {
        // 第一步：未参与统计时不校验，领域对象会负责清理历史配置。
        if (metricUsage == null || !TechRiskMetricUsage.supportsStat(metricUsage)) {
            return;
        }
        if ("FORMULA".equals(sourceType)) {
            return;
        }
        if ("SCORING_METRIC_REFERENCE".equals(statSourceType)) {
            Assert.hasText(referencedMetricId, "参与统计时必须选择引用的评分指标");
            Assert.isTrue("NUMBER".equals(dataType), "引用评分指标的统计指标必须为数值类型");
            Assert.isTrue(!Objects.equals(currentMetricId, referencedMetricId), "统计指标不能引用自身");
            TechRiskMetric referenced = techRiskMetricDao.selectById(referencedMetricId);
            Assert.notNull(referenced, "引用的评分指标不存在");
            Assert.isTrue(referenced.isActive(), "引用的评分指标已作废");
            Assert.isTrue(referenced.isVerified(), "引用的评分指标未通过数据获取测试");
            Assert.isTrue(Objects.equals(domainId, referenced.getDomainId()),
                "引用的评分指标必须属于同一领域");
            Assert.isTrue(TechRiskMetricUsage.supportsScore(referenced.getMetricUsage()),
                "引用指标不支持评分取值");
            Assert.isTrue("FIXED".equals(referenced.getSourceType()),
                "统计指标只能引用固定评分指标");
            Assert.isTrue(Objects.equals(dataType, referenced.getDataType()),
                "引用评分指标的数据类型不一致");
            return;
        }
        Assert.isTrue(statSourceType == null || "STAT_HANDLER".equals(statSourceType),
            "统计取值来源不合法");
        Assert.hasText(statHandlerCode, "参与统计时必须选择统计处理类");

        // 第二步：拒绝未注册或不支持所属领域的统计处理器。
        TechRiskStatMetricHandler handler = statMetricHandlers.get(statHandlerCode);
        Assert.notNull(handler, "未注册的统计指标处理类：" + statHandlerCode);
        TechRiskDomainVo domain = domainService.queryById(domainId);
        Assert.isTrue(supportsStatDomain(handler, domain.getDomainCode()),
            "统计指标处理类不支持当前领域：" + statHandlerCode);
    }

    /** 拒绝评分与统计并存的历史位掩码，保证新写入指标只有一个用途。 */
    private void validateSingleMetricUsage(Integer metricUsage) {
        Assert.isTrue(TechRiskMetricUsage.isSingleUsage(metricUsage),
            "指标用途只能是评分或统计");
    }

    /** 运算指标只能引用评分指标，统计指标必须通过独立统计配置获取。 */
    private boolean isScoreMetric(TechRiskMetric metric) {
        return metric != null && (metric.getMetricUsage() == null
            || TechRiskMetricUsage.supportsScore(metric.getMetricUsage()));
    }

    /** 判断采集器是否支持指定领域编码。 */
    private boolean supportsDomain(TechRiskMetricHandler handler, String domainCode) {
        if (handler.getSupportedDomainCodes() == null || domainCode == null) {
            return false;
        }
        return handler.getSupportedDomainCodes().stream()
            .filter(java.util.Objects::nonNull)
            .anyMatch(code -> code.equalsIgnoreCase(domainCode));
    }

    /**
     * 判断统计处理器是否支持指定领域编码。
     *
     * @param handler 统计处理器
     * @param domainCode 领域编码
     * @return true 表示处理器支持当前领域
     */
    private boolean supportsStatDomain(TechRiskStatMetricHandler handler, String domainCode) {
        if (handler.getSupportedDomainCodes() == null || domainCode == null) {
            return false;
        }
        return handler.getSupportedDomainCodes().stream()
            .filter(Objects::nonNull)
            .anyMatch(code -> code.equalsIgnoreCase(domainCode));
    }

    private String currentUserNo() {
        try {
            return AuthContextHolder.getPrincipal() == null ? "SYSTEM"
                : AuthContextHolder.getPrincipal().getUserNo();
        } catch (RuntimeException exception) {
            return "SYSTEM";
        }
    }
}
