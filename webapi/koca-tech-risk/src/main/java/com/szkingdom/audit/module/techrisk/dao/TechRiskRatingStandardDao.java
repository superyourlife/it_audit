/*
 * <p>文件名称: TechRiskRatingStandardDao.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.dao;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskRatingStandard;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRatingStandardQueryVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TechRiskRatingStandardDao {

    List<TechRiskRatingStandard> selectByQuery(
        @Param("query") TechRiskRatingStandardQueryVo query);

    TechRiskRatingStandard selectById(@Param("id") String id);

    TechRiskRatingStandard selectByDomainAndName(@Param("domainId") String domainId,
        @Param("standardName") String standardName);

    int insert(@Param("entity") TechRiskRatingStandard entity);

    int update(@Param("entity") TechRiskRatingStandard entity);

    int deactivate(@Param("entity") TechRiskRatingStandard entity);
}
