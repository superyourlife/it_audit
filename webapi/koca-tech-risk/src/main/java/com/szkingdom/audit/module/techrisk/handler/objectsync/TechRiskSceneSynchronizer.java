/*
 * <p>文件名称: TechRiskSceneSynchronizer.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.handler.objectsync;

import com.szkingdom.audit.module.techrisk.dao.TechRiskSceneDao;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObjectSyncItem;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskScene;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSceneObject;
import org.springframework.stereotype.Component;
import org.springframework.util.Assert;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/** 按同步对象的属地增量维护场景和场景对象关联。 */
@Component
public class TechRiskSceneSynchronizer {

    private final TechRiskSceneDao sceneDao;

    public TechRiskSceneSynchronizer(TechRiskSceneDao sceneDao) {
        this.sceneDao = sceneDao;
    }

    public void sync(String domainId, String userNo, List<TechRiskObjectSyncItem> sourceItems,
        List<TechRiskObject> objects) {
        List<TechRiskScene> existingScenes = safeList(sceneDao.selectByDomain(domainId));
        Map<String, TechRiskObject> objectsBySourceId = safeList(objects).stream()
            .filter(TechRiskObject::isActive)
            .filter(item -> "SYNC".equals(item.getSourceType()))
            .filter(item -> item.getSourceId() != null)
            .collect(Collectors.toMap(TechRiskObject::getSourceId, Function.identity(),
                (left, right) -> left, LinkedHashMap::new));
        Map<String, Set<String>> desiredObjectIds = desiredObjectIds(sourceItems,
            objectsBySourceId);
        Map<String, TechRiskScene> generatedScenes = existingScenes.stream()
            .filter(TechRiskScene::isFromSync)
            .collect(Collectors.toMap(TechRiskScene::getId, Function.identity()));

        List<TechRiskScene> added = new ArrayList<>();
        List<TechRiskScene> updated = new ArrayList<>();
        Map<String, TechRiskScene> desiredScenes = new LinkedHashMap<>();
        for (String sceneName : desiredObjectIds.keySet()) {
            boolean conflictsWithManualScene = existingScenes.stream()
                .filter(TechRiskScene::isActive)
                .filter(scene -> !scene.isFromSync())
                .anyMatch(scene -> sceneName.equals(trimToNull(scene.getSceneName())));
            Assert.isTrue(!conflictsWithManualScene,
                "同步场景名称与人工场景重复：" + sceneName);
            TechRiskScene desired = TechRiskScene.createFromSync(domainId, sceneName, userNo);
            TechRiskScene current = generatedScenes.get(desired.getId());
            if (current == null) {
                current = desired;
                added.add(current);
            } else if (!current.isActive()) {
                current.reactivateFromSync(userNo);
                updated.add(current);
            }
            desiredScenes.put(current.getId(), current);
        }
        for (TechRiskScene scene : generatedScenes.values()) {
            if (!desiredScenes.containsKey(scene.getId()) && scene.isActive()) {
                scene.invalidateFromSync(userNo);
                updated.add(scene);
            }
        }
        if (!added.isEmpty()) {
            sceneDao.insertBatch(added);
        }
        if (!updated.isEmpty()) {
            sceneDao.updateBatch(updated);
        }
        syncLinks(domainId, userNo, desiredObjectIds, desiredScenes, generatedScenes);
    }

    private Map<String, Set<String>> desiredObjectIds(List<TechRiskObjectSyncItem> sourceItems,
        Map<String, TechRiskObject> objectsBySourceId) {
        Map<String, Set<String>> desired = new LinkedHashMap<>();
        for (TechRiskObjectSyncItem item : safeList(sourceItems)) {
            String sceneName = trimToNull(item.getSceneName());
            TechRiskObject object = objectsBySourceId.get(item.getSourceId());
            if (sceneName != null && object != null) {
                desired.computeIfAbsent(sceneName, key -> new LinkedHashSet<>()).add(object.getId());
            }
        }
        return desired;
    }

    private void syncLinks(String domainId, String userNo,
        Map<String, Set<String>> desiredObjectIds,
        Map<String, TechRiskScene> desiredScenes,
        Map<String, TechRiskScene> generatedScenes) {
        Map<String, TechRiskSceneObject> existingLinks = safeList(
            sceneDao.selectObjectLinksByDomain(domainId)).stream()
            .filter(link -> generatedScenes.containsKey(link.getSceneId()))
            .collect(Collectors.toMap(this::linkKey, Function.identity(), (left, right) -> left));
        Map<String, TechRiskSceneObject> desiredLinks = new LinkedHashMap<>();
        for (TechRiskScene scene : desiredScenes.values()) {
            for (String objectId : desiredObjectIds.get(scene.getSceneName())) {
                TechRiskSceneObject link = TechRiskSceneObject.createFromSync(scene.getId(),
                    objectId, userNo);
                desiredLinks.put(linkKey(link), link);
            }
        }
        List<String> removedIds = existingLinks.entrySet().stream()
            .filter(entry -> !desiredLinks.containsKey(entry.getKey()))
            .map(entry -> entry.getValue().getId())
            .collect(Collectors.toList());
        List<TechRiskSceneObject> addedLinks = desiredLinks.entrySet().stream()
            .filter(entry -> !existingLinks.containsKey(entry.getKey()))
            .map(Map.Entry::getValue)
            .collect(Collectors.toList());
        if (!removedIds.isEmpty()) {
            sceneDao.deleteObjectLinksByIds(removedIds);
        }
        if (!addedLinks.isEmpty()) {
            sceneDao.insertObjectLinks(addedLinks);
        }
    }

    private String linkKey(TechRiskSceneObject link) {
        return link.getSceneId() + "|" + link.getObjectId();
    }

    private String trimToNull(String value) {
        return value == null || value.trim().isEmpty() ? null : value.trim();
    }

    private <T> List<T> safeList(List<T> source) {
        return source == null ? Collections.emptyList() : source;
    }
}
