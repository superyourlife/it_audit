/*
 * <p>文件名称: TechRiskObjectCategoryDao.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.dao;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskObjectCategory;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskObjectCategoryQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskObjectCategoryVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TechRiskObjectCategoryDao {

    List<TechRiskObjectCategoryVo> selectByQuery(@Param("query") TechRiskObjectCategoryQueryVo query);

    TechRiskObjectCategory selectById(@Param("id") String id);

    List<TechRiskObjectCategory> selectByDomain(@Param("domainId") String domainId);

    TechRiskObjectCategory selectByDomainAndCode(@Param("domainId") String domainId,
        @Param("categoryCode") String categoryCode);

    List<String> selectCodesByPrefix(@Param("domainId") String domainId,
        @Param("codePrefix") String codePrefix);

    int insert(@Param("entity") TechRiskObjectCategory entity);

    int insertBatch(List<TechRiskObjectCategory> list);

    int update(@Param("entity") TechRiskObjectCategory entity);

    int updateBatch(List<TechRiskObjectCategory> list);

    int deactivate(@Param("entity") TechRiskObjectCategory entity);

    int countObjects(@Param("categoryId") String categoryId);

    int countChildren(@Param("categoryId") String categoryId);
}
