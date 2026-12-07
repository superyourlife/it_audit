package com.szkingdom.audit.module.techrisk.handler.stat.summary;

import com.szkingdom.audit.module.techrisk.dao.TechRiskSceneDao;
import com.szkingdom.audit.module.techrisk.handler.summary.common.TechRiskAllSummaryStrategyHandler;
import com.szkingdom.audit.module.techrisk.handler.summary.common.TechRiskCategorySummaryStrategyHandler;
import com.szkingdom.audit.module.techrisk.handler.summary.common.TechRiskSceneSummaryStrategyHandler;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskScene;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSceneObject;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryBatchObject;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryGroupDefinition;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryGroupMembers;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryStrategyContext;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/** 内置通用汇总策略的分组和批次对象交集契约测试。 */
class TechRiskSummaryStrategyHandlerContractTest {

    @Test
    void allStrategyCreatesSingleGroupContainingEveryBatchObject() {
        TechRiskSummaryStrategyContext context = context(
            object("run-1", "obj-1", "cat-a", "类别A"),
            object("run-2", "obj-2", "cat-b", "类别B"));

        TechRiskAllSummaryStrategyHandler handler = new TechRiskAllSummaryStrategyHandler();

        List<TechRiskSummaryGroupDefinition> groups = handler.listGroups(context);
        List<TechRiskSummaryGroupMembers> members = handler.resolveMembers(context, groups);

        assertEquals(new TechRiskSummaryGroupDefinition("ALL", "全部机构", "ALL"), groups.get(0));
        assertEquals(List.of("obj-1", "obj-2"), members.get(0).getObjectIds());
    }

    @Test
    void allStrategyRejectsNonCanonicalGroup() {
        TechRiskSummaryStrategyContext context = context(object("run-1", "obj-1", "cat-a", "类别A"));
        TechRiskAllSummaryStrategyHandler handler = new TechRiskAllSummaryStrategyHandler();
        assertThrows(IllegalArgumentException.class, () -> handler.resolveMembers(context,
            List.of(new TechRiskSummaryGroupDefinition("other", "其他", "ALL"))));
    }

    @Test
    void categoryStrategyCreatesGroupsAndKeepsEmptyIntersectionOutOfOtherCategory() {
        TechRiskSummaryStrategyContext context = context(
            object("run-1", "obj-1", "cat-a", "类别A"),
            object("run-2", "obj-2", "cat-b", "类别B"));

        TechRiskCategorySummaryStrategyHandler handler = new TechRiskCategorySummaryStrategyHandler();
        List<TechRiskSummaryGroupDefinition> groups = handler.listGroups(context);
        List<TechRiskSummaryGroupMembers> members = handler.resolveMembers(context,
            Arrays.asList(groups.get(1), groups.get(0)));

        // 分组定义按批次对象出现顺序生成；成员解析结果按调用方传入的分组顺序返回。
        assertEquals(List.of("类别A", "类别B"), groups.stream()
            .map(TechRiskSummaryGroupDefinition::getGroupName).toList());
        assertEquals(List.of("类别B", "类别A"), members.stream()
            .map(member -> member.getGroup().getGroupName()).toList());
        assertEquals(List.of("obj-2"), members.get(0).getObjectIds());
        assertEquals(List.of("obj-1"), members.get(1).getObjectIds());
    }

    @Test
    void categoryStrategyNormalizesCodesWhenResolvingMembers() {
        TechRiskSummaryStrategyContext context = context(
            new TechRiskSummaryBatchObject("run-1", "obj-1", "obj-1", "obj-1", " cat-a ", "类别A", null, null));
        TechRiskCategorySummaryStrategyHandler handler = new TechRiskCategorySummaryStrategyHandler();
        List<TechRiskSummaryGroupDefinition> groups = handler.listGroups(context);
        assertEquals(List.of("obj-1"), handler.resolveMembers(context, groups).get(0).getObjectIds());
    }

    @Test
    void sceneStrategyUsesOneBulkLinkSetAndEmitsEmptyGroups() {
        TechRiskSceneDao sceneDao = mock(TechRiskSceneDao.class);
        TechRiskScene first = scene("scene-1", "场景一", "1");
        TechRiskScene second = scene("scene-2", "场景二", "1");
        TechRiskScene disabled = scene("scene-3", "停用场景", "0");
        when(sceneDao.selectByDomain(anyString())).thenReturn(Arrays.asList(second, first, disabled));
        TechRiskSceneObject link = new TechRiskSceneObject();
        link.setSceneId("scene-1");
        link.setObjectId("obj-1");
        TechRiskSceneObject outsideBatch = new TechRiskSceneObject();
        outsideBatch.setSceneId("scene-1");
        outsideBatch.setObjectId("obj-outside");
        TechRiskSceneDao.SceneObjectLinkRow linkRow = row("scene-1", "场景一", "obj-1");
        TechRiskSceneDao.SceneObjectLinkRow outsideRow = row("scene-1", "场景一", "obj-outside");
        when(sceneDao.selectActiveObjectLinksByDomain("domain-1"))
            .thenReturn(Arrays.asList(linkRow, outsideRow));

        TechRiskSceneSummaryStrategyHandler handler = new TechRiskSceneSummaryStrategyHandler(sceneDao);
        TechRiskSummaryStrategyContext context = context(
            object("run-1", "obj-1", "cat-a", "类别A"));
        List<TechRiskSummaryGroupDefinition> groups = handler.listGroups(context);
        List<TechRiskSummaryGroupMembers> members = handler.resolveMembers(context, groups);

        assertEquals(List.of("场景一", "场景二"), groups.stream()
            .map(TechRiskSummaryGroupDefinition::getGroupName).toList());
        assertEquals(List.of("obj-1"), members.get(0).getObjectIds());
        assertEquals(Collections.emptyList(), members.get(1).getObjectIds());
    }

    @Test
    void sceneStrategyAllowsObjectToBelongToMultipleScenes() {
        TechRiskSceneDao sceneDao = mock(TechRiskSceneDao.class);
        when(sceneDao.selectByDomain("domain-1")).thenReturn(Arrays.asList(
            scene("scene-1", "场景一", "1"), scene("scene-2", "场景二", "1")));
        TechRiskSceneObject first = link("scene-1", "obj-1");
        TechRiskSceneObject second = link("scene-2", "obj-1");
        when(sceneDao.selectActiveObjectLinksByDomain("domain-1")).thenReturn(Arrays.asList(
            row("scene-1", "场景一", "obj-1"), row("scene-2", "场景二", "obj-1")));

        TechRiskSceneSummaryStrategyHandler handler = new TechRiskSceneSummaryStrategyHandler(sceneDao);
        TechRiskSummaryStrategyContext context = context(object("run-1", "obj-1", "cat-a", "类别A"));
        List<TechRiskSummaryGroupMembers> members = handler.resolveMembers(context,
            handler.listGroups(context));

        assertEquals(List.of("obj-1"), members.get(0).getObjectIds());
        assertEquals(List.of("obj-1"), members.get(1).getObjectIds());
    }

    private TechRiskSummaryStrategyContext context(TechRiskSummaryBatchObject... objects) {
        return new TechRiskSummaryStrategyContext("tenant-1", "domain-1", "batch-1",
            LocalDateTime.of(2026, 9, 1, 10, 0), Arrays.asList(objects));
    }

    private TechRiskSummaryBatchObject object(String runId, String id, String categoryCode,
        String categoryName) {
        return new TechRiskSummaryBatchObject(runId, id, id, id, categoryCode, categoryName, null, null);
    }

    private TechRiskScene scene(String id, String name, String state) {
        TechRiskScene scene = new TechRiskScene();
        scene.setId(id);
        scene.setDomainId("domain-1");
        scene.setSceneName(name);
        scene.setState(state);
        return scene;
    }

    private TechRiskSceneObject link(String sceneId, String objectId) {
        TechRiskSceneObject link = new TechRiskSceneObject();
        link.setSceneId(sceneId);
        link.setObjectId(objectId);
        return link;
    }

    private TechRiskSceneDao.SceneObjectLinkRow row(String sceneId, String sceneName,
        String objectId) {
        TechRiskSceneDao.SceneObjectLinkRow row = new TechRiskSceneDao.SceneObjectLinkRow();
        row.setSceneId(sceneId);
        row.setSceneName(sceneName);
        row.setObjectId(objectId);
        return row;
    }
}
