/*
 * <p>文件名称: TechRiskSummaryStrategyService.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryStrategy;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskSummaryStrategyAddVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskSummaryStrategyDelVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskSummaryStrategyModifyVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskSummaryStrategyQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskSummaryStrategyHandlerVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskSummaryStrategyVo;

import java.util.List;

/** 汇总策略配置和服务器快照解析服务。 */
public interface TechRiskSummaryStrategyService {

    /**
     * 查询当前租户可见的汇总策略。
     *
     * @param queryVo 查询条件
     * @return 策略列表
     */
    List<TechRiskSummaryStrategyVo> query(TechRiskSummaryStrategyQueryVo queryVo);

    /**
     * 按主键查询当前租户策略。
     *
     * @param id 策略主键
     * @return 策略主档
     */
    TechRiskSummaryStrategyVo queryById(String id);

    /**
     * 查询全局注册的汇总策略Handler。
     *
     * @return Handler列表
     */
    List<TechRiskSummaryStrategyHandlerVo> queryHandlers();

    /**
     * 新增汇总策略。
     *
     * @param addVo 新增入参
     * @return 新增策略主键
     */
    String add(TechRiskSummaryStrategyAddVo addVo);

    /**
     * 修改汇总策略。
     *
     * @param modifyVo 修改入参
     */
    void modify(TechRiskSummaryStrategyModifyVo modifyVo);

    /**
     * 停用汇总策略。
     *
     * @param delVo 停用入参
     */
    void remove(TechRiskSummaryStrategyDelVo delVo);

    /**
     * 按客户端提交顺序解析启用策略并形成服务端可信快照。
     *
     * @param strategyIds 有序策略主键
     * @param modelDomainId 模型领域主键
     * @return 有序不可变策略快照
     */
    List<TechRiskSummaryStrategy> resolveEnabledSnapshots(List<String> strategyIds,
        String modelDomainId);
}
