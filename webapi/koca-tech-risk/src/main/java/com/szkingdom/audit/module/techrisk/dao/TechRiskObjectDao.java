/*
 * <p>文件名称: TechRiskObjectDao.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.dao;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskObjectPageQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskObjectQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskObjectVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TechRiskObjectDao {

    List<TechRiskObjectVo> selectByQuery(@Param("query") TechRiskObjectQueryVo query);

    List<TechRiskObjectVo> selectPageByQuery(TechRiskObjectPageQueryVo query);

    TechRiskObject selectById(@Param("id") String id);

    List<TechRiskObject> selectByIds(@Param("ids") List<String> ids);

    TechRiskObject selectByDomainAndCode(@Param("domainId") String domainId,
        @Param("objectCode") String objectCode);

    List<TechRiskObject> selectByDomain(@Param("domainId") String domainId);

    int insert(@Param("entity") TechRiskObject entity);

    int update(@Param("entity") TechRiskObject entity);

    int deactivate(@Param("entity") TechRiskObject entity);

    int countSceneReferences(@Param("objectId") String objectId);

    int insertBatch(List<TechRiskObject> list);

    int updateBatch(List<TechRiskObject> list);
}
