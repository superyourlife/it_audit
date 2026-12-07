# 科技风险指标真实数据验证 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 让科技风险指标只有在指定真实对象和时间策略下取得非空、类型正确的值后才进入模型指标池，并在指标失效会影响激活模型时要求客户确认。

**Architecture:** 在指标主表新增独立验证状态，以领域服务集中处理依赖失效、激活模型影响分析和强制修改协议；真实测试复用现有对象、时间策略、指标处理器和公式执行器。前端通过一个真实数据测试弹窗完成对象/策略选择，通过结构化修改结果展示受影响激活版本并二次强制提交。

**Tech Stack:** Java 17、Spring Boot、KOCA Result/统一异常体系、MyBatis XML、Flyway SQL、JUnit 5、Mockito、Vue 3、TypeScript、KOCA-UI、Element Plus、Jest。

**Spec:** `docs/superpowers/specs/2026-08-21-tech-risk-metric-verification-design.md`

## Global Constraints

- `STATE` 只表达启用/作废；`VERIFY_STATUS` 只允许 `PENDING`、`NORMAL`。
- 新增和迁移后的现有指标均为 `PENDING`；首期不持久化验证人、对象、策略、结果或历史。
- 只有真实对象和真实时间策略测试成功、结果非空且类型正确时才能写入 `NORMAL`。
- 手工模拟值公式试算不能修改验证状态。
- 修改代码、数据类型、来源类型、处理类或公式内容会失效；名称、说明、分类变化不会失效。
- 依赖指标失效时，直接或间接依赖它的启用运算指标级联为 `PENDING`。
- 作废或退回待验证影响 `ACTIVE` 模型版本时，未携带 `force=true` 不得写数据库。
- 模型指标池、草稿保存、校验、发布和激活只接受 `STATE='1' AND VERIFY_STATUS='NORMAL'` 的指标。
- 不记录原始指标值日志；保留工作区现有非本任务改动。

---

### Task 1: 指标验证状态与数据库映射

**Files:**
- Create: `webapi/koca-tech-risk/src/main/resources/db/migration/V1_0_0_20260821_113500__add_metric_verify_status_chenpengyang.sql`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskMetric.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/kocavo/TechRiskMetricQueryVo.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/dao/TechRiskMetricDao.java`
- Modify: `webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskMetricDao.xml`
- Test: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskMetricVerificationStateTest.java`

**Interfaces:**
- Produces: `TechRiskMetric.verifyStatus:String`, `isVerified():boolean`, `markPending(String)`, `markNormal(String)` and `TechRiskMetricQueryVo.verifyStatus:String`.
- Produces: `TechRiskMetricDao.updateVerifyStatus(TechRiskMetric):int` and `updateVerifyStatuses(List<TechRiskMetric>):int`.

- [ ] **Step 1: Write failing entity tests**

```java
@Test
void newMetricStartsPendingEvenWhenClientSubmitsActiveState() {
    TechRiskMetricAddVo input = validFixedMetric();
    TechRiskMetric metric = TechRiskMetric.createFrom(input, "U1", idGenerator);
    assertEquals("PENDING", metric.getVerifyStatus());
}

@Test
void markNormalAndPendingAdvanceTheAuditState() {
    TechRiskMetric metric = existingMetric("PENDING");
    metric.markNormal("U2");
    assertTrue(metric.isVerified());
    metric.markPending("U3");
    assertEquals("PENDING", metric.getVerifyStatus());
}
```

- [ ] **Step 2: Run the focused test and confirm RED**

Run: `mvn -f webapi/koca-tech-risk/pom.xml -Dtest=TechRiskMetricVerificationStateTest test`

Expected: compilation fails because `verifyStatus`, `markNormal`, and `markPending` do not exist.

- [ ] **Step 3: Add the migration and entity state API**

```sql
ALTER TABLE TB_M_TR_METRIC
    ADD VERIFY_STATUS VARCHAR(16) DEFAULT 'PENDING' NOT NULL;

UPDATE TB_M_TR_METRIC
SET VERIFY_STATUS = 'PENDING';
```

Add `verifyStatus` to `TechRiskMetric`, force `PENDING` in `createFrom`, and implement state transitions that set modifier and modification time without accepting client-provided verification state.

- [ ] **Step 4: Extend query and MyBatis mappings**

Map `VERIFY_STATUS` in `MetricMap`, `metricColumns`, insert/update SQL and add this query condition:

```xml
<if test="query.verifyStatus != null and query.verifyStatus != ''">
  AND M.VERIFY_STATUS = #{query.verifyStatus}
</if>
```

Declare optimistic-lock updates:

```java
int updateVerifyStatus(@Param("entity") TechRiskMetric entity);
int updateVerifyStatuses(@Param("list") List<TechRiskMetric> metrics);
```

- [ ] **Step 5: Run entity tests and XML checks**

Run: `mvn -f webapi/koca-tech-risk/pom.xml -Dtest=TechRiskMetricVerificationStateTest test`

Expected: PASS.

Run: `xmllint --noout webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskMetricDao.xml`

Expected: no output and exit code 0.

- [ ] **Step 6: Commit the state foundation**

Stage only the Task 1 files and use `aigc-git-commit` with type `feat`, module `科技风险`, and verification text matching the commands actually run.

---

### Task 2: 依赖失效与激活模型影响确认

**Files:**
- Create: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/vo/TechRiskMetricImpactVo.java`
- Create: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/vo/TechRiskMetricMutationResultVo.java`
- Create: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/TechRiskMetricDependencyService.java`
- Create: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskMetricDependencyServiceImpl.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/kocavo/TechRiskMetricModifyVo.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/kocavo/TechRiskMetricDelVo.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/dao/TechRiskModelVersionDao.java`
- Modify: `webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskModelVersionDao.xml`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/TechRiskMetricService.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskMetricServiceImpl.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/controller/TechRiskMetricController.java`
- Test: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskMetricDependencyServiceImplTest.java`
- Test: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskMetricMutationTest.java`

**Interfaces:**
- Consumes: Task 1 verification state and optimistic-lock DAO methods.
- Produces: `resolveInvalidatedMetrics(String domainId, TechRiskMetric changed):List<TechRiskMetric>`.
- Produces: `queryActiveVersionImpacts(List<String> metricIds):List<TechRiskMetricImpactVo>`.
- Produces: `modify(TechRiskMetricModifyVo):TechRiskMetricMutationResultVo` and `remove(TechRiskMetricDelVo):TechRiskMetricMutationResultVo`.
- `TechRiskMetricMutationResultVo` fields: `changed:boolean`, `confirmationRequired:boolean`, `impacts:List<TechRiskMetricImpactVo>`.

- [ ] **Step 1: Write failing dependency tests**

```java
@Test
void invalidatesDirectAndTransitiveFormulaDependents() {
    when(metricDao.selectActiveByDomain("D1")).thenReturn(List.of(fixed("A"), formula("B", "A+1"), formula("C", "B*2")));
    List<TechRiskMetric> result = service.resolveInvalidatedMetrics("D1", fixed("A"));
    assertEquals(Set.of("B", "C"), result.stream().map(TechRiskMetric::getMetricCode).collect(toSet()));
}

@Test
void ignoresUnrelatedFormulaMetrics() {
    when(metricDao.selectActiveByDomain("D1")).thenReturn(List.of(fixed("A"), fixed("X"), formula("Y", "X+1")));
    assertTrue(service.resolveInvalidatedMetrics("D1", fixed("A")).isEmpty());
}
```

- [ ] **Step 2: Run dependency tests and confirm RED**

Run: `mvn -f webapi/koca-tech-risk/pom.xml -Dtest=TechRiskMetricDependencyServiceImplTest test`

Expected: compilation fails because the dependency service is absent.

- [ ] **Step 3: Implement dependency traversal and active-version impact query**

Use `TechRiskMetricFormulaRules.extractReferences` to build a reverse dependency graph by normalized metric code. Add a MyBatis query joining `TB_M_TR_MODEL_METRIC`, `TB_M_TR_MODEL_VER`, and `TB_M_TR_MODEL`, restricted to `VERSION_STATE='ACTIVE'` and `METRIC_ID IN (...)`, returning model/version/affected metric display fields.

- [ ] **Step 4: Write failing mutation protocol tests**

```java
@Test
void modifyReturnsImpactWithoutWritingWhenConfirmationIsRequired() {
    when(versionDao.selectActiveMetricImpacts(List.of("M1"))).thenReturn(List.of(impact("模型A", "1.0")));
    TechRiskMetricMutationResultVo result = service.modify(changedHandler(false));
    assertTrue(result.isConfirmationRequired());
    verify(metricDao, never()).update(any());
}

@Test
void forcedModifyRechecksImpactAndPersistsPendingState() {
    TechRiskMetricMutationResultVo result = service.modify(changedHandler(true));
    assertTrue(result.isChanged());
    verify(versionDao).selectActiveMetricImpacts(anyList());
    verify(metricDao).update(any());
    verify(metricDao).updateVerifyStatuses(anyList());
}
```

- [ ] **Step 5: Implement two-phase modify/delete results**

Add `Boolean force` to both request objects with helper `isForced()`. Compare normalized old/new values of `metricCode`, `dataType`, `sourceType`, `handlerCode`, and `formulaContent`; set the target and reverse dependencies to `PENDING` only when these fields change. Before any write, query impacts for the complete invalidated ID set. Return confirmation without mutation when impacts exist and `force` is false; re-run the same query and use optimistic locks when forced.

- [ ] **Step 6: Run focused mutation and dependency tests**

Run: `mvn -f webapi/koca-tech-risk/pom.xml -Dtest=TechRiskMetricDependencyServiceImplTest,TechRiskMetricMutationTest,TechRiskMetricServiceImplTest test`

Expected: PASS.

- [ ] **Step 7: Commit dependency and impact behavior**

Stage only Task 2 files and commit through `aigc-git-commit` with the actual verification result.

---

### Task 3: 真实对象和时间策略指标测试服务

**Files:**
- Create: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/kocavo/TechRiskMetricDataTestVo.java`
- Create: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/vo/TechRiskMetricDataTestResultVo.java`
- Create: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/TechRiskMetricDataTestService.java`
- Create: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskMetricDataTestServiceImpl.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/TechRiskObjectService.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/TechRiskTimeStrategyService.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/TechRiskMetricService.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/controller/TechRiskMetricController.java`
- Test: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskMetricDataTestServiceImplTest.java`

**Interfaces:**
- Consumes: Task 1 state update; existing `TechRiskMetricHandler.batchLoad`, `TechRiskMetricFormulaEvaluator`, and `TechRiskTimeStrategyService.calculate`.
- Produces: `testData(TechRiskMetricDataTestVo):TechRiskMetricDataTestResultVo`.
- Request fields: `metricId:String`, `objectId:String`, `timeStrategyId:String`, `revision:Integer`.
- Result fields: `metricId:String`, `dataType:String`, `rawValue:String`, `verifyStatus:String`, `revision:Integer`.

- [ ] **Step 1: Write failing fixed-metric tests**

```java
@Test
void fixedMetricBecomesNormalOnlyForNonBlankTypedValue() {
    handlerReturns(value("O1", "M_CODE", "NUMBER", "12.50"));
    TechRiskMetricDataTestResultVo result = service.testData(request("M1", "O1", "T1", 3));
    assertEquals("12.50", result.getRawValue());
    assertEquals("NORMAL", result.getVerifyStatus());
    verify(metricDao).updateVerifyStatus(argThat(TechRiskMetric::isVerified));
}

@ParameterizedTest
@NullAndEmptySource
@ValueSource(strings = {"   "})
void fixedMetricRejectsEmptyValue(String rawValue) {
    handlerReturns(value("O1", "M_CODE", "NUMBER", rawValue));
    assertThrows(IllegalArgumentException.class, () -> service.testData(request("M1", "O1", "T1", 3)));
    verify(metricDao, never()).updateVerifyStatus(any());
}
```

- [ ] **Step 2: Run fixed tests and confirm RED**

Run: `mvn -f webapi/koca-tech-risk/pom.xml -Dtest=TechRiskMetricDataTestServiceImplTest test`

Expected: compilation fails because data-test request/service/result types are absent.

- [ ] **Step 3: Implement authoritative resource loading and time resolution**

Expose service-level `queryById` methods for object and time strategy instead of accessing their DAOs. Validate all resources are active and share a domain. Resolve dynamic, point, and range strategies with the same branching used by `TechRiskRunBatchExecutorImpl.resolveTimeRange`.

- [ ] **Step 4: Implement fixed value loading and strict type validation**

Call one registered handler with one object and one metric. Select the exact object/metric response. Validate with `new BigDecimal(trimmed)` for `NUMBER`, case-insensitive exact `true|false` for `BOOLEAN`, and nonblank content for `STRING`. Only after validation call `markNormal` and `updateVerifyStatus`; if the optimistic-lock update count is not 1, throw `指标已被其他用户修改，请刷新后重试`.

- [ ] **Step 5: Add failing formula tests**

```java
@Test
void formulaMetricLoadsRealLeafValuesAndEvaluatesTopologically() {
    useMetrics(fixedNormal("A"), formulaNormal("B", "A+1"), formulaPending("C", "B*2"));
    handlerReturns(value("O1", "A", "NUMBER", "4"));
    TechRiskMetricDataTestResultVo result = service.testData(request("C_ID", "O1", "T1", 7));
    assertEquals("10", result.getRawValue());
}

@Test
void formulaMetricRejectsPendingDependencyBeforeCallingHandler() {
    useMetrics(fixedPending("A"), formulaPending("C", "A+1"));
    IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
        () -> service.testData(request("C_ID", "O1", "T1", 7)));
    assertTrue(error.getMessage().contains("A"));
    verifyNoInteractions(handler);
}
```

- [ ] **Step 6: Implement formula dependency execution**

Recursively collect formula references from the current metric, require every dependency to be active and `NORMAL`, group leaf fixed metrics by handler, load real values, validate every value, then evaluate formula metrics in topological order with `TechRiskMetricFormulaEvaluator`. Validate the final declared type and update only the requested metric to `NORMAL`.

- [ ] **Step 7: Run full data-test service suite**

Run: `mvn -f webapi/koca-tech-risk/pom.xml -Dtest=TechRiskMetricDataTestServiceImplTest test`

Expected: PASS for fixed success/failure, all three data types, object/strategy domain mismatch, dynamic/point/range strategies, formula recursion, pending dependencies, handler exception, and revision conflict.

- [ ] **Step 8: Commit the real data test service**

Stage only Task 3 files and commit through `aigc-git-commit`.

---

### Task 4: 模型资源服务端防线

**Files:**
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskModelVersionServiceImpl.java`
- Test: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskModelVersionMetricVerificationTest.java`

**Interfaces:**
- Consumes: `TechRiskMetric.verifyStatus` and `TechRiskMetricService.query`.
- Produces: a shared private assertion used by draft save, validation, publish, and activation paths.

- [ ] **Step 1: Write failing resource guard tests**

```java
@Test
void saveDraftRejectsPendingMetric() {
    when(metricService.query(any())).thenReturn(List.of(metric("M1", "1", "PENDING")));
    IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
        () -> service.saveDraft(draftUsing("M1")));
    assertEquals("指标未通过数据获取测试：指标A", error.getMessage());
}

@Test
void activateRechecksCurrentMetricState() {
    when(metricService.query(any())).thenReturn(List.of(metric("M1", "0", "NORMAL")));
    assertThrows(IllegalArgumentException.class, () -> service.activate(activate("MODEL1", "V1")));
}
```

- [ ] **Step 2: Run focused tests and confirm RED**

Run: `mvn -f webapi/koca-tech-risk/pom.xml -Dtest=TechRiskModelVersionMetricVerificationTest test`

Expected: assertions fail because current code only checks existence/domain and publish validation only knows obsolete state.

- [ ] **Step 3: Centralize verified metric checks**

Build a current-resource index once per operation. Require every selected metric to exist, belong to the model domain, be active, and have `NORMAL` verification status. Invoke the same assertion before replacing a draft snapshot, validating/publishing a version, and activating a version. Preserve historical snapshots and do not auto-deactivate active versions.

- [ ] **Step 4: Run model tests**

Run: `mvn -f webapi/koca-tech-risk/pom.xml -Dtest=TechRiskModelVersionMetricVerificationTest test`

Expected: PASS.

- [ ] **Step 5: Commit model guards**

Stage only Task 4 files and commit through `aigc-git-commit`.

---

### Task 5: 前端 API 类型与纯逻辑

**Files:**
- Modify: `webapp/src/projects/audit/views/technology-risk-management/domain-management/api/metric.ts`
- Modify: `webapp/src/projects/audit/views/technology-risk-management/domain-management/metric-management-view.ts`
- Modify: `webapp/src/projects/audit/views/technology-risk-management/model-management/api/index.ts`
- Create: `webapp/src/projects/audit/views/technology-risk-management/domain-management/metric-verification-view.ts`
- Test: `webapp/tests/metric-verification-view.spec.ts`

**Interfaces:**
- Consumes: backend request/result fields from Tasks 2 and 3.
- Produces: `TechRiskMetricVerifyStatus = 'PENDING'|'NORMAL'`, data-test API, mutation result/impact types, and `buildMetricImpactMessage`.

- [ ] **Step 1: Write failing Jest cases**

```ts
it('renders pending independently from lifecycle state', () => {
  expect(metricStatus({ state: '1', verifyStatus: 'PENDING' })).toEqual({ text: '待验证', tagType: 'warning' });
});

it('groups affected metrics under active model versions', () => {
  expect(buildMetricImpactMessage([impact('模型A', 'V1.0', ['A', 'B'])]))
    .toContain('模型A（V1.0）：A、B');
});
```

- [ ] **Step 2: Run Jest and confirm RED**

Run: `cd webapp && npx jest --env=node --runInBand tests/metric-verification-view.spec.ts`

Expected: FAIL because verification types/helpers are absent.

- [ ] **Step 3: Add API contracts and pure helpers**

Add `verifyStatus` to metric/query types; add `testMetricData(body)`, force flags on modify/delete, and `TechRiskMetricMutationResult`. Move status presentation into the pure helper module so component rendering can be tested without mounting KOCA-UI.

- [ ] **Step 4: Restrict the model pool request**

Change the model resource query body to:

```ts
{ domainId, state: '1', verifyStatus: 'NORMAL' }
```

- [ ] **Step 5: Run focused frontend tests and type check**

Run: `cd webapp && npx jest --env=node --runInBand tests/metric-verification-view.spec.ts`

Expected: PASS.

Run: `cd webapp && npx vue-tsc --noEmit`

Expected: exit code 0; if the repository has pre-existing unrelated errors, record them verbatim and run focused TypeScript/Jest verification for changed files.

- [ ] **Step 6: Commit frontend contracts**

Stage only Task 5 files and commit through `aigc-git-commit` with scope `AIGC前端`.

---

### Task 6: 指标维护真实测试与影响确认界面

**Files:**
- Create: `webapp/src/projects/audit/views/technology-risk-management/domain-management/components/MetricDataTestDialog.vue`
- Create: `webapp/src/projects/audit/views/technology-risk-management/domain-management/components/MetricImpactDialog.vue`
- Modify: `webapp/src/projects/audit/views/technology-risk-management/domain-management/components/MetricEditor.vue`
- Modify: `webapp/src/projects/audit/views/technology-risk-management/domain-management/components/MetricManagement.vue`
- Modify: `webapp/src/projects/audit/views/technology-risk-management/domain-management/api/object.ts`
- Modify: `webapp/src/projects/audit/views/technology-risk-management/domain-management/api/time-strategy.ts`
- Test: `webapp/tests/metric-data-test-dialog.spec.ts`

**Interfaces:**
- Consumes: Task 5 APIs and helpers.
- Produces: dialog events `verified`, `confirm`, `cancel`; MetricEditor save loop that retries once with `force=true`.

- [ ] **Step 1: Write failing dialog behavior tests**

```ts
it('requires both object and time strategy before execution', () => {
  expect(validateMetricDataTestSelection('', 'T1')).toBe('请选择测试对象');
  expect(validateMetricDataTestSelection('O1', '')).toBe('请选择时间策略');
});

it('manual formula test never calls the real verification endpoint', async () => {
  await runManualFormulaTest();
  expect(testMetricData).not.toHaveBeenCalled();
});
```

- [ ] **Step 2: Run frontend tests and confirm RED**

Run: `cd webapp && npx jest --env=node --runInBand tests/metric-data-test-dialog.spec.ts`

Expected: FAIL because selection validation and dialogs are absent.

- [ ] **Step 3: Build the real data test dialog**

On open, query active objects and active time strategies for the current domain. Render searchable selects, current metric name/code/status, and result card. Disable execute until both selections exist, call `testMetricData`, emit `verified` on success, and show server errors without changing local status. Label the existing manual modal as “公式模拟试算（不改变验证状态）”.

- [ ] **Step 4: Add lifecycle and verification status UI**

Update the list filter and status column to distinguish `正常`, `待验证`, and `已作废`. Add an explicit “作废” action for active metrics and keep editing separate. New metrics cannot open real testing until saved and assigned an ID.

- [ ] **Step 5: Implement structured impact confirmation**

When modify/delete returns `confirmationRequired=true`, open `MetricImpactDialog` listing model code/name, active version, and affected metric codes. Cancel leaves the editor open and performs no write. Confirm repeats the exact request once with `force=true` and current revision; on success close, refresh metrics, and show a success message.

- [ ] **Step 6: Run focused UI tests**

Run: `cd webapp && npx jest --env=node --runInBand tests/metric-verification-view.spec.ts tests/metric-data-test-dialog.spec.ts`

Expected: PASS for selection validation, status rendering, verification refresh, impact cancel, and force retry.

- [ ] **Step 7: Commit the indicator UI**

Stage only Task 6 files and commit through `aigc-git-commit` with scope `AIGC前端`.

---

### Task 7: 集成验证与回归收口

**Files:**
- Verify: all production and test files introduced or changed by Tasks 1-6.

**Interfaces:**
- Consumes: the complete metric verification flow.
- Produces: verified build/test evidence and no unrelated staged changes.

- [ ] **Step 1: Run backend focused regression**

Run:

```bash
mvn -f webapi/koca-tech-risk/pom.xml \
  -Dtest=TechRiskMetricVerificationStateTest,TechRiskMetricDependencyServiceImplTest,TechRiskMetricMutationTest,TechRiskMetricDataTestServiceImplTest,TechRiskModelVersionMetricVerificationTest,TechRiskMetricServiceImplTest,SecurityOrgMetricHandlerTest \
  test
```

Expected: all selected tests PASS.

- [ ] **Step 2: Validate MyBatis XML and migration content**

Run:

```bash
xmllint --noout \
  webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskMetricDao.xml \
  webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskModelVersionDao.xml
```

Expected: no output and exit code 0.

Run: `rg -n "VERIFY_STATUS|PENDING|NORMAL" webapi/koca-tech-risk/src/main/resources/db/migration webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskMetricDao.xml`

Expected: migration adds and initializes the field, and mapper reads/writes/filters it.

- [ ] **Step 3: Run frontend regression**

Run:

```bash
cd webapp && npx jest --env=node --runInBand \
  tests/metric-code-change.spec.ts \
  tests/metric-verification-view.spec.ts \
  tests/metric-data-test-dialog.spec.ts
```

Expected: all selected tests PASS.

- [ ] **Step 4: Run diff hygiene checks**

Run: `git diff --check`

Expected: no whitespace errors.

Run: `git status --short`

Expected: only task-owned files are staged/modified in addition to the user's pre-existing environment/configuration/build artifacts; do not stage the latter.

- [ ] **Step 5: Perform final code review**

Use `superpowers:requesting-code-review` against the implementation diff. Fix correctness findings, rerun the affected focused tests, then invoke `superpowers:verification-before-completion` before claiming completion.

- [ ] **Step 6: Commit any review-only corrections**

If review produced changes, stage only those task files and commit through `aigc-git-commit`. If no changes were needed, do not create an empty commit.
