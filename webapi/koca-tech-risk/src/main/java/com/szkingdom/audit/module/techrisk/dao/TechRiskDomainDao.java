/*
 * <p>文件名称: TechRiskDomainDao.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.dao;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskDomain;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskDomainQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskDomainVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TechRiskDomainDao {

    List<TechRiskDomainVo> selectByQuery(@Param("query") TechRiskDomainQueryVo query);

    TechRiskDomain selectById(@Param("id") String id);

    /**
     * 通过同值更新锁定领域主档，锁随当前业务事务提交或回滚释放。
     *
     * @param id 领域主键
     * @return 驱动报告的影响行数，同值更新可能返回零，不得用于判断领域是否存在
     */
    int lockById(@Param("id") String id);

    TechRiskDomain selectByCode(@Param("domainCode") String domainCode);

    int insert(@Param("entity") TechRiskDomain entity);

    int update(@Param("entity") TechRiskDomain entity);

    int delete(@Param("id") String id, @Param("revision") Integer revision);

    int countRelated(@Param("domainId") String domainId);
}
