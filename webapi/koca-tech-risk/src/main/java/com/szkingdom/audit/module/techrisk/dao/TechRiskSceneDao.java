/*
 * <p>文件名称: TechRiskSceneDao.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.dao;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskScene;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSceneObject;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskSceneQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskSceneObjectVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskSceneVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TechRiskSceneDao {

    List<TechRiskSceneVo> selectByQuery(@Param("query") TechRiskSceneQueryVo query);

    TechRiskScene selectById(@Param("id") String id);

    TechRiskScene selectByDomainAndName(@Param("domainId") String domainId,
        @Param("sceneName") String sceneName);

    List<TechRiskScene> selectByDomain(@Param("domainId") String domainId);

    int insert(@Param("entity") TechRiskScene entity);

    int update(@Param("entity") TechRiskScene entity);

    int insertBatch(List<TechRiskScene> list);

    int updateBatch(List<TechRiskScene> list);

    int deactivate(@Param("entity") TechRiskScene entity);

    int deleteObjectLinks(@Param("sceneId") String sceneId);

    int insertObjectLinks(@Param("entities") List<TechRiskSceneObject> entities);

    List<TechRiskSceneObject> selectObjectLinksByDomain(@Param("domainId") String domainId);

    int deleteObjectLinksByIds(@Param("ids") List<String> ids);

    List<TechRiskSceneObjectVo> selectObjects(@Param("sceneId") String sceneId);

    /**
     * 按领域批量查询有效场景与对象关联，供汇总策略一次性解析成员。
     *
     * @param domainId 领域主键
     * @return 有效场景对象关联
     */
    List<SceneObjectLinkRow> selectActiveObjectLinksByDomain(@Param("domainId") String domainId);

    /** 有效场景对象关联的轻量查询行。 */
    class SceneObjectLinkRow {
        private String sceneId;
        private String sceneName;
        private String objectId;

        public String getSceneId() { return sceneId; }
        public void setSceneId(String sceneId) { this.sceneId = sceneId; }
        public String getSceneName() { return sceneName; }
        public void setSceneName(String sceneName) { this.sceneName = sceneName; }
        public String getObjectId() { return objectId; }
        public void setObjectId(String objectId) { this.objectId = objectId; }
    }
}
