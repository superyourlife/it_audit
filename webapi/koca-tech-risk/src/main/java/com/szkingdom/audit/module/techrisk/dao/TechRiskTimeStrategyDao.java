/*
 * <p>文件名称: TechRiskTimeStrategyDao.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.dao;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskTimeStrategy;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskTimeStrategyQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeStrategyVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TechRiskTimeStrategyDao {

    List<TechRiskTimeStrategyVo> selectByQuery(
        @Param("query") TechRiskTimeStrategyQueryVo query);

    TechRiskTimeStrategy selectById(@Param("id") String id);

    TechRiskTimeStrategy selectByDomainAndName(@Param("domainId") String domainId,
        @Param("strategyName") String strategyName);

    int insert(@Param("entity") TechRiskTimeStrategy entity);

    int update(@Param("entity") TechRiskTimeStrategy entity);

    int deactivate(@Param("entity") TechRiskTimeStrategy entity);
}
