package com.szkingdom.audit.module.techrisk.pojo;

import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TechRiskSummaryStrategyTest {

    @Test
    void validatesRequiredStrategyFieldsAndState() {
        assertThrows(IllegalArgumentException.class,
            () -> new TechRiskSummaryStrategy("id", "domain", "", "handler", "1", 1));
        assertThrows(IllegalArgumentException.class,
            () -> new TechRiskSummaryStrategy("id", "domain", "按场景", "", "1", 1));
        assertThrows(IllegalArgumentException.class,
            () -> new TechRiskSummaryStrategy("id", "domain", "按场景", "handler", "2", 1));
        assertEquals("按场景", new TechRiskSummaryStrategy(
            "id", "domain", "按场景", "handler", "1", 1).getStrategyName());
    }

    @Test
    void groupIdentityUsesTypeAndId() {
        TechRiskSummaryGroupDefinition first = new TechRiskSummaryGroupDefinition("s1", "场景一", "SCENE");
        TechRiskSummaryGroupDefinition same = new TechRiskSummaryGroupDefinition("s1", "已改名", "SCENE");
        TechRiskSummaryGroupDefinition other = new TechRiskSummaryGroupDefinition("s1", "类别", "CATEGORY");
        assertEquals(first, same);
        assertTrue(!first.equals(other));
    }

    @Test
    void groupMembersRemoveDuplicateObjectIdsAndPreserveOrder() {
        TechRiskSummaryGroupDefinition group = new TechRiskSummaryGroupDefinition("s1", "场景一", "SCENE");
        TechRiskSummaryGroupMembers members = new TechRiskSummaryGroupMembers(
            group, List.of("o1", "o1", "o2", "o1"));
        assertEquals(List.of("o1", "o2"), members.getObjectIds());
        assertThrows(UnsupportedOperationException.class, () -> members.getObjectIds().add("o3"));
    }

    @Test
    void contextCopiesBatchObjectsAndDoesNotExposeMutableList() {
        List<TechRiskSummaryBatchObject> objects = List.of(new TechRiskSummaryBatchObject(
            "run-1", "o1", "code-1", "对象一", "cat-1", "类别一", "region-1", "北京证监局"));
        TechRiskSummaryStrategyContext context = new TechRiskSummaryStrategyContext(
            "tenant", "domain", "batch", LocalDateTime.now(), objects);
        assertEquals(1, context.getBatchObjects().size());
        assertThrows(UnsupportedOperationException.class,
            () -> context.getBatchObjects().add(objects.get(0)));
    }

    @Test
    void rejectsIncompleteExecutionContext() {
        assertDoesNotThrow(() -> new TechRiskSummaryStrategyContext(
            null, "domain", "batch", LocalDateTime.now(), List.of()));
        assertThrows(IllegalArgumentException.class,
            () -> new TechRiskSummaryStrategyContext("tenant", "domain", "batch", null, List.of()));
    }
}
