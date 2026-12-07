/*
 * <p>文件名称: TechRiskScopeTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.UnrecognizedPropertyException;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRunScopeVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRunSubmitVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskScheduleSaveVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskScopeVo;
import org.junit.jupiter.api.Test;

import java.sql.Timestamp;
import java.lang.reflect.Modifier;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** 不可变统一运行范围聚合的领域规则测试。 */
class TechRiskScopeTest {

    private static final Timestamp NOW = Timestamp.valueOf("2026-08-21 10:00:00");

    /** 验证全量范围不接受分类或场景引用。 */
    @Test
    void allScopeRejectsReferenceItems() {
        TechRiskRunScopeVo input = scope("ALL", List.of("category-1"), List.of());

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> TechRiskScope.create("scope-1", "tenant-1", "domain-1", input, "user-1", NOW));

        assertEquals("全量范围不能包含分类或场景", error.getMessage());
    }

    /** 验证分类引用保留首次出现顺序并去重。 */
    @Test
    void categoryScopeDeduplicatesReferencesWithoutChangingOrder() {
        TechRiskScope result = TechRiskScope.create("scope-1", "tenant-1", "domain-1",
            scope("CATEGORY", List.of("c-2", "c-1", "c-2"), List.of()), "user-1", NOW);

        assertEquals(List.of("c-2", "c-1"), result.referenceIds());
    }

    /** 验证场景范围至少包含一项场景引用。 */
    @Test
    void sceneScopeRejectsEmptyReferences() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> TechRiskScope.create("scope-1", "tenant-1", "domain-1",
                scope("SCENE", List.of(), List.of()), "user-1", NOW));

        assertEquals("场景范围不能为空", error.getMessage());
    }

    /** 验证引用查询拒绝没有稳定语义的空范围类型。 */
    @Test
    void referencesForRejectsNullType() {
        TechRiskRunScopeVo input = scope("CATEGORY", List.of("category-1"), List.of());

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> input.referencesFor(null));

        assertEquals("范围类型不能为空", error.getMessage());
    }

    /** 验证范围项以预分配主键按范围中的引用顺序创建。 */
    @Test
    void scopeItemsUsePreallocatedIdsAndNormalizedReferences() {
        TechRiskScope scope = TechRiskScope.create("scope-1", "tenant-1", "domain-1",
            scope("CATEGORY", List.of("c-2", "c-1", "c-2"), List.of()), "user-1", NOW);

        List<TechRiskScopeItem> items = TechRiskScopeItem.createAll(scope, List.of("item-1", "item-2"));

        assertEquals("item-1", items.get(0).getId());
        assertEquals("scope-1", items.get(0).getScopeId());
        assertEquals("c-2", items.get(0).getReferenceId());
        assertEquals("c-1", items.get(1).getReferenceId());
    }

    /** 验证范围项预分配主键去空白后不能重复。 */
    @Test
    void scopeItemsRejectDuplicatePreallocatedIdsAfterTrim() {
        TechRiskScope scope = TechRiskScope.create("scope-1", "tenant-1", "domain-1",
            scope("CATEGORY", List.of("c-1", "c-2"), List.of()), "user-1", NOW);

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> TechRiskScopeItem.createAll(scope, List.of("item-1", " item-1 ")));

        assertEquals("范围项主键不能重复", error.getMessage());
    }

    /** 验证范围聚合只能通过受控工厂创建。 */
    @Test
    void scopeAggregateConstructorsArePrivate() throws NoSuchMethodException {
        assertTrue(Modifier.isPrivate(TechRiskScope.class.getDeclaredConstructor().getModifiers()));
        assertTrue(Modifier.isPrivate(TechRiskScopeItem.class.getDeclaredConstructor().getModifiers()));
    }

    /** 验证范围输出仅暴露归一化后的规则。 */
    @Test
    void scopeVoReflectsNormalizedRule() {
        TechRiskScope scope = TechRiskScope.create("scope-1", "tenant-1", "domain-1",
            scope("SCENE", List.of(), List.of("scene-2", "scene-1", "scene-2")), "user-1", NOW);

        TechRiskScopeVo result = TechRiskScopeVo.from(scope);

        assertEquals("scope-1", result.getId());
        assertEquals("SCENE", result.getType());
        assertEquals(List.of(), result.getCategoryIds());
        assertEquals(List.of("scene-2", "scene-1"), result.getSceneIds());
    }

    /** 验证定时任务保存协议只暴露嵌套范围。 */
    @Test
    void scheduleSaveJsonExposesOnlyNestedScope() throws Exception {
        TechRiskScheduleSaveVo schedule = new TechRiskScheduleSaveVo();
        schedule.setScope(scope("SCENE", List.of(), List.of("scene-1")));
        ObjectMapper mapper = new ObjectMapper();

        JsonNode json = mapper.readTree(mapper.writeValueAsString(schedule));

        assertEquals("SCENE", json.path("scope").path("type").asText());
        assertEquals("scene-1", json.path("scope").path("sceneIds").get(0).asText());
        assertFalse(json.has("scopeType"));
        assertFalse(json.has("categoryIds"));
        assertFalse(json.has("sceneIds"));
    }

    /** 验证旧顶层范围字段不能再反序列化为定时任务规则。 */
    @Test
    void scheduleSaveJsonRejectsFlatScopeProperties() {
        String json = "{\"scopeType\":\"CATEGORY\",\"categoryIds\":[\"category-1\"]}";

        assertThrows(UnrecognizedPropertyException.class,
            () -> new ObjectMapper().readValue(json, TechRiskScheduleSaveVo.class));
    }

    /** 验证手动运行 JSON 只输出嵌套范围，不再暴露旧顶层范围字段。 */
    @Test
    void runSubmitJsonExposesOnlyNestedScope() throws Exception {
        TechRiskRunSubmitVo submit = new TechRiskRunSubmitVo();
        submit.setScope(scope("CATEGORY", List.of("category-1"), List.of()));
        ObjectMapper mapper = new ObjectMapper();

        JsonNode json = mapper.readTree(mapper.writeValueAsString(submit));

        assertEquals("CATEGORY", json.path("scope").path("type").asText());
        assertFalse(json.has("scopeType"));
        assertFalse(json.has("categoryIds"));
        assertFalse(json.has("sceneIds"));
    }

    /** 验证旧顶层范围字段不能再反序列化为手动运行规则。 */
    @Test
    void runSubmitJsonRejectsFlatScopeProperties() {
        String json = "{\"scopeType\":\"CATEGORY\",\"categoryIds\":[\"category-1\"]}";

        assertThrows(UnrecognizedPropertyException.class,
            () -> new ObjectMapper().readValue(json, TechRiskRunSubmitVo.class));
    }

    /** 验证同规则比较使用归一化引用而非前端集合的原始形态。 */
    @Test
    void sameRuleUsesNormalizedReferences() {
        TechRiskScope scope = TechRiskScope.create("scope-1", "tenant-1", "domain-1",
            scope("CATEGORY", List.of("c-1", "c-2"), List.of()), "user-1", NOW);

        assertEquals(true, scope.sameRule(
            scope("CATEGORY", List.of(" c-2 ", "c-1", "c-2"), List.of())));
    }

    /** 验证持久化重建入口拒绝尚未归一化的重复引用，避免脏规则绕过领域工厂。 */
    @Test
    void rehydrateRejectsNonNormalizedStoredReferences() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
            () -> TechRiskScope.rehydrate("scope-1", "tenant-1", "domain-1", "CATEGORY",
                List.of("c-1", "c-1"), "user-1", NOW));

        assertEquals("持久化范围引用未归一化", error.getMessage());
    }

    /** 验证调用方无法通过可变时间对象篡改范围创建时间。 */
    @Test
    void scopeDoesNotExposeMutableCreationTime() {
        TechRiskScope scope = TechRiskScope.create("scope-1", "tenant-1", "domain-1",
            scope("ALL", List.of(), List.of()), "user-1", NOW);

        Timestamp exposedTime = scope.getGmtCreated();
        exposedTime.setTime(NOW.getTime() + 1_000L);

        assertEquals(NOW, scope.getGmtCreated());
    }

    /** 验证调用方无法通过可变时间对象篡改范围项创建时间。 */
    @Test
    void scopeItemDoesNotExposeMutableCreationTime() {
        TechRiskScope scope = TechRiskScope.create("scope-1", "tenant-1", "domain-1",
            scope("CATEGORY", List.of("category-1"), List.of()), "user-1", NOW);
        TechRiskScopeItem item = TechRiskScopeItem.createAll(scope, List.of("item-1")).get(0);

        Timestamp exposedTime = item.getGmtCreated();
        exposedTime.setTime(NOW.getTime() + 1_000L);

        assertEquals(NOW, item.getGmtCreated());
    }

    /** 构造范围输入，集中表达测试所需的前端协议。 */
    private TechRiskRunScopeVo scope(String type, List<String> categoryIds, List<String> sceneIds) {
        // 第一步：提供边界测试所需的范围类型及引用集合。
        TechRiskRunScopeVo scope = new TechRiskRunScopeVo();
        scope.setType(type);
        scope.setCategoryIds(categoryIds);
        scope.setSceneIds(sceneIds);
        return scope;
    }
}
