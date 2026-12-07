package com.szkingdom.audit.module.techrisk.handler.summary.common;

import com.szkingdom.audit.module.techrisk.dao.TechRiskSceneDao;
import com.szkingdom.audit.module.techrisk.handler.summary.TechRiskSummaryStrategyHandler;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskScene;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryBatchObject;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryGroupDefinition;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryGroupMembers;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryStrategyContext;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

/** 按领域全部有效场景生成汇总分组的通用策略。 */
@Component("techRiskSceneSummaryStrategyHandler")
public class TechRiskSceneSummaryStrategyHandler implements TechRiskSummaryStrategyHandler {
    private final TechRiskSceneDao sceneDao;

    /** 创建场景汇总处理器。 */
    public TechRiskSceneSummaryStrategyHandler(TechRiskSceneDao sceneDao) {
        this.sceneDao = sceneDao;
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "按场景";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 30;
    }

    /** {@inheritDoc} */
    @Override
    public List<TechRiskSummaryGroupDefinition> listGroups(TechRiskSummaryStrategyContext context) {
        requireContext(context);
        List<TechRiskScene> scenes = sceneDao.selectByDomain(context.getDomainId());
        if (scenes == null || scenes.isEmpty()) {
            return Collections.emptyList();
        }
        List<TechRiskScene> active = new ArrayList<>();
        for (TechRiskScene scene : scenes) {
            if (scene != null && "1".equals(scene.getState()) && hasText(scene.getId())
                && hasText(scene.getSceneName())) {
                active.add(scene);
            }
        }
        active.sort(Comparator.comparing(TechRiskScene::getSceneName)
            .thenComparing(TechRiskScene::getId));
        List<TechRiskSummaryGroupDefinition> groups = new ArrayList<>();
        for (TechRiskScene scene : active) {
            groups.add(new TechRiskSummaryGroupDefinition(scene.getId(), scene.getSceneName(), "SCENE"));
        }
        return groups;
    }

    /** {@inheritDoc} */
    @Override
    public List<TechRiskSummaryGroupMembers> resolveMembers(TechRiskSummaryStrategyContext context,
        List<TechRiskSummaryGroupDefinition> groups) {
        requireContext(context);
        if (groups == null || groups.isEmpty()) {
            return Collections.emptyList();
        }
        Map<String, LinkedHashSet<String>> membersByGroup = new LinkedHashMap<>();
        for (TechRiskSummaryGroupDefinition group : groups) {
            membersByGroup.put(group.getGroupId(), new LinkedHashSet<>());
        }
        // 一次批量读取所有有效场景关系，再按批次对象索引取交集，避免按场景或对象循环查库。
        List<TechRiskSceneDao.SceneObjectLinkRow> links =
            sceneDao.selectActiveObjectLinksByDomain(context.getDomainId());
        Map<String, TechRiskSummaryBatchObject> batchObjects = new LinkedHashMap<>();
        for (TechRiskSummaryBatchObject object : context.getBatchObjects()) {
            batchObjects.put(object.getObjectId(), object);
        }
        if (links != null) {
            for (TechRiskSceneDao.SceneObjectLinkRow link : links) {
                if (link == null || !membersByGroup.containsKey(link.getSceneId())
                    || !batchObjects.containsKey(link.getObjectId())) {
                    continue;
                }
                membersByGroup.get(link.getSceneId()).add(link.getObjectId());
            }
        }
        List<TechRiskSummaryGroupMembers> result = new ArrayList<>();
        for (TechRiskSummaryGroupDefinition group : groups) {
            result.add(new TechRiskSummaryGroupMembers(group, membersByGroup.get(group.getGroupId())));
        }
        return result;
    }

    /** 校验执行上下文。 */
    private void requireContext(TechRiskSummaryStrategyContext context) {
        if (context == null) {
            throw new IllegalArgumentException("汇总策略执行上下文不能为空");
        }
        if (sceneDao == null) {
            throw new IllegalStateException("场景数据访问器不能为空");
        }
    }

    /** 判断文本是否有非空内容。 */
    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
