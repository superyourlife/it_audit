/*
 * <p>文件名称: TechRiskTimeStrategyServiceImpl.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskTimeStrategyDao;
import com.szkingdom.audit.module.techrisk.handler.time.TechRiskTimeStrategyHandler;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskTimeStrategy;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskTimeStrategyRules;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskTimeStrategyAddVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskTimeStrategyDelVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskTimeStrategyModifyVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskTimeStrategyQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskDomainVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeStrategyHandlerVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeStrategyVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskDomainService;
import com.szkingdom.audit.module.techrisk.service.TechRiskTimeStrategyService;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import com.szkingdom.koca.idgenerator.IdGenerator;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import jakarta.annotation.Resource;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service("techRiskTimeStrategyService")
public class TechRiskTimeStrategyServiceImpl implements TechRiskTimeStrategyService {

    @Resource
    private TechRiskTimeStrategyDao strategyDao;

    @Resource
    private TechRiskDomainService domainService;

    @Resource
    private IdGenerator idGenerator;

    @Autowired
    private Map<String, TechRiskTimeStrategyHandler> timeStrategyHandlers;

    @Override
    public List<TechRiskTimeStrategyVo> query(TechRiskTimeStrategyQueryVo queryVo) {
        TechRiskTimeStrategyQueryVo effectiveQuery = queryVo == null
            ? new TechRiskTimeStrategyQueryVo() : queryVo;
        return strategyDao.selectByQuery(effectiveQuery);
    }

    @Override
    public TechRiskTimeStrategyVo queryById(String id) {
        TechRiskTimeStrategy strategy = requireStrategy(id);
        TechRiskTimeStrategyVo vo = new TechRiskTimeStrategyVo();
        BeanUtils.copyProperties(strategy, vo);
        TechRiskDomainVo domain = domainService.queryById(strategy.getDomainId());
        vo.setIsDefault(strategy.getId().equals(domain.getDefaultTimeStrategyId()));
        return vo;
    }

    /** {@inheritDoc} */
    @Override
    public List<TechRiskTimeStrategyHandlerVo> queryHandlers() {
        // 所有实现都是全局时间计算 Bean，直接完整返回，不读取或过滤领域。
        return timeStrategyHandlers.entrySet().stream()
            .sorted(Comparator
                .comparingInt((Map.Entry<String, TechRiskTimeStrategyHandler> entry) ->
                    entry.getValue().getSortNo())
                .thenComparing(Map.Entry::getKey))
            .map(entry -> TechRiskTimeStrategyHandlerVo.from(entry.getKey(),
                entry.getValue().getDisplayName(), entry.getValue().getClass().getName(),
                entry.getValue().getSortNo()))
            .collect(Collectors.toList());
    }

    /** {@inheritDoc} */
    @Override
    public TechRiskTimeRangeVo calculate(String handlerCode, LocalDateTime executionTime) {
        // 第一步：只按全局 Spring Bean Code 定位处理器，不接收领域参数。
        TechRiskTimeStrategyHandler handler = timeStrategyHandlers.get(handlerCode);
        Assert.notNull(handler, "未注册的时间策略处理类：" + handlerCode);
        // 第二步：使用调用方明确传入的执行时间计算滚动区间。
        Assert.notNull(executionTime, "时间策略执行时间不能为空");
        // 第三步：由具体 Handler 决定时间结果，服务层不感知任何具体策略类型。
        return handler.calculate(executionTime);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String add(TechRiskTimeStrategyAddVo addVo) {
        validateDomain(addVo.getDomainId());
        validateRules(addVo);
        assertUniqueName(addVo.getDomainId(), addVo.getStrategyName(), null);
        TechRiskTimeStrategy strategy = TechRiskTimeStrategy.createFrom(addVo, currentUserNo(),
            idGenerator);
        Assert.isTrue(strategyDao.insert(strategy) == 1, "时间策略新增失败");
        return strategy.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void modify(TechRiskTimeStrategyModifyVo modifyVo) {
        TechRiskTimeStrategy strategy = requireStrategy(modifyVo.getId());
        Assert.isTrue(strategy.isActive(), "时间策略已停用，不允许修改");
        Assert.isTrue(strategy.getDomainId().equals(modifyVo.getDomainId()),
            "时间策略所属领域不允许修改");
        validateDomain(strategy.getDomainId());
        validateRules(modifyVo);
        assertUniqueName(strategy.getDomainId(), modifyVo.getStrategyName(), strategy.getId());
        strategy.updateFrom(modifyVo, currentUserNo());
        Assert.isTrue(strategyDao.update(strategy) == 1,
            "时间策略已被其他用户修改，请刷新后重试");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void setDefault(String id) {
        TechRiskTimeStrategy strategy = requireStrategy(id);
        Assert.isTrue(strategy.isActive(), "停用的时间策略不能设为默认策略");
        validateDomain(strategy.getDomainId());
        domainService.updateDefaultTimeStrategy(strategy.getDomainId(), strategy.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(TechRiskTimeStrategyDelVo delVo) {
        TechRiskTimeStrategy strategy = requireStrategy(delVo.getId());
        TechRiskDomainVo domain = domainService.queryById(strategy.getDomainId());
        Assert.isTrue(!strategy.getId().equals(domain.getDefaultTimeStrategyId()),
            "默认时间策略不允许删除");
        strategy.setRevision(delVo.getRevision());
        strategy.markDeleted(currentUserNo());
        Assert.isTrue(strategyDao.deactivate(strategy) == 1,
            "时间策略已被其他用户修改，请刷新后重试");
    }

    private void validateRules(TechRiskTimeStrategyAddVo addVo) {
        TechRiskTimeStrategyRules.validate(addVo.getStrategyType(), addVo.getFixedMode(),
            addVo.getStartTime(), addVo.getEndTime(), addVo.getTimePoint(),
            addVo.getHandlerCode());
        if ("DYNAMIC".equals(addVo.getStrategyType())) {
            validateHandler(addVo.getHandlerCode());
        }
    }

    /**
     * 确认客户端提交的是系统当前已注册的全局时间策略 Bean。
     *
     * @param handlerCode Spring Bean Code
     */
    private void validateHandler(String handlerCode) {
        Assert.isTrue(timeStrategyHandlers.containsKey(handlerCode),
            "未注册的时间策略处理类：" + handlerCode);
    }

    private TechRiskTimeStrategy requireStrategy(String id) {
        TechRiskTimeStrategy strategy = strategyDao.selectById(id);
        Assert.notNull(strategy, "时间策略不存在");
        return strategy;
    }

    private void validateDomain(String domainId) {
        TechRiskDomainVo domain = domainService.queryById(domainId);
        Assert.isTrue(domain.isActive(), "所属领域已停用");
    }

    private void assertUniqueName(String domainId, String strategyName, String currentId) {
        TechRiskTimeStrategy duplicate = strategyDao.selectByDomainAndName(domainId, strategyName);
        Assert.isTrue(duplicate == null || duplicate.getId().equals(currentId),
            "时间策略名称已存在");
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
