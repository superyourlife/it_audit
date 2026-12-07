/*
 * <p>文件名称: TechRiskScopeDao.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.dao;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskScope;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskScopeItem;
import com.szkingdom.audit.module.techrisk.pojo.constant.TechRiskRunScopeType;
import lombok.Data;
import org.apache.ibatis.annotations.Param;

import java.sql.Timestamp;
import java.util.List;

/** 科技风险统一运行范围数据访问接口。 */
public interface TechRiskScopeDao {

    /**
     * 按可信租户和主键查询范围主表投影。
     *
     * @param tenantId 可信租户主键
     * @param scopeId 范围主键
     * @return 范围主表投影，不存在时返回null
     */
    ScopeRecord selectById(@Param("tenantId") String tenantId,
        @Param("scopeId") String scopeId);

    /**
     * 按可信租户批量查询范围主表投影。
     *
     * @param tenantId 可信租户主键
     * @param scopeIds 范围主键集合
     * @return 范围主表投影集合
     */
    List<ScopeRecord> selectByIds(@Param("tenantId") String tenantId,
        @Param("scopeIds") List<String> scopeIds);

    /**
     * 按租户、领域和类型查询范围主表投影。
     *
     * @param tenantId 可信租户主键
     * @param domainId 所属领域主键
     * @param type 范围类型
     * @return 范围主表投影集合
     */
    List<ScopeRecord> selectByType(@Param("tenantId") String tenantId,
        @Param("domainId") String domainId, @Param("type") TechRiskRunScopeType type);

    /**
     * 一次性查询多个范围的全部明细。
     *
     * @param scopeIds 范围主键集合
     * @return 按范围和引用主键稳定排列的明细投影
     */
    List<ScopeItemRecord> selectItems(@Param("scopeIds") List<String> scopeIds);

    /**
     * 新增不可变范围主表。
     *
     * @param entity 范围聚合
     * @return 影响行数
     */
    int insert(@Param("entity") TechRiskScope entity);

    /**
     * 批量新增不可变范围明细。
     *
     * @param entities 范围明细集合
     * @return 影响行数
     */
    int insertItems(List<TechRiskScopeItem> entities);

    /**
     * 批量查询当前领域内仍有效的分类主键。
     *
     * @param domainId 所属领域主键
     * @param categoryIds 待校验分类主键
     * @return 当前有效且属于领域的分类主键
     */
    List<String> selectActiveCategoryIds(@Param("domainId") String domainId,
        @Param("categoryIds") List<String> categoryIds);

    /**
     * 批量查询当前领域内仍有效的场景主键。
     *
     * @param domainId 所属领域主键
     * @param sceneIds 待校验场景主键
     * @return 当前有效且属于领域的场景主键
     */
    List<String> selectActiveSceneIds(@Param("domainId") String domainId,
        @Param("sceneIds") List<String> sceneIds);

    /**
     * 查询领域下当前有效分类中的全部有效对象。
     *
     * @param domainId 所属领域主键
     * @return 当前有效对象
     */
    List<TechRiskObject> selectAllObjects(@Param("domainId") String domainId);

    /**
     * 按范围分类动态查询当前有效对象。
     *
     * @param domainId 所属领域主键
     * @param categoryIds 范围保存的分类主键
     * @return 当前有效分类中的当前有效对象
     */
    List<TechRiskObject> selectObjectsByCategories(@Param("domainId") String domainId,
        @Param("categoryIds") List<String> categoryIds);

    /**
     * 按范围场景动态查询当前有效对象。
     *
     * @param domainId 所属领域主键
     * @param sceneIds 范围保存的场景主键
     * @return 当前有效场景关联的当前有效对象
     */
    List<TechRiskObject> selectObjectsByScenes(@Param("domainId") String domainId,
        @Param("sceneIds") List<String> sceneIds);

    /** MyBatis范围主表专用投影，禁止直接作为业务返回对象。 */
    @Data
    class ScopeRecord {
        private String id;
        private String tenantId;
        private String domainId;
        private String scopeType;
        private String createdUserNo;
        private Timestamp gmtCreated;
    }

    /** MyBatis范围明细专用投影，禁止绕过聚合工厂直接创建领域对象。 */
    @Data
    class ScopeItemRecord {
        private String id;
        private String scopeId;
        private String referenceId;
        private Timestamp gmtCreated;
    }
}
