/*
 * <p>文件名称: TechRiskSummaryStrategyServiceImpl.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskSummaryStrategyDao;
import com.szkingdom.audit.module.techrisk.handler.summary.TechRiskSummaryStrategyHandler;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryStrategy;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskSummaryStrategyAddVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskSummaryStrategyDelVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskSummaryStrategyModifyVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskSummaryStrategyQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskDomainVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskSummaryStrategyHandlerVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskSummaryStrategyVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskDomainService;
import com.szkingdom.audit.module.techrisk.service.TechRiskSummaryStrategyService;
import com.szkingdom.koca.admin.tenant.holder.TenantIdHolder;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import com.szkingdom.koca.idgenerator.IdGenerator;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/** 汇总策略配置和服务器快照解析服务实现。 */
@Service("techRiskSummaryStrategyService")
public class TechRiskSummaryStrategyServiceImpl implements TechRiskSummaryStrategyService {

    @Resource
    private TechRiskSummaryStrategyDao strategyDao;

    @Resource
    private TechRiskDomainService domainService;

    @Resource
    private IdGenerator idGenerator;

    @Autowired(required = false)
    private Map<String, TechRiskSummaryStrategyHandler> summaryStrategyHandlers =
        Collections.emptyMap();

    /** {@inheritDoc} */
    @Override
    public List<TechRiskSummaryStrategyVo> query(TechRiskSummaryStrategyQueryVo queryVo) {
        // 使用可信租户执行条件查询；空条件表示查询租户内全部策略。
        TechRiskSummaryStrategyQueryVo effectiveQuery = queryVo == null
            ? new TechRiskSummaryStrategyQueryVo() : queryVo;
        return strategyDao.selectByQuery(currentTenantId(), effectiveQuery);
    }

    /** {@inheritDoc} */
    @Override
    public TechRiskSummaryStrategyVo queryById(String id) {
        // 主键查询同样强制使用可信租户隔离。
        return requireStrategy(currentTenantId(), id);
    }

    /** {@inheritDoc} */
    @Override
    public List<TechRiskSummaryStrategyHandlerVo> queryHandlers() {
        // 按Handler声明顺序和Bean名称稳定返回，供配置页面选择。
        return summaryStrategyHandlers.entrySet().stream()
            .sorted(Comparator
                .comparingInt((Map.Entry<String, TechRiskSummaryStrategyHandler> entry) ->
                    entry.getValue().getSortNo())
                .thenComparing(Map.Entry::getKey))
            .map(entry -> TechRiskSummaryStrategyHandlerVo.from(entry.getKey(),
                entry.getValue().getDisplayName(), entry.getValue().getClass().getName(),
                entry.getValue().getSortNo()))
            .collect(Collectors.toList());
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String add(TechRiskSummaryStrategyAddVo addVo) {
        // 第一步：校验Handler、可选领域及租户内名称唯一性。
        Assert.notNull(addVo, "汇总策略新增参数不能为空");
        String domainId = normalizeDomainId(addVo.getDomainId());
        validateHandler(addVo.getHandlerCode());
        validateDomain(domainId);
        String tenantId = currentTenantId();
        assertUniqueName(tenantId, domainId, addVo.getStrategyName(), null);
        // 第二步：使用服务端主键及可信上下文构建并持久化主档。
        TechRiskSummaryStrategyVo strategy = TechRiskSummaryStrategyVo.createFrom(
            idGenerator.getId("TECH_RISK_SUMMARY_STRATEGY"), tenantId,
            currentUserNo(), addVo);
        Assert.isTrue(strategyDao.insert(strategy) == 1, "汇总策略新增失败");
        return strategy.getId();
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void modify(TechRiskSummaryStrategyModifyVo modifyVo) {
        // 第一步：按可信租户读取现状并禁止改变通用/领域专属归属。
        Assert.notNull(modifyVo, "汇总策略修改参数不能为空");
        String tenantId = currentTenantId();
        TechRiskSummaryStrategyVo strategy = requireStrategy(tenantId, modifyVo.getId());
        Assert.isTrue(strategy.isActive(), "汇总策略已停用，不允许修改");
        Assert.isTrue(Objects.equals(strategy.getDomainId(),
            normalizeDomainId(modifyVo.getDomainId())), "汇总策略所属领域不允许修改");
        // 第二步：重新校验受保护资源和名称唯一性。
        validateHandler(modifyVo.getHandlerCode());
        validateDomain(strategy.getDomainId());
        assertUniqueName(tenantId, strategy.getDomainId(), modifyVo.getStrategyName(),
            strategy.getId());
        // 第三步：由强类型对象应用变更并按乐观锁持久化。
        strategy.updateFrom(modifyVo, currentUserNo());
        Assert.isTrue(strategyDao.update(strategy) == 1,
            "汇总策略已被其他用户修改，请刷新后重试");
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(TechRiskSummaryStrategyDelVo delVo) {
        // 第一步：确认当前租户内策略存在且仍启用。
        Assert.notNull(delVo, "汇总策略停用参数不能为空");
        TechRiskSummaryStrategyVo strategy = requireStrategy(currentTenantId(), delVo.getId());
        Assert.isTrue(strategy.isActive(), "汇总策略已停用");
        // 第二步：保留历史主档并按乐观锁切换为停用状态。
        strategy.markDeleted(delVo.getRevision(), currentUserNo());
        Assert.isTrue(strategyDao.deactivate(strategy) == 1,
            "汇总策略已被其他用户修改，请刷新后重试");
    }

    /** {@inheritDoc} */
    @Override
    public List<TechRiskSummaryStrategy> resolveEnabledSnapshots(List<String> strategyIds,
        String modelDomainId) {
        // 第一步：空列表直接返回；非空列表先校验主键和重复项，避免无效数据库访问。
        if (strategyIds == null || strategyIds.isEmpty()) {
            return Collections.emptyList();
        }
        Assert.hasText(modelDomainId, "模型领域主键不能为空");
        Set<String> uniqueIds = new HashSet<>();
        for (String strategyId : strategyIds) {
            Assert.hasText(strategyId, "汇总策略主键不能为空");
            Assert.isTrue(uniqueIds.add(strategyId), "模型汇总策略不能重复：" + strategyId);
        }
        // 第二步：一次批量查询当前租户主档并建立内存索引。
        List<TechRiskSummaryStrategyVo> records = strategyDao.selectByIds(
            currentTenantId(), strategyIds);
        Map<String, TechRiskSummaryStrategyVo> index = new HashMap<>();
        for (TechRiskSummaryStrategyVo record : records) {
            index.put(record.getId(), record);
        }
        // 第三步：严格按客户端ID顺序校验启用状态和领域兼容，并固化服务器字段。
        List<TechRiskSummaryStrategy> snapshots = new ArrayList<>(strategyIds.size());
        for (int indexNo = 0; indexNo < strategyIds.size(); indexNo++) {
            String strategyId = strategyIds.get(indexNo);
            TechRiskSummaryStrategyVo record = index.get(strategyId);
            Assert.notNull(record, "汇总策略不存在或无权访问：" + strategyId);
            Assert.isTrue(record.isActive(), "汇总策略已停用：" + record.getStrategyName());
            Assert.isTrue(record.getDomainId() == null
                || modelDomainId.equals(record.getDomainId()),
                "汇总策略不属于模型领域：" + record.getStrategyName());
            validateHandler(record.getHandlerCode());
            snapshots.add(record.toSnapshot(indexNo));
        }
        return Collections.unmodifiableList(snapshots);
    }

    /**
     * 按可信租户读取策略并确认存在。
     *
     * @param tenantId 可信租户编号
     * @param id 策略主键
     * @return 策略主档
     */
    private TechRiskSummaryStrategyVo requireStrategy(String tenantId, String id) {
        // 查询前拒绝空主键，查询后拒绝跨租户或不存在资源。
        Assert.hasText(id, "汇总策略主键不能为空");
        TechRiskSummaryStrategyVo strategy = strategyDao.selectById(tenantId, id);
        Assert.notNull(strategy, "汇总策略不存在或无权访问");
        return strategy;
    }

    /**
     * 校验可选领域存在且启用。
     *
     * @param domainId 领域主键，为空表示通用策略
     */
    private void validateDomain(String domainId) {
        // 通用策略不绑定领域；领域专属策略必须引用当前有效领域。
        if (domainId == null) {
            return;
        }
        TechRiskDomainVo domain = domainService.queryById(domainId);
        Assert.notNull(domain, "所属领域不存在");
        Assert.isTrue(domain.isActive(), "所属领域已停用");
    }

    /**
     * 校验Handler Code来自当前Spring注册表。
     *
     * @param handlerCode Handler Bean Code
     */
    private void validateHandler(String handlerCode) {
        // 客户端只能引用系统已注册的统一汇总Handler。
        Assert.hasText(handlerCode, "汇总策略Handler Bean Code不能为空");
        Assert.isTrue(summaryStrategyHandlers.containsKey(handlerCode),
            "未注册的汇总策略处理类：" + handlerCode);
    }

    /**
     * 校验租户和领域范围内名称唯一。
     *
     * @param tenantId 可信租户编号
     * @param domainId 领域主键，为空表示通用策略
     * @param strategyName 策略名称
     * @param currentId 当前修改记录主键，新增时为空
     */
    private void assertUniqueName(String tenantId, String domainId, String strategyName,
        String currentId) {
        // 使用标准化领域值查询，避免null和空串形成两个通用范围。
        TechRiskSummaryStrategyVo duplicate = strategyDao.selectByScopeAndName(
            tenantId, domainId, strategyName.trim());
        Assert.isTrue(duplicate == null || duplicate.getId().equals(currentId),
            "汇总策略名称已存在");
    }

    /**
     * 获取可信租户编号。
     *
     * @return 当前租户编号
     */
    private String currentTenantId() {
        // 非租户模式下沿用现有模块约定，以空值匹配租户字段为NULL的数据。
        String tenantId = TenantIdHolder.getTenantId();
        return tenantId;
    }

    /**
     * 获取可信用户编号。
     *
     * @return 当前用户编号
     */
    private String currentUserNo() {
        // 用户只从认证上下文读取，未登录时明确失败。
        TrustedPrincipal principal = AuthContextHolder.getPrincipal();
        Assert.notNull(principal, "当前登录用户不存在");
        Assert.hasText(principal.getUserNo(), "当前登录用户编号不存在");
        return principal.getUserNo();
    }

    /**
     * 标准化通用策略领域标识。
     *
     * @param domainId 原领域主键
     * @return 标准化领域主键
     */
    private String normalizeDomainId(String domainId) {
        // 通用策略统一使用null，领域专属策略去除首尾空格。
        return domainId == null || domainId.trim().isEmpty() ? null : domainId.trim();
    }
}
