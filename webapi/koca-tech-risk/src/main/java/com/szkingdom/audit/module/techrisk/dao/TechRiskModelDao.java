/*
 * <p>文件名称: TechRiskModelDao.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.dao;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskModel;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskModelQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskModelListVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/** 科技风险模型数据访问接口。 */
public interface TechRiskModelDao {
    /** 按租户和条件查询模型列表。 */
    List<TechRiskModelListVo> selectByQuery(@Param("tenantId") String tenantId,
        @Param("query") TechRiskModelQueryVo query);
    /** 按租户和主键查询模型。 */
    TechRiskModel selectById(@Param("tenantId") String tenantId, @Param("id") String id);
    /** 按租户、领域和编码查询模型。 */
    TechRiskModel selectByCode(@Param("tenantId") String tenantId, @Param("domainId") String domainId,
        @Param("modelCode") String modelCode);
    /** 新增模型主档。 */
    int insert(@Param("entity") TechRiskModel entity);
    /** 按乐观锁更新模型。 */
    int update(@Param("entity") TechRiskModel entity);
}
