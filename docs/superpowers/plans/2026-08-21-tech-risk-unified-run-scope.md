# Tech Risk Unified Run Scope Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (- [ ]) syntax for tracking.

**Goal:** Replace comma-separated SCOPE_IDS storage with immutable unified scope rules referenced by run batches and schedules, resolving current active objects into TB_M_TR_RUN_OBJECT for every execution.

**Architecture:** TB_M_TR_SCOPE stores tenant, domain, and range type; TB_M_TR_SCOPE_ITEM stores one category or scene reference per row. TechRiskScopeService is the sole boundary for creating, querying, comparing, and resolving immutable rules. Run batches and schedules keep only scopeId, while run objects remain the immutable execution snapshot.

**Tech Stack:** JDK 17, Spring Boot, KOCA MyBatis, JUnit 5/Mockito, Flyway SQL, Vue 3, TypeScript, KOCA httpClient, Jest 27

**Spec:** docs/superpowers/specs/2026-08-21-tech-risk-unified-run-scope-design.md

## Global Constraints

- Use JDK 17 without preview features.
- Use MyBatis and Java-provided timestamps; add no MySQL-only business SQL.
- Obtain tenant/user from trusted context at service boundaries; scheduled execution passes an already trusted tenant/user explicitly.
- Use strong request and response types, never Map or dynamic JSON contracts.
- Batch-query reference validity, batch-generate IDs, and batch-write items; never query or generate IDs in loops.
- Scope definitions have no update API. ALL has no items; CATEGORY and SCENE have at least one deduplicated, valid item at creation.
- At execution, ignore references that later became inactive or left the domain and continue with remaining active objects.
- If no objects resolve, create no batch. A scheduled empty scope logs scheduleId, scopeId, reason and advances nextRunTime.
- Reruns reuse an unchanged scopeId but resolve current objects again. Changed input creates a new immutable scope.
- Delete legacy score, run-object, run-batch, and schedule rows; drop both parents' SCOPE_TYPE and SCOPE_IDS with no compatibility path.
- Preserve unrelated dirty files and stage only task-owned paths.

---

## File Map

New backend units:

- TechRiskScope.java: immutable scope root and rule comparison.
- TechRiskScopeItem.java: immutable reference-row factory.
- TechRiskScopeVo.java: strong scope response.
- TechRiskScopeDao.java / TechRiskScopeDao.xml: aggregate persistence, validation, queries, current-object resolution.
- TechRiskScopeService.java / TechRiskScopeServiceImpl.java: unified application boundary.
- TechRiskScopeTest.java, TechRiskScopeServiceImplTest.java, TechRiskRunServiceImplTest.java, TechRiskScheduleServiceImplTest.java, TechRiskUnifiedScopePersistenceContractTest.java.
- V1_0_0_20260821_210000__unify_run_scope_chenpengyang.sql.
- webapp/tests/unified-run-scope.spec.ts.

Modified units:

- TechRiskRunBatch.java and TechRiskSchedule.java replace scopeType/scopeIds with scopeId.
- TechRiskRunSubmitVo.java and TechRiskScheduleSaveVo.java accept nested scope; run submit also accepts optional existing scopeId.
- TechRiskRunBatchDetailVo.java and TechRiskScheduleVo.java return scopeId plus TechRiskScopeVo scope.
- Run and schedule services delegate all range behavior to TechRiskScopeService.
- Run and schedule mappers persist/query SCOPE_ID only.
- Frontend types, schedule-contract.ts, RunBatchDetail.vue, ManualRun.vue, and index.vue use structured scopes and preserve rerun identity.

---

### Task 1: Model the immutable scope aggregate

**Files:**
- Create: webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskScope.java
- Create: webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskScopeItem.java
- Create: webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/vo/TechRiskScopeVo.java
- Modify: webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/kocavo/TechRiskRunScopeVo.java
- Modify: webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/kocavo/TechRiskRunSubmitVo.java
- Modify: webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/kocavo/TechRiskScheduleSaveVo.java
- Test: webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskScopeTest.java

**Interfaces:**
- Consumes: TechRiskRunScopeType, trusted tenantId/domainId/userNo, preallocated scope/item IDs.
- Produces: TechRiskScope.create(...), referenceIds(), sameRule(...), TechRiskScopeItem.createAll(...), TechRiskScopeVo.from(...), and TechRiskRunSubmitVo.scopeId.

- [ ] **Step 1: Write failing aggregate tests**

~~~java
@Test
void allScopeRejectsReferenceItems() {
    TechRiskRunScopeVo input = scope("ALL", List.of("category-1"), List.of());
    IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
        () -> TechRiskScope.create("scope-1", "tenant-1", "domain-1", input, "user-1", NOW));
    assertEquals("全量范围不能包含分类或场景", error.getMessage());
}

@Test
void categoryScopeDeduplicatesReferencesWithoutChangingOrder() {
    TechRiskScope result = TechRiskScope.create("scope-1", "tenant-1", "domain-1",
        scope("CATEGORY", List.of("c-2", "c-1", "c-2"), List.of()), "user-1", NOW);
    assertEquals(List.of("c-2", "c-1"), result.referenceIds());
}

@Test
void sceneScopeRejectsEmptyReferences() {
    IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
        () -> TechRiskScope.create("scope-1", "tenant-1", "domain-1",
            scope("SCENE", List.of(), List.of()), "user-1", NOW));
    assertEquals("场景范围不能为空", error.getMessage());
}
~~~

- [ ] **Step 2: Run RED**

~~~bash
env JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home PATH=/opt/homebrew/opt/openjdk@17/bin:/opt/homebrew/bin:/usr/local/bin:/usr/bin:/bin:/usr/sbin:/sbin mvn -f webapi/koca-tech-risk/pom.xml -Dtest=TechRiskScopeTest test
~~~

Expected: compilation fails because the scope aggregate classes do not exist.

- [ ] **Step 3: Implement the minimal aggregate**

TechRiskScope.create validates identifiers, parses TechRiskRunScopeType, rejects wrong-list IDs, filters blank references, deduplicates in insertion order, enforces ALL/no-items and CATEGORY-or-SCENE/nonempty, and records trusted audit values. TechRiskRunScopeVo provides referencesFor(type) and normalizes null lists. Remove flat compatibility scope fields/getters from run and schedule inputs; retain nested scope and add optional scopeId only to run submission.

- [ ] **Step 4: Run GREEN**

Repeat Step 2. Expected: all TechRiskScopeTest cases pass.

- [ ] **Step 5: Commit**

~~~bash
git add -- webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskScope.java webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskScopeItem.java webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/vo/TechRiskScopeVo.java webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/kocavo/TechRiskRunScopeVo.java webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/kocavo/TechRiskRunSubmitVo.java webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/kocavo/TechRiskScheduleSaveVo.java webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskScopeTest.java
git commit -m "AIGC后端：feat(科技风险)：建立不可变统一运行范围模型"
~~~

### Task 2: Persist, query, validate, and resolve scopes

**Files:**
- Create: webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/dao/TechRiskScopeDao.java
- Create: webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskScopeDao.xml
- Create: webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/TechRiskScopeService.java
- Create: webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskScopeServiceImpl.java
- Test: webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskScopeServiceImplTest.java

**Interfaces:**
- Consumes: Task 1 aggregate and IdGenerator getId/getIdList.
- Produces:
  - resolveOrCreate(String tenantId, String domainId, String existingScopeId, TechRiskRunScopeVo input, String userNo)
  - queryById(String tenantId, String scopeId)
  - queryByIds(String tenantId, List<String> scopeIds)
  - queryByType(String tenantId, String domainId, TechRiskRunScopeType type)
  - resolveObjects(String tenantId, String domainId, String scopeId)

- [ ] **Step 1: Write failing service tests**

~~~java
@Test
void createRejectsCrossDomainCategoryReferences() {
    when(scopeDao.selectActiveCategoryIds("domain-1", List.of("c-1", "c-2")))
        .thenReturn(List.of("c-1"));
    IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
        () -> service.resolveOrCreate("tenant-1", "domain-1", null,
            scope("CATEGORY", List.of("c-1", "c-2"), List.of()), "user-1"));
    assertEquals("分类范围包含无效或不属于当前领域的项", error.getMessage());
    verify(scopeDao, never()).insert(any());
}

@Test
void unchangedExistingRuleIsReused() {
    when(scopeDao.selectById("tenant-1", "scope-1")).thenReturn(existingScope());
    when(scopeDao.selectItems(List.of("scope-1"))).thenReturn(existingItems());
    TechRiskScopeVo result = service.resolveOrCreate("tenant-1", "domain-1", "scope-1",
        scope("CATEGORY", List.of("c-1"), List.of()), "user-1");
    assertEquals("scope-1", result.getId());
    verify(scopeDao, never()).insert(any());
}

@Test
void sceneResolutionIgnoresInactiveReferencesAndDeduplicatesObjects() {
    prepareSceneScope("scope-1", "s-active", "s-inactive");
    when(scopeDao.selectObjectsByScenes("domain-1", List.of("s-active", "s-inactive")))
        .thenReturn(List.of(object("o-1"), object("o-1"), object("o-2")));
    assertEquals(List.of("o-1", "o-2"), service.resolveObjects(
        "tenant-1", "domain-1", "scope-1").stream().map(TechRiskObject::getId).toList());
}
~~~

Add separate cases for ALL creating no items and requerying current objects each call, changed rules creating a new scope, missing/cross-tenant/cross-domain scopes failing, batch reference validation, and queryByType assembling items with one selectItems call.

- [ ] **Step 2: Run RED**

~~~bash
env JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home PATH=/opt/homebrew/opt/openjdk@17/bin:/opt/homebrew/bin:/usr/local/bin:/usr/bin:/bin:/usr/sbin:/sbin mvn -f webapi/koca-tech-risk/pom.xml -Dtest=TechRiskScopeServiceImplTest test
~~~

Expected: compilation fails because scope DAO/service interfaces are absent.

- [ ] **Step 3: Implement minimal DAO/service**

resolveOrCreate first loads and tenant/domain-checks an optional existing scope, returning it only when sameRule(input) is true. Otherwise it creates a new root, validates all requested category or scene IDs in one active-domain query, allocates all item IDs once, inserts the root and items in one transaction, and returns TechRiskScopeVo. queryByIds loads roots once and all items once. Mapper resolution queries select active objects and active categories; scene resolution also requires active scenes and SELECT DISTINCT. Java deduplicates object IDs in stable order.

- [ ] **Step 4: Run GREEN**

Repeat Step 2. Expected: all scope service tests pass.

- [ ] **Step 5: Commit**

~~~bash
git add -- webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/dao/TechRiskScopeDao.java webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskScopeDao.xml webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/TechRiskScopeService.java webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskScopeServiceImpl.java webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskScopeServiceImplTest.java
git commit -m "AIGC后端：feat(科技风险)：统一解析运行范围规则"
~~~

### Task 3: Cut persistence over to SCOPE_ID

**Files:**
- Create: webapi/koca-tech-risk/src/main/resources/db/migration/V1_0_0_20260821_210000__unify_run_scope_chenpengyang.sql
- Create: webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/dao/TechRiskUnifiedScopePersistenceContractTest.java
- Modify: webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskRunBatch.java
- Modify: webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskSchedule.java
- Modify: webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskRunDao.xml
- Modify: webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskScheduleDao.xml

**Interfaces:**
- Consumes: scope IDs from Task 2.
- Produces: TechRiskRunBatch.scopeId, TechRiskSchedule.scopeId, and mapper reads/writes using SCOPE_ID only.

- [ ] **Step 1: Write failing persistence contract tests**

~~~java
@Test
void parentMappersUseOnlyScopeId() throws IOException {
    String run = resource("mybatis/techrisk/TechRiskRunDao.xml");
    String schedule = resource("mybatis/techrisk/TechRiskScheduleDao.xml");
    assertFalse(run.contains("SCOPE_IDS"));
    assertFalse(schedule.contains("SCOPE_IDS"));
    assertFalse(run.contains("B.SCOPE_TYPE"));
    assertFalse(schedule.contains("S.SCOPE_TYPE"));
    assertTrue(run.contains("SCOPE_ID"));
    assertTrue(schedule.contains("SCOPE_ID"));
}

@Test
void migrationDeletesLegacyRowsBeforeAddingRequiredScopeIds() throws IOException {
    String sql = resource("db/migration/V1_0_0_20260821_210000__unify_run_scope_chenpengyang.sql");
    assertOrdered(sql, "DELETE FROM TB_M_TR_RUN_SCORE", "DELETE FROM TB_M_TR_RUN_OBJECT",
        "DELETE FROM TB_M_TR_RUN_BATCH", "DELETE FROM TB_M_TR_SCHEDULE");
    assertTrue(sql.contains("CREATE TABLE TB_M_TR_SCOPE"));
    assertTrue(sql.contains("CREATE TABLE TB_M_TR_SCOPE_ITEM"));
    assertTrue(sql.contains("ADD SCOPE_ID VARCHAR(32) NOT NULL"));
    assertTrue(sql.contains("DROP COLUMN SCOPE_IDS"));
}
~~~

- [ ] **Step 2: Run RED**

~~~bash
env JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home PATH=/opt/homebrew/opt/openjdk@17/bin:/opt/homebrew/bin:/usr/local/bin:/usr/bin:/bin:/usr/sbin:/sbin mvn -f webapi/koca-tech-risk/pom.xml -Dtest=TechRiskUnifiedScopePersistenceContractTest test
~~~

Expected: mapper assertions fail and migration is absent.

- [ ] **Step 3: Implement migration and mapping changes**

The approved destructive migration must contain this ordered core:

~~~sql
DELETE FROM TB_M_TR_RUN_SCORE;
DELETE FROM TB_M_TR_RUN_OBJECT;
DELETE FROM TB_M_TR_RUN_BATCH;
DELETE FROM TB_M_TR_SCHEDULE;

CREATE TABLE TB_M_TR_SCOPE (
    ID VARCHAR(32) NOT NULL,
    TENANT_ID VARCHAR(32) NOT NULL,
    DOMAIN_ID VARCHAR(32) NOT NULL,
    SCOPE_TYPE VARCHAR(16) NOT NULL,
    CREATED_USER_NO VARCHAR(64) NOT NULL,
    GMT_CREATED TIMESTAMP NOT NULL,
    CONSTRAINT PK_TR_SCOPE PRIMARY KEY (ID)
);
CREATE INDEX IDX_TR_SCOPE_QUERY ON TB_M_TR_SCOPE (TENANT_ID, DOMAIN_ID, SCOPE_TYPE);

CREATE TABLE TB_M_TR_SCOPE_ITEM (
    ID VARCHAR(32) NOT NULL,
    SCOPE_ID VARCHAR(32) NOT NULL,
    SCOPE_REF_ID VARCHAR(32) NOT NULL,
    GMT_CREATED TIMESTAMP NOT NULL,
    CONSTRAINT PK_TR_SCOPE_ITEM PRIMARY KEY (ID),
    CONSTRAINT UK_TR_SCOPE_ITEM_REF UNIQUE (SCOPE_ID, SCOPE_REF_ID)
);
CREATE INDEX IDX_TR_SCOPE_ITEM_SCOPE ON TB_M_TR_SCOPE_ITEM (SCOPE_ID);

ALTER TABLE TB_M_TR_RUN_BATCH ADD SCOPE_ID VARCHAR(32) NOT NULL;
ALTER TABLE TB_M_TR_RUN_BATCH DROP COLUMN SCOPE_TYPE;
ALTER TABLE TB_M_TR_RUN_BATCH DROP COLUMN SCOPE_IDS;
ALTER TABLE TB_M_TR_SCHEDULE ADD SCOPE_ID VARCHAR(32) NOT NULL;
ALTER TABLE TB_M_TR_SCHEDULE DROP COLUMN SCOPE_TYPE;
ALTER TABLE TB_M_TR_SCHEDULE DROP COLUMN SCOPE_IDS;
~~~

Replace entity fields and all result-map/select/insert/update/GROUP BY occurrences. Move the three object-resolution queries out of TechRiskRunDao into TechRiskScopeDao.

- [ ] **Step 4: Run GREEN and parse XML**

~~~bash
env JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home PATH=/opt/homebrew/opt/openjdk@17/bin:/opt/homebrew/bin:/usr/local/bin:/usr/bin:/bin:/usr/sbin:/sbin mvn -f webapi/koca-tech-risk/pom.xml -Dtest=TechRiskUnifiedScopePersistenceContractTest test
xmllint --noout webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskScopeDao.xml webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskRunDao.xml webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskScheduleDao.xml
~~~

Expected: tests pass and XML is well formed.

- [ ] **Step 5: Commit**

~~~bash
git add -- webapi/koca-tech-risk/src/main/resources/db/migration/V1_0_0_20260821_210000__unify_run_scope_chenpengyang.sql webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/dao/TechRiskUnifiedScopePersistenceContractTest.java webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskRunBatch.java webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskSchedule.java webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskRunDao.xml webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskScheduleDao.xml
git commit -m "AIGC后端：refactor(科技风险)：切换运行范围关系表存储"
~~~

### Task 4: Integrate manual runs, trials, reruns, and details

**Files:**
- Modify: webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/TechRiskRunService.java
- Modify: webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskRunServiceImpl.java
- Modify: webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/vo/TechRiskRunBatchDetailVo.java
- Modify: webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/dao/TechRiskRunDao.java
- Modify: webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskRunDao.xml
- Test: webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskRunServiceImplTest.java

**Interfaces:**
- Consumes: Task 2 resolveOrCreate/queryById/resolveObjects.
- Produces: batches containing only scopeId; details containing scopeId plus scope; submitSchedule(..., String scopeId, TechRiskRunSubmitVo vo).

- [ ] **Step 1: Write failing run tests**

~~~java
@Test
void submitStoresScopeIdAndSnapshotsEveryResolvedObject() {
    prepareScope("scope-1", List.of(object("o-1"), object("o-2")));
    service.submitInternal(input, null, false, "user-1", "tenant-1");
    verify(runDao).insertBatch(batchCaptor.capture());
    assertEquals("scope-1", batchCaptor.getValue().getScopeId());
    verify(runDao).insertRunObjects(argThat(rows -> rows.size() == 2));
}

@Test
void rerunReusesRuleButResolvesCurrentObjectsAgain() {
    input.setScopeId("scope-1");
    prepareScope("scope-1", List.of(object("new-object")));
    service.submitInternal(input, null, false, "user-1", "tenant-1");
    verify(runDao).insertRunObjects(argThat(rows ->
        "new-object".equals(rows.get(0).getObjectId())));
}

@Test
void emptyResolvedScopeCreatesNoBatch() {
    prepareScope("scope-1", List.of());
    IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
        () -> service.submitInternal(input, null, false, "user-1", "tenant-1"));
    assertEquals("当前范围内没有可运行对象", error.getMessage());
    verify(runDao, never()).insertBatch(any());
}
~~~

Add tests proving trial limits snapshots to ten without modifying the rule and batch detail loads structured scope without CSV parsing.

- [ ] **Step 2: Run RED**

~~~bash
env JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home PATH=/opt/homebrew/opt/openjdk@17/bin:/opt/homebrew/bin:/usr/local/bin:/usr/bin:/bin:/usr/sbin:/sbin mvn -f webapi/koca-tech-risk/pom.xml -Dtest=TechRiskRunServiceImplTest test
~~~

Expected: failures because run service still stores resolved object IDs as CSV.

- [ ] **Step 3: Implement run integration**

After model/time validation, call resolveOrCreate(tenantId, domainId, vo.scopeId, vo.scope, userNo), then resolveObjects using the returned ID. Reject an empty list before batch creation. Trial truncation applies only to snapshots. Set batch.scopeId and delete run-service resolveObjects/distinct/joinIds helpers. Batch detail selects SCOPE_ID, calls scopeService.queryById, sets detail.scope, and retains duration logic.

- [ ] **Step 4: Run GREEN plus neighboring tests**

~~~bash
env JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home PATH=/opt/homebrew/opt/openjdk@17/bin:/opt/homebrew/bin:/usr/local/bin:/usr/bin:/bin:/usr/sbin:/sbin mvn -f webapi/koca-tech-risk/pom.xml -Dtest=TechRiskRunServiceImplTest,TechRiskRunBatchExecutorDynamicRangeTest,TechRiskRunObjectPaginationContractTest test
~~~

Expected: all pass.

- [ ] **Step 5: Commit**

~~~bash
git add -- webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/TechRiskRunService.java webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskRunServiceImpl.java webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/vo/TechRiskRunBatchDetailVo.java webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/dao/TechRiskRunDao.java webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskRunDao.xml webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskRunServiceImplTest.java
git commit -m "AIGC后端：feat(科技风险)：按统一范围生成运行对象快照"
~~~

### Task 5: Integrate schedule save, edit, query, and trigger

**Files:**
- Modify: webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskSchedule.java
- Modify: webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/vo/TechRiskScheduleVo.java
- Modify: webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskScheduleServiceImpl.java
- Modify: webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskScheduleDao.xml
- Test: webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskScheduleServiceImplTest.java

**Interfaces:**
- Consumes: Task 2 scope service and Task 4 scheduled submit overload.
- Produces: schedule response scopeId/scope, immutable replacement on changed rules, and advancement for empty scheduled execution.

- [ ] **Step 1: Write failing schedule tests**

~~~java
@Test
void modifyRetainsAnUnchangedScopeId() {
    when(scopeService.resolveOrCreate("tenant-1", "domain-1", "scope-1", vo.getScope(), "user-1"))
        .thenReturn(scopeVo("scope-1"));
    service.modify(vo);
    verify(scheduleDao).update(argThat(row -> "scope-1".equals(row.getScopeId())));
}

@Test
void modifyReplacesAChangedScopeId() {
    when(scopeService.resolveOrCreate("tenant-1", "domain-1", "scope-1", vo.getScope(), "user-1"))
        .thenReturn(scopeVo("scope-2"));
    service.modify(vo);
    verify(scheduleDao).update(argThat(row -> "scope-2".equals(row.getScopeId())));
}

@Test
void emptyScheduledScopeAdvancesWithoutCreatingABatch() {
    doThrow(new IllegalArgumentException("当前范围内没有可运行对象"))
        .when(runService).submitSchedule(anyString(), anyString(), anyString(), eq("scope-1"), any());
    assertFalse(service.triggerOne(task, NOW));
    verify(scheduleDao).update(argThat(row -> row.getNextRunTime().after(NOW)));
}
~~~

Add tests for add creating scope transactionally, query attaching scopes through one queryByIds call, trigger passing stored scopeId without reconstructing IDs, and missing/cross-domain scope rejection.

- [ ] **Step 2: Run RED**

~~~bash
env JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home PATH=/opt/homebrew/opt/openjdk@17/bin:/opt/homebrew/bin:/usr/local/bin:/usr/bin:/bin:/usr/sbin:/sbin mvn -f webapi/koca-tech-risk/pom.xml -Dtest=TechRiskScheduleServiceImplTest test
~~~

Expected: failures because schedules still serialize/restore CSV.

- [ ] **Step 3: Implement schedule integration**

Add calls resolveOrCreate with null existing ID; modify passes entity.scopeId so an equal rule is reused and a changed rule returns a new ID. Query collects schedule scope IDs and calls queryByIds once. Trigger passes stored scopeId to run service. Catch only the explicit empty-range exception: log scheduleId/scopeId/reason through SLF4J, advance beyond scan time, update with optimistic lock, return false. Other failures retain the existing retry path.

- [ ] **Step 4: Run GREEN with run tests**

~~~bash
env JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home PATH=/opt/homebrew/opt/openjdk@17/bin:/opt/homebrew/bin:/usr/local/bin:/usr/bin:/bin:/usr/sbin:/sbin mvn -f webapi/koca-tech-risk/pom.xml -Dtest=TechRiskScheduleServiceImplTest,TechRiskRunServiceImplTest test
~~~

Expected: both suites pass.

- [ ] **Step 5: Commit**

~~~bash
git add -- webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskSchedule.java webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/vo/TechRiskScheduleVo.java webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskScheduleServiceImpl.java webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskScheduleDao.xml webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskScheduleServiceImplTest.java
git commit -m "AIGC后端：feat(科技风险)：统一定时任务范围引用"
~~~

### Task 6: Switch Vue contracts and rerun flow

**Files:**
- Modify: webapp/src/projects/audit/views/technology-risk-management/model-management/types.ts
- Modify: webapp/src/projects/audit/views/technology-risk-management/model-management/schedule-contract.ts
- Create: webapp/src/projects/audit/views/technology-risk-management/model-management/run-scope-contract.ts
- Modify: webapp/src/projects/audit/views/technology-risk-management/model-management/components/RunBatchDetail.vue
- Modify: webapp/src/projects/audit/views/technology-risk-management/model-management/components/ManualRun.vue
- Modify: webapp/src/projects/audit/views/technology-risk-management/model-management/index.vue
- Test: webapp/tests/unified-run-scope.spec.ts

**Interfaces:**
- Consumes: backend scopeId plus nested scope.
- Produces: schedule requests with nested scope only; rerun submits optional existing scopeId while unchanged.

- [ ] **Step 1: Write failing frontend tests**

~~~typescript
test("maps nested schedule scope without parsing CSV", () => {
  const result = fromScheduleResponse(responseWithScope("scope-1", ["c-1"]));
  expect(result.scopeId).toBe("scope-1");
  expect(result.scope.categoryIds).toEqual(["c-1"]);
});

test("schedule save never sends legacy flat scope fields", () => {
  const request = toScheduleSaveRequest(scheduleValue);
  expect(request.scope).toEqual(scheduleValue.scope);
  expect(request).not.toHaveProperty("scopeIds");
  expect(request).not.toHaveProperty("scopeType");
});

test("rerun keeps scopeId only while the rule is unchanged", () => {
  expect(buildRunRequest(form, originalScope)).toMatchObject({ scopeId: "scope-1" });
  form.scope.categoryIds = ["c-2"];
  expect(buildRunRequest(form, originalScope)).not.toHaveProperty("scopeId");
});
~~~

- [ ] **Step 2: Run RED**

~~~bash
pnpm --dir webapp test:unit --runInBand tests/unified-run-scope.spec.ts
~~~

Expected: failures because schedule mapping parses scopeIds and rerun has no identity helper.

- [ ] **Step 3: Implement structured contracts**

Add TechRiskScopeResponse { id, domainId, type, categoryIds, sceneIds }. Schedule response has scopeId/scope; schedule request has scope only. Run submit has optional scopeId plus scope. Implement pure buildRunRequest(form, originalScope) comparing type and normalized ordered IDs: equal rules retain originalScope.id; changed rules omit scopeId. RunBatchDetail emits scopeId/scope, index carries both to ManualRun, and ManualRun retains an immutable comparison baseline. Remove all model-management CSV range parsing/joining.

- [ ] **Step 4: Run GREEN and build**

~~~bash
pnpm --dir webapp test:unit --runInBand tests/unified-run-scope.spec.ts
pnpm --dir webapp build
~~~

Expected: test and production build pass.

- [ ] **Step 5: Commit**

~~~bash
git add -- webapp/src/projects/audit/views/technology-risk-management/model-management/types.ts webapp/src/projects/audit/views/technology-risk-management/model-management/schedule-contract.ts webapp/src/projects/audit/views/technology-risk-management/model-management/run-scope-contract.ts webapp/src/projects/audit/views/technology-risk-management/model-management/components/RunBatchDetail.vue webapp/src/projects/audit/views/technology-risk-management/model-management/components/ManualRun.vue webapp/src/projects/audit/views/technology-risk-management/model-management/index.vue webapp/tests/unified-run-scope.spec.ts
git commit -m "AIGC前端：feat(科技风险)：接入统一运行范围协议"
~~~

### Task 7: Full verification and legacy-reference scan

**Files:**
- Modify only if verification exposes a defect: files already listed in Tasks 1-6.

**Interfaces:**
- Consumes: all previous tasks.
- Produces: no runtime SCOPE_IDS dependency and passing backend/frontend checks.

- [ ] **Step 1: Scan legacy references**

~~~bash
rg -n "scopeIds|SCOPE_IDS|scopeType|SCOPE_TYPE" webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk webapi/koca-tech-risk/src/main/resources/mybatis/techrisk webapp/src/projects/audit/views/technology-risk-management/model-management
~~~

Expected: no scopeIds/SCOPE_IDS. scopeType/SCOPE_TYPE occurs only inside the unified scope rule, never run-batch or schedule storage.

- [ ] **Step 2: Run focused backend verification**

~~~bash
env JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home PATH=/opt/homebrew/opt/openjdk@17/bin:/opt/homebrew/bin:/usr/local/bin:/usr/bin:/bin:/usr/sbin:/sbin mvn -f webapi/koca-tech-risk/pom.xml -Dtest=TechRiskScopeTest,TechRiskScopeServiceImplTest,TechRiskUnifiedScopePersistenceContractTest,TechRiskRunServiceImplTest,TechRiskScheduleServiceImplTest,TechRiskRunBatchExecutorDynamicRangeTest,TechRiskRunObjectPaginationContractTest test
~~~

Expected: zero failures.

- [ ] **Step 3: Run full backend and XML verification**

~~~bash
env JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home PATH=/opt/homebrew/opt/openjdk@17/bin:/opt/homebrew/bin:/usr/local/bin:/usr/bin:/bin:/usr/sbin:/sbin mvn -f webapi/koca-tech-risk/pom.xml test
xmllint --noout webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskScopeDao.xml webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskRunDao.xml webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskScheduleDao.xml
~~~

If the module configures the SQL-check Maven plugin, also run mvn -f webapi/koca-tech-risk/pom.xml sql-check:check. Expected: all available checks pass.

- [ ] **Step 4: Run frontend regression verification**

~~~bash
pnpm --dir webapp test:unit --runInBand tests/unified-run-scope.spec.ts tests/dynamic-range-bound.spec.ts tests/model-configuration-validation.spec.ts
pnpm --dir webapp build
~~~

Expected: Jest and Vite build pass.

- [ ] **Step 5: Inspect feature-only diffs**

~~~bash
git status --short
git diff --check -- docs/superpowers/plans/2026-08-21-tech-risk-unified-run-scope.md webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk webapi/koca-tech-risk/src/main/resources/mybatis/techrisk webapi/koca-tech-risk/src/main/resources/db/migration webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk webapp/src/projects/audit/views/technology-risk-management/model-management webapp/tests/unified-run-scope.spec.ts
~~~

Expected: no whitespace errors and no unrelated path staged.

- [ ] **Step 6: Commit verification corrections only when needed**

Stage only corrected files already listed above and commit:

~~~bash
git commit -m "AIGC前后端：fix(科技风险)：完善统一运行范围边界校验"
~~~

Skip the commit if verification required no correction.

