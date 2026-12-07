/*
 * <p>文件名称: TechRiskSummaryStrategyDao.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.dao;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskSummaryStrategyQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskSummaryStrategyVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 汇总策略主档数据访问接口。 */
public interface TechRiskSummaryStrategyDao {

    /**
     * 按可信租户和查询条件查询策略。
     *
     * @param tenantId 可信租户编号
     * @param query 查询条件
     * @return 策略主档列表
     */
    List<TechRiskSummaryStrategyVo> selectByQuery(@Param("tenantId") String tenantId,
        @Param("query") TechRiskSummaryStrategyQueryVo query);

    /**
     * 按可信租户和主键查询策略。
     *
     * @param tenantId 可信租户编号
     * @param id 策略主键
     * @return 策略主档，不存在时返回null
     */
    TechRiskSummaryStrategyVo selectById(@Param("tenantId") String tenantId,
        @Param("id") String id);

    /**
     * 一次性按可信租户和主键列表查询策略。
     *
     * @param tenantId 可信租户编号
     * @param ids 策略主键列表
     * @return 策略主档列表
     */
    List<TechRiskSummaryStrategyVo> selectByIds(@Param("tenantId") String tenantId,
        @Param("ids") List<String> ids);

    /**
     * 查询租户内相同领域范围和名称的策略。
     *
     * @param tenantId 可信租户编号
     * @param domainId 领域主键，为空表示通用策略
     * @param strategyName 策略名称
     * @return 重名策略，不存在时返回null
     */
    TechRiskSummaryStrategyVo selectByScopeAndName(@Param("tenantId") String tenantId,
        @Param("domainId") String domainId, @Param("strategyName") String strategyName);

    /**
     * 新增策略主档。
     *
     * @param entity 待新增策略
     * @return 影响行数
     */
    int insert(@Param("entity") TechRiskSummaryStrategyVo entity);

    /**
     * 按乐观锁更新策略主档。
     *
     * @param entity 待更新策略
     * @return 影响行数
     */
    int update(@Param("entity") TechRiskSummaryStrategyVo entity);

    /**
     * 按乐观锁停用策略主档。
     *
     * @param entity 待停用策略
     * @return 影响行数
     */
    int deactivate(@Param("entity") TechRiskSummaryStrategyVo entity);
}
