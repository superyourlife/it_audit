/*
 * <p>文件名称: TechRiskMetricTypeDao.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.dao;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetricType;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricTypeQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricTypeVo;
import org.apache.ibatis.annotations.Param;

import java.sql.Timestamp;
import java.util.List;

public interface TechRiskMetricTypeDao {

    List<TechRiskMetricTypeVo> selectByQuery(@Param("query") TechRiskMetricTypeQueryVo query);

    TechRiskMetricType selectById(@Param("id") String id);

    TechRiskMetricType selectByDomainAndCode(@Param("domainId") String domainId,
        @Param("typeUsage") Integer typeUsage, @Param("typeCode") String typeCode);

    List<String> selectCodesByPrefix(@Param("domainId") String domainId,
        @Param("typeUsage") Integer typeUsage, @Param("codePrefix") String codePrefix);

    int insert(@Param("entity") TechRiskMetricType entity);

    int update(@Param("entity") TechRiskMetricType entity);

    int updateSortNo(@Param("id") String id, @Param("revision") Integer revision,
        @Param("sortNo") Integer sortNo, @Param("modifiedUserNo") String modifiedUserNo,
        @Param("gmtModified") Timestamp gmtModified);

    int deactivate(@Param("entity") TechRiskMetricType entity);

    int countMetrics(@Param("typeId") String typeId);

    int countChildren(@Param("typeId") String typeId);
}
