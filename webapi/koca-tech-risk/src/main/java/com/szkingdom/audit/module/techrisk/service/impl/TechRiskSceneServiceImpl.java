/*
 * <p>文件名称: TechRiskSceneServiceImpl.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskSceneDao;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskScene;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSceneObject;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskSceneAddVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskSceneDelVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskSceneModifyVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskSceneQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskDomainVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskSceneObjectVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskSceneVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskDomainService;
import com.szkingdom.audit.module.techrisk.service.TechRiskObjectService;
import com.szkingdom.audit.module.techrisk.service.TechRiskSceneService;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import com.szkingdom.koca.idgenerator.IdGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import jakarta.annotation.Resource;
import java.sql.Timestamp;
import java.util.*;

@Service("techRiskSceneService")
public class TechRiskSceneServiceImpl implements TechRiskSceneService {

    @Resource
    private TechRiskSceneDao sceneDao;

    @Resource
    private TechRiskDomainService domainService;

    @Resource(name = "techRiskObjectService")
    private TechRiskObjectService objectService;

    @Resource
    private IdGenerator idGenerator;

    @Override
    public List<TechRiskSceneVo> query(TechRiskSceneQueryVo queryVo) {
        TechRiskSceneQueryVo effectiveQuery = queryVo == null
            ? new TechRiskSceneQueryVo() : queryVo;
        return sceneDao.selectByQuery(effectiveQuery);
    }

    @Override
    public TechRiskSceneVo queryById(String id) {
        TechRiskScene scene = requireScene(id);
        return TechRiskSceneVo.from(scene);
    }

    @Override
    public List<TechRiskSceneObjectVo> queryObjects(String id) {
        requireScene(id);
        return sceneDao.selectObjects(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String add(TechRiskSceneAddVo addVo) {
        validateDomain(addVo.getDomainId());
        assertUniqueName(addVo.getDomainId(), addVo.getSceneName(), null);
        List<String> objectIds = validateObjectOwnership(addVo.getDomainId(), addVo.getObjectIds());
        String userNo = currentUserNo();
        TechRiskScene scene = TechRiskScene.createFrom(addVo, userNo, idGenerator);
        Assert.isTrue(sceneDao.insert(scene) == 1, "场景新增失败");
        replaceObjectLinks(scene.getId(), objectIds, userNo);
        return scene.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void modify(TechRiskSceneModifyVo modifyVo) {
        TechRiskScene scene = requireScene(modifyVo.getId());
        Assert.isTrue(scene.isActive(), "场景已停用，不允许修改");
        Assert.isTrue(scene.getDomainId().equals(modifyVo.getDomainId()), "场景所属领域不允许修改");
        validateDomain(scene.getDomainId());
        assertUniqueName(scene.getDomainId(), modifyVo.getSceneName(), scene.getId());
        List<String> objectIds = validateObjectOwnership(scene.getDomainId(), modifyVo.getObjectIds());
        String userNo = currentUserNo();
        scene.updateFrom(modifyVo, userNo);
        Assert.isTrue(sceneDao.update(scene) == 1, "场景已被其他用户修改，请刷新后重试");
        replaceObjectLinks(scene.getId(), objectIds, userNo);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(TechRiskSceneDelVo delVo) {
        TechRiskScene scene = requireScene(delVo.getId());
        scene.setRevision(delVo.getRevision());
        scene.markDeleted(currentUserNo());
        Assert.isTrue(sceneDao.deactivate(scene) == 1, "场景已被其他用户修改，请刷新后重试");
        sceneDao.deleteObjectLinks(scene.getId());
    }

    List<String> validateObjects(String domainId, List<String> inputIds) {
        validateDomain(domainId);
        return validateObjectOwnership(domainId, inputIds);
    }

    private List<String> validateObjectOwnership(String domainId, List<String> inputIds) {
        Set<String> uniqueIds = new LinkedHashSet<>(inputIds == null
            ? Collections.emptyList() : inputIds);
        uniqueIds.remove(null);
        uniqueIds.remove("");
        Assert.notEmpty(uniqueIds, "场景至少包含一个对象");
        List<String> ids = new ArrayList<>(uniqueIds);
        List<TechRiskObject> objects = objectService.queryByIds(ids);
        Assert.isTrue(objects.size() == ids.size(), "场景对象不存在");
        for (TechRiskObject object : objects) {
            Assert.isTrue(object.isActive(), "场景对象已停用");
            Assert.isTrue(domainId.equals(object.getDomainId()), "场景对象必须属于所属领域");
        }
        return ids;
    }

    private void replaceObjectLinks(String sceneId, List<String> objectIds, String userNo) {
        sceneDao.deleteObjectLinks(sceneId);
        Timestamp now = new Timestamp(System.currentTimeMillis());
        List<TechRiskSceneObject> links = new ArrayList<>();
        for (String objectId : objectIds) {
            links.add(TechRiskSceneObject.create(sceneId, objectId, userNo, now, idGenerator));
        }
        Assert.isTrue(sceneDao.insertObjectLinks(links) == links.size(), "场景对象保存失败");
    }

    private TechRiskScene requireScene(String id) {
        TechRiskScene scene = sceneDao.selectById(id);
        Assert.notNull(scene, "场景不存在");
        return scene;
    }

    private void validateDomain(String domainId) {
        TechRiskDomainVo domain = domainService.queryById(domainId);
        Assert.isTrue(domain.isActive(), "所属领域已停用");
    }

    private void assertUniqueName(String domainId, String sceneName, String currentId) {
        TechRiskScene duplicate = sceneDao.selectByDomainAndName(domainId, sceneName);
        Assert.isTrue(duplicate == null || duplicate.getId().equals(currentId), "场景名称已存在");
    }

    private String currentUserNo() {
        try {
            return AuthContextHolder.getPrincipal() == null ? "SYSTEM"
                : AuthContextHolder.getPrincipal().getUserNo();
        } catch (RuntimeException exception) {
            return "SYSTEM";
        }
    }
}
