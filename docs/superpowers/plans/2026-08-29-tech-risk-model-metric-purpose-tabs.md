# 科技风险模型指标用途分栏配置实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 让指标主档按 MySQL 位运算查询能力，并在同一模型配置页面中以“跑分指标设置 / 统计指标设置”两个页签独立保存同一指标的两条用途快照。

**Architecture:** 指标主档继续使用 `1/2/3` 位掩码表达能力，查询接口使用 `usageMask=1/2` 和 MySQL `&` 运算筛选。模型指标快照只保存单一用途 `1` 或 `2`，同一主档指标可按 `(versionId, metricId, metricUsage)` 保存两条独立记录；前端草稿仍提交一个 `metrics` 数组，但按用途拆分展示与校验。

**Tech Stack:** Java 17、Spring Boot 3、Jakarta Validation、MyBatis XML、Flyway、MySQL、Vue 3、TypeScript、KOCA-UI、Jest、Maven、pnpm。

**Spec:** `docs/superpowers/specs/2026-08-29-tech-risk-model-metric-purpose-tabs-design.md`

## Global Constraints

- 执行前先读取根目录及 `webapp/AGENTS.md`，并保留工作区现有未提交改动；禁止回滚或覆盖 `bootstrap.yml`、环境文件和其他无关文件。
- `TB_M_TR_METRIC.METRIC_USAGE` 只允许 `1/2/3`；`TB_M_TR_MODEL_METRIC.METRIC_USAGE` 只允许 `1/2`。
- `usageMask` 只允许空、`1`、`2`，SQL 必须使用 `(METRIC_USAGE & usageMask) = usageMask`，禁止使用数值相等或 `IN (1,3)` 替代。
- 同一版本、同一指标、同一用途只能有一条模型指标；同一指标的跑分记录与统计记录必须允许同时存在且互不影响。
- 统计记录只保存 `SUM/MATCH_COUNT/RATIO`、单位、`0–8` 小数位和非负展示顺序，不保存权重、空值得分、否决或评分规则。
- 纯统计模型允许保存、校验、发布和版本复制；两个页签合计至少选择一个指标。
- 本计划不实现统计运行、三级聚合、行业关键指标发布或统计结果页面。
- 所有 Java 测试使用 JDK 17；前端使用当前 `pnpm-lock.yaml`，不得升级依赖或重写锁文件。

---

### Task 1: 指标用途位查询协议

**Files:**
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/kocavo/TechRiskMetricQuery.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/kocavo/TechRiskMetricQueryVo.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/kocavo/TechRiskMetricPageQueryVo.java`
- Modify: `webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskMetricDao.xml`
- Create: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/pojo/kocavo/TechRiskMetricUsageQueryValidationTest.java`
- Modify: `webapi/koca-tech-risk/src/test/resources/application-test.yml` only if the existing MyBatis integration test profile requires mapper registration; otherwise leave it unchanged.

**Interfaces:**
- Produces: `Integer TechRiskMetricQuery#getUsageMask()`.
- Produces: request field `usageMask?: 1 | 2` on both full and paged metric queries.
- Produces: mapper predicate `(M.METRIC_USAGE & #{usageMask}) = #{usageMask}`.

- [ ] **Step 1: Write the failing query-validation test**

Create a Jakarta Validator test that derives expected values independently:

```java
class TechRiskMetricUsageQueryValidationTest {
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void acceptsOnlySingleCapabilityMasks() {
        assertTrue(validator.validateValue(TechRiskMetricPageQueryVo.class,
            "usageMask", 1).isEmpty());
        assertTrue(validator.validateValue(TechRiskMetricPageQueryVo.class,
            "usageMask", 2).isEmpty());
        assertFalse(validator.validateValue(TechRiskMetricPageQueryVo.class,
            "usageMask", 0).isEmpty());
        assertFalse(validator.validateValue(TechRiskMetricPageQueryVo.class,
            "usageMask", 3).isEmpty());
    }
}
```

- [ ] **Step 2: Run the test and verify RED**

Run:

```bash
JAVA_HOME=/opt/homebrew/Cellar/openjdk@17/17.0.15/libexec/openjdk.jdk/Contents/Home \
PATH=/opt/homebrew/Cellar/openjdk@17/17.0.15/bin:$PATH \
mvn -Dtest=TechRiskMetricUsageQueryValidationTest test
```

Working directory: `webapi/koca-tech-risk`.

Expected: test compile or validation assertion fails because `usageMask` does not exist.

- [ ] **Step 3: Add the strong query contract**

Add `Integer getUsageMask()` to `TechRiskMetricQuery`. Add the same property to both concrete VOs and validate it with:

```java
@Min(value = 1, message = "指标用途查询条件不合法")
@Max(value = 2, message = "指标用途查询条件不合法")
@ApiModelProperty("用途能力位：1参与评分、2参与统计")
private Integer usageMask;
```

Use nullable `Integer`; do not use primitive `int`, because absence means no用途过滤.

- [ ] **Step 4: Add the MySQL bit predicate to both query paths**

In `selectByQuery` add:

```xml
<if test="query.usageMask != null">
  AND (M.METRIC_USAGE &amp; #{query.usageMask}) = #{query.usageMask}
</if>
```

In `selectPageByQuery` add:

```xml
<if test="usageMask != null">
  AND (M.METRIC_USAGE &amp; #{usageMask}) = #{usageMask}
</if>
```

The XML source must escape `&` as `&amp;`; the SQL received by MySQL remains `&`.

- [ ] **Step 5: Verify GREEN and mapper syntax**

Run the JDK 17 Maven test from Step 2 and:

```bash
xmllint --noout src/main/resources/mybatis/techrisk/TechRiskMetricDao.xml
```

Expected: validation test passes and XML exits `0`.

- [ ] **Step 6: Commit the query boundary**

```bash
git add -- \
  webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/kocavo/TechRiskMetricQuery.java \
  webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/kocavo/TechRiskMetricQueryVo.java \
  webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/kocavo/TechRiskMetricPageQueryVo.java \
  webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskMetricDao.xml \
  webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/pojo/kocavo/TechRiskMetricUsageQueryValidationTest.java
git commit -m "feat(科技风险): 支持按指标用途位查询"
```

### Task 2: 指标管理用途筛选与位展示

**Files:**
- Modify: `webapp/src/projects/audit/views/technology-risk-management/domain-management/api/metric.ts`
- Modify: `webapp/src/projects/audit/views/technology-risk-management/domain-management/metric-usage.ts`
- Modify: `webapp/src/projects/audit/views/technology-risk-management/domain-management/metric-management-view.ts`
- Modify: `webapp/src/projects/audit/views/technology-risk-management/domain-management/components/MetricManagement.vue`
- Modify: `webapp/tests/metric-usage.spec.ts`
- Modify: `webapp/tests/metric-verification-view.spec.ts`

**Interfaces:**
- Consumes: backend `usageMask?: 1 | 2` from Task 1.
- Produces: `TechRiskMetricUsageMask = 1 | 2`.
- Produces: `supportsMetricUsage(usage: TechRiskMetricUsage, mask: TechRiskMetricUsageMask): boolean`.
- Produces: list filter value `"" | 1 | 2` and `usageMask` in `buildMetricPageQuery`.

- [ ] **Step 1: Extend failing frontend tests**

Add literal assertions:

```ts
expect(supportsMetricUsage(1, 1)).toBe(true);
expect(supportsMetricUsage(3, 1)).toBe(true);
expect(supportsMetricUsage(2, 1)).toBe(false);
expect(supportsMetricUsage(2, 2)).toBe(true);
expect(supportsMetricUsage(3, 2)).toBe(true);
expect(supportsMetricUsage(1, 2)).toBe(false);
```

Extend the page-query assertion:

```ts
expect(buildMetricPageQuery({
  domainId: "D1",
  usageMask: 2,
  pageNum: 1,
  pageSize: 10,
})).toMatchObject({ usageMask: 2 });
```

- [ ] **Step 2: Run Jest and verify RED**

Run:

```bash
pnpm exec jest tests/metric-usage.spec.ts tests/metric-verification-view.spec.ts \
  --runInBand --env=node
```

Expected: missing export/property failure.

- [ ] **Step 3: Implement reusable bit helpers and API types**

In `metric.ts` add:

```ts
export type TechRiskMetricUsageMask = 1 | 2;

export interface TechRiskMetricQuery {
  // existing fields
  usageMask?: TechRiskMetricUsageMask;
}
```

In `metric-usage.ts` add:

```ts
export function supportsMetricUsage(
  usage: TechRiskMetricUsage,
  mask: TechRiskMetricUsageMask,
): boolean {
  return (usage & mask) === mask;
}
```

Refactor `metricUsageSelections` to call this helper for both bits. `metricUsageText` may branch on the two helper results, but must not infer selection with `usage === 1` or `usage === 2`.

- [ ] **Step 4: Add the list filter**

Extend `MetricPageQueryInput` and `buildMetricPageQuery` with `usageMask`. In `MetricManagement.vue`, add options:

```ts
const metricUsageOptions = [
  { value: "", label: "全部用途" },
  { value: 1, label: "参与评分" },
  { value: 2, label: "参与统计" },
] as const;
```

Bind a KOCA select beside the status filter. Apply/reset it through the same “draft filter → applied filter → query” flow used by keyword/status, so changing the control does not silently bypass the Query button.

- [ ] **Step 5: Verify GREEN**

Run the Jest command from Step 2. Expected: all tests pass.

- [ ] **Step 6: Commit the indicator-management UI**

```bash
git add -- webapp/src/projects/audit/views/technology-risk-management/domain-management \
  webapp/tests/metric-usage.spec.ts webapp/tests/metric-verification-view.spec.ts
git commit -m "feat(科技风险): 按用途位筛选指标"
```

### Task 3: 模型指标用途与统计快照领域模型

**Files:**
- Create: `webapi/koca-tech-risk/src/main/resources/db/migration/V1_0_0_20260829_180000__add_model_metric_usage_chenpengyang.sql`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskModelMetric.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/kocavo/TechRiskModelMetricSaveVo.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskModelValidationRules.java`
- Create: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskModelMetricPurposeTest.java`
- Modify: adjacent existing validation tests only where fixtures must explicitly set `metricUsage=1`.

**Interfaces:**
- Produces model fields: `Integer metricUsage`, `String statAggType`, `String displayUnit`, `Integer decimalScale`, `Integer statSortNo`.
- Produces behaviors: `isScoreMetric()`, `isStatMetric()`, `normalizeConfiguration()`, purpose-aware `validateConfiguration()`.
- Produces save contract where score-only and stat-only fields are nullable and validated by the domain object.

- [ ] **Step 1: Write failing purpose-domain tests**

Cover three independent mutations:

```java
@Test
void sameMasterMetricCanCreateIndependentScoreAndStatSnapshots() {
    TechRiskModelMetric score = TechRiskModelMetric.create("S", null, "V", scoreSave("M"));
    TechRiskModelMetric stat = TechRiskModelMetric.create("T", null, "V", statSave("M"));
    assertEquals(1, score.getMetricUsage());
    assertEquals(2, stat.getMetricUsage());
    assertNotEquals(score.getId(), stat.getId());
}

@Test
void statSnapshotClearsScoringConfiguration() {
    TechRiskModelMetric stat = TechRiskModelMetric.create("T", null, "V", statSave("M"));
    assertNull(stat.getWeightValue());
    assertNull(stat.getEmptyEnabled());
    assertTrue(stat.getRules().isEmpty());
}

@Test
void pureStatMetricsPassModelValidation() {
    TechRiskValidationResultVo result = TechRiskModelValidationRules.validateDraft(
        "统计模型", "D", "T", null, List.of(validStatMetric()));
    assertTrue(result.isValid(), () -> result.getErrors().toString());
}
```

Also assert invalid aggregate type, blank unit, scale `-1/9`, and negative sort each produce a stable error code.

- [ ] **Step 2: Run the domain test and verify RED**

Run with JDK 17:

```bash
mvn -Dtest=TechRiskModelMetricPurposeTest test
```

Expected: compile failure because purpose/stat fields and behaviors do not exist.

- [ ] **Step 3: Add model/save fields and purpose-aware creation**

Add the five fields to entity and save VO. Change score-specific save fields from `@NotNull/@NotEmpty` to nullable; keep `@Valid` on rules. Add stat field constraints that only enforce shape when a value is present:

```java
@Pattern(regexp = "SUM|MATCH_COUNT|RATIO", message = "统计聚合方式不合法")
private String statAggType;

@Size(max = 32, message = "展示单位不能超过32个字符")
private String displayUnit;

@Min(0) @Max(8)
private Integer decimalScale;

@Min(0)
private Integer statSortNo;
```

Copy all fields in `TechRiskModelMetric.create`, then call `normalizeConfiguration()`.

- [ ] **Step 4: Implement purpose-specific normalization and validation**

Use exact branches:

```java
public boolean isScoreMetric() { return Integer.valueOf(1).equals(metricUsage); }
public boolean isStatMetric() { return Integer.valueOf(2).equals(metricUsage); }

public void normalizeConfiguration() {
    Assert.isTrue(isScoreMetric() || isStatMetric(), "模型指标用途不合法");
    if (isScoreMetric()) {
        statAggType = null;
        displayUnit = null;
        decimalScale = null;
        statSortNo = null;
    } else {
        weightValue = null;
        emptyEnabled = null;
        emptyScore = null;
        emptyColorValue = null;
        emptyVeto = null;
        rules = new ArrayList<>();
    }
}
```

Split `validateConfiguration()` into score validation (existing behavior) and stat validation. For stat validation, require aggregate, nonblank unit, scale `0–8`, and nonnegative sort.

Update `TechRiskModelValidationRules.validateMetric` to delegate by purpose and only run typed scoring-rule checks for score metrics. Keep “at least one metric” at model level.

- [ ] **Step 5: Add the Flyway snapshot migration**

Create the migration with:

```sql
ALTER TABLE TB_M_TR_MODEL_METRIC
    ADD METRIC_USAGE INTEGER DEFAULT 1 NOT NULL,
    ADD STAT_AGG_TYPE VARCHAR(24),
    ADD DISPLAY_UNIT VARCHAR(32),
    ADD DECIMAL_SCALE INTEGER,
    ADD STAT_SORT_NO INTEGER;

UPDATE TB_M_TR_MODEL_METRIC
SET METRIC_USAGE = 1;

CREATE UNIQUE INDEX UK_TR_MODEL_METRIC_USAGE
    ON TB_M_TR_MODEL_METRIC (VERSION_ID, METRIC_ID, METRIC_USAGE);
```

Before finalizing the migration, inspect the actual DDL in the target database with:

```sql
SHOW CREATE TABLE TB_M_TR_MODEL_METRIC;
```

If any of `WEIGHT_VALUE`, `EMPTY_ENABLED`, `EMPTY_VETO` are `NOT NULL`, append `ALTER TABLE ... MODIFY ... NULL` using the exact existing column type from `SHOW CREATE TABLE`; do not guess or change numeric precision. Record the inspected DDL in the task handoff, not in repository source.

- [ ] **Step 6: Verify GREEN and regression**

Run:

```bash
mvn -Dtest=TechRiskModelMetricPurposeTest,TechRiskModelDynamicRangeValidationTest,TechRiskModelConfigurationFormulaValidationTest test
```

Expected: all purpose and existing scoring validation tests pass under JDK 17.

- [ ] **Step 7: Commit the model purpose foundation**

```bash
git add -- webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo \
  webapi/koca-tech-risk/src/main/resources/db/migration/V1_0_0_20260829_180000__add_model_metric_usage_chenpengyang.sql \
  webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/pojo
git commit -m "feat(科技风险): 建立模型指标用途快照"
```

### Task 4: 模型草稿保存与版本复制

**Files:**
- Modify: `webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskModelVersionDao.xml`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskModelVersionServiceImpl.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/kocavo/TechRiskModelDraftSaveVo.java`
- Create: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskModelMetricPurposeSnapshotTest.java`
- Modify: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskModelVersionMetricVerificationTest.java`

**Interfaces:**
- Consumes: entity/save fields and purpose behaviors from Task 3.
- Produces: mapper persistence of all purpose/stat fields.
- Produces: service validation key `metricId + "\u0000" + metricUsage`.
- Produces: current master capability checks through `TechRiskMetricUsage.supportsScore/supportsStat`.

- [ ] **Step 1: Write failing service tests**

Add tests for:

```java
@Test
void acceptsSameMetricOncePerPurpose() {
    TechRiskModelDraftSaveVo draft = draft(scoreSave("M1"), statSave("M1"));
    assertDoesNotThrow(() -> invokeValidateReferencedResources(draft,
        masterMetric("M1", 3)));
}

@Test
void rejectsDuplicateMetricWithinSamePurpose() {
    TechRiskModelDraftSaveVo draft = draft(scoreSave("M1"), scoreSave("M1"));
    IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
        () -> invokeValidateReferencedResources(draft, masterMetric("M1", 3)));
    assertEquals("模型指标重复：指标A（参与评分）", error.getMessage());
}

@Test
void rejectsPurposeNotSupportedByMasterMetric() {
    IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
        () -> invokeValidateReferencedResources(draft(statSave("M1")),
            masterMetric("M1", 1)));
    assertEquals("指标不支持参与统计：指标A", error.getMessage());
}
```

Add a snapshot round-trip test that verifies `metricUsage=2`, `statAggType=RATIO`, unit `%`, scale `2`, sort `3` survive entity creation, mapper-shaped load, and clone conversion.

- [ ] **Step 2: Run service tests and verify RED**

Run:

```bash
mvn -Dtest=TechRiskModelMetricPurposeSnapshotTest,TechRiskModelVersionMetricVerificationTest test
```

Expected: assertions fail because duplicate keys use only `metricId`, capabilities are unchecked, and mapper fields are absent.

- [ ] **Step 3: Update mapper select/insert contracts**

Add `METRIC_USAGE metricUsage, STAT_AGG_TYPE statAggType, DISPLAY_UNIT displayUnit, DECIMAL_SCALE decimalScale, STAT_SORT_NO statSortNo` to `selectMetrics`.

Add the same columns/properties to `insertMetrics`. Order loaded rows with:

```sql
ORDER BY METRIC_USAGE, COALESCE(STAT_SORT_NO, SORT_NO), SORT_NO, ID
```

Do not query score rules for stat records. `loadMetrics` may still fetch rules using all model metric IDs, but stat records must receive an empty list and must never generate inserts in `replaceSnapshot`.

- [ ] **Step 4: Enforce duplicate and capability rules in the service**

In `validateReferencedResources` create a `Set<String>` using:

```java
String key = metric.getMetricId() + "\u0000" + metric.getMetricUsage();
Assert.isTrue(keys.add(key), "模型指标重复：" + metric.getMetricName()
    + (Integer.valueOf(1).equals(metric.getMetricUsage()) ? "（参与评分）" : "（参与统计）"));
```

After resolving the current master metric, require:

```java
if (Integer.valueOf(1).equals(metric.getMetricUsage())) {
    Assert.isTrue(TechRiskMetricUsage.supportsScore(resource.getMetricUsage()),
        "指标不支持参与评分：" + resource.getMetricName());
} else if (Integer.valueOf(2).equals(metric.getMetricUsage())) {
    Assert.isTrue(TechRiskMetricUsage.supportsStat(resource.getMetricUsage()),
        "指标不支持参与统计：" + resource.getMetricName());
} else {
    throw new IllegalArgumentException("模型指标用途不合法");
}
```

Repeat the same current-capability check during publish/activate via `assertCurrentMetricResources`.

- [ ] **Step 5: Make snapshot replacement and clone purpose-aware**

Compute rule count from score records only, create/insert rules only for `isScoreMetric()`, and copy the five new fields in `cloneSnapshot`. Keep each source record independent; never merge records by `metricId`.

Remove unconditional Bean Validation that makes pure-stat draft `totalScore` mandatory. Keep `timeStrategyId` mandatory because both score and stat handlers need a data-time context.

- [ ] **Step 6: Verify GREEN and XML**

Run the tests from Step 2 plus:

```bash
xmllint --noout src/main/resources/mybatis/techrisk/TechRiskModelVersionDao.xml
```

Expected: tests and XML pass.

- [ ] **Step 7: Commit snapshot persistence**

```bash
git add -- webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk \
  webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskModelVersionDao.xml \
  webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl
git commit -m "feat(科技风险): 独立保存跑分与统计指标"
```

### Task 5: 前端草稿用途类型与纯统计校验

**Files:**
- Modify: `webapp/src/projects/audit/views/technology-risk-management/model-management/types.ts`
- Modify: `webapp/src/projects/audit/views/technology-risk-management/model-management/metric-query.ts`
- Modify: `webapp/src/projects/audit/views/technology-risk-management/model-management/api/index.ts`
- Modify: `webapp/src/projects/audit/views/technology-risk-management/model-management/draft-normalization.ts`
- Modify: `webapp/src/projects/audit/views/technology-risk-management/model-management/model-validation.ts`
- Modify: `webapp/tests/model-metric-query.spec.ts`
- Modify: `webapp/tests/model-configuration-validation.spec.ts`
- Create: `webapp/tests/model-metric-purpose-draft.spec.ts`

**Interfaces:**
- Produces: `TechRiskModelMetricPurpose = 1 | 2` and `TechRiskStatAggType`.
- Produces: `buildModelMetricQuery(domainId: string, usageMask: 1 | 2)`.
- Produces: `queryModelMetrics(domainId: string, usageMask: 1 | 2)`.
- Produces: purpose-aware normalization preserving two records with the same `metricId`.

- [ ] **Step 1: Write failing query, normalization, and validation tests**

Query literals:

```ts
expect(buildModelMetricQuery("D1", 1)).toEqual({
  domainId: "D1", state: "1", verifyStatus: "NORMAL", usageMask: 1,
});
expect(buildModelMetricQuery("D1", 2)).toEqual({
  domainId: "D1", state: "1", verifyStatus: "NORMAL", usageMask: 2,
});
```

Normalization literal: input two records with `metricId: "M1"`, usages `1/2`; output length remains `2`, score rules remain only on usage `1`, and stat fields remain only on usage `2`.

Pure-stat validation literal:

```ts
const result = validateModelConfiguration({
  ...baseDraft,
  ratingStandardId: undefined,
  totalScore: undefined,
  metrics: [{
    metricId: "M1", metricUsage: 2, metricCode: "STAT", metricName: "统计指标",
    dataType: "NUMBER", sortNo: 1, statAggType: "SUM", displayUnit: "家",
    decimalScale: 0, statSortNo: 0, rules: [],
  }],
});
expect(result).toEqual({ valid: true, errors: [], warnings: [] });
```

- [ ] **Step 2: Run Jest and verify RED**

Run:

```bash
pnpm exec jest tests/model-metric-query.spec.ts \
  tests/model-configuration-validation.spec.ts \
  tests/model-metric-purpose-draft.spec.ts --runInBand --env=node
```

Expected: type/export and validation failures.

- [ ] **Step 3: Extend model types and queries**

Change `TechRiskModelMetricDraft` score fields to optional and add:

```ts
export type TechRiskModelMetricPurpose = 1 | 2;
export type TechRiskStatAggType = "SUM" | "MATCH_COUNT" | "RATIO";

metricUsage: TechRiskModelMetricPurpose;
statAggType?: TechRiskStatAggType;
displayUnit?: string;
decimalScale?: number;
statSortNo?: number;
```

Make `rules` required but allow an empty array. Change `queryModelMetrics` and `buildModelMetricQuery` to require a usage mask; every caller must pass `1` or `2` explicitly.

- [ ] **Step 4: Normalize by purpose without merging identities**

In `normalizeDraftForEdit`, normalize score flags/colors only for `metricUsage===1`; normalize stat records with `rules: []` and no score defaults. In `normalizeDraftForSave`, calculate score `sortNo` and stat `statSortNo` independently by filtering each purpose first; preserve both entries with the same `metricId`.

- [ ] **Step 5: Split local validation by purpose**

In `validateModelConfiguration`, keep global required checks and “at least one metric”. For each metric:

```ts
if (metric.metricUsage === 1) validateScoreMetric(metric);
else if (metric.metricUsage === 2) validateStatMetric(metric);
else issue("METRIC_USAGE_INVALID", `${metric.metricName} 的用途不合法`, metric);
```

`validateStatMetric` emits `STAT_AGG_REQUIRED`, `STAT_UNIT_REQUIRED`, `STAT_SCALE_INVALID`, or `STAT_SORT_INVALID`. Only require/validate total score and rating-related local state when at least one score metric exists.

- [ ] **Step 6: Verify GREEN**

Run the Jest command from Step 2. Expected: all tests pass.

- [ ] **Step 7: Commit frontend draft contracts**

```bash
git add -- webapp/src/projects/audit/views/technology-risk-management/model-management \
  webapp/tests/model-metric-query.spec.ts \
  webapp/tests/model-configuration-validation.spec.ts \
  webapp/tests/model-metric-purpose-draft.spec.ts
git commit -m "feat(科技风险): 扩展模型指标用途草稿协议"
```

### Task 6: 模型配置双页签与统计编辑器

**Files:**
- Modify: `webapp/src/projects/audit/views/technology-risk-management/model-management/components/ModelEditor.vue`
- Modify: `webapp/src/projects/audit/views/technology-risk-management/model-management/components/MetricPoolTree.vue`
- Create: `webapp/src/projects/audit/views/technology-risk-management/model-management/components/StatMetricEditor.vue`
- Modify: `webapp/src/projects/audit/views/technology-risk-management/model-management/components/ModelVersionDetailDialog.vue`
- Create: `webapp/src/projects/audit/views/technology-risk-management/model-management/model-purpose-tabs.ts`
- Create: `webapp/tests/model-purpose-tabs.spec.ts`

**Interfaces:**
- Consumes: purpose-aware query/types/normalization from Task 5.
- Produces: `splitMetricsByPurpose(metrics)` and `mergePurposeMetrics(scoreMetrics, statMetrics)`.
- Produces: `StatMetricEditor` props `{ metrics, readonly? }` and events `remove`, `change`.

- [ ] **Step 1: Write failing independent-page-state tests**

Test pure functions rather than source text:

```ts
const master = { metricId: "M1", metricCode: "A", metricName: "指标A", dataType: "NUMBER" };
const score = createScoreMetric(master);
const stat = createStatMetric(master);

expect(mergePurposeMetrics([score], [stat])).toEqual([score, stat]);
expect(splitMetricsByPurpose([score, stat])).toEqual({
  scoreMetrics: [score],
  statMetrics: [stat],
});
expect(mergePurposeMetrics([], [stat])).toEqual([stat]);
```

Also test default stat config exactly: `SUM`, empty unit, scale `0`, and next stat sort number.

- [ ] **Step 2: Run Jest and verify RED**

Run:

```bash
pnpm exec jest tests/model-purpose-tabs.spec.ts --runInBand --env=node
```

Expected: helper module/functions are missing.

- [ ] **Step 3: Implement purpose state helpers**

Create pure functions that distinguish records by `metricUsage`, never by `metricId` alone. The score factory sets `metricUsage: 1` and default score rules. The stat factory sets:

```ts
{
  metricUsage: 2,
  statAggType: "SUM",
  displayUnit: "",
  decimalScale: 0,
  statSortNo,
  rules: [],
}
```

- [ ] **Step 4: Load two server-filtered catalogs**

In `ModelEditor.loadResources`, execute `queryModelMetrics(domainId, 1)` and `queryModelMetrics(domainId, 2)` separately in the same `Promise.all`. Keep `scoreCatalog` and `statCatalog`; do not load all metrics and filter locally because the backend bit predicate is part of the contract.

Selected IDs passed to each `MetricPoolTree` must come only from matching-purpose draft records. Toggle/remove handlers must identify a record with both `metricId` and `metricUsage`.

- [ ] **Step 5: Add KOCA tabs and editors**

Place a `kui-tabs` in the existing config area:

```vue
<kui-tabs v-model="activePurposeTab">
  <kui-tab-pane label="跑分指标设置" name="score">
    <div class="config-layout">
      <metric-pool-tree ... />
      <metric-rule-editor ... />
    </div>
  </kui-tab-pane>
  <kui-tab-pane label="统计指标设置" name="stat">
    <div class="config-layout">
      <metric-pool-tree ... />
      <stat-metric-editor ... />
    </div>
  </kui-tab-pane>
</kui-tabs>
```

`StatMetricEditor.vue` groups selected metrics with existing `groupSelectedMetrics` and renders KOCA select/input-number/input controls for aggregate type, unit, scale, and sort. Removing a stat record emits only that record’s `metricId` with purpose `2`.

- [ ] **Step 6: Make basic model fields conditional**

When no score records exist, disable and clear rating standard, and do not require total score. When the first score record is added, restore total score default `100` but do not auto-select a rating standard. Switching domain clears both purpose arrays after the existing confirmation.

- [ ] **Step 7: Render version details by purpose**

In `ModelVersionDetailDialog.vue`, use the same two tabs in readonly mode. Score records go to readonly `MetricRuleEditor`; stat records go to readonly `StatMetricEditor`. Do not merge records sharing a master metric.

- [ ] **Step 8: Verify GREEN and focused regression**

Run:

```bash
pnpm exec jest tests/model-purpose-tabs.spec.ts \
  tests/model-configuration-validation.spec.ts \
  tests/model-metric-query.spec.ts --runInBand --env=node
```

Expected: all pass.

- [ ] **Step 9: Commit the dual-tab UI**

```bash
git add -- webapp/src/projects/audit/views/technology-risk-management/model-management \
  webapp/tests/model-purpose-tabs.spec.ts
git commit -m "feat(科技风险): 分栏配置跑分与统计指标"
```

### Task 7: 全链路回归与交付检查

**Files:**
- Modify only files from Tasks 1–6 when verification exposes a defect.
- Do not alter unrelated failing modules or environment configuration.

**Interfaces:**
- Consumes all prior tasks.
- Produces verified backend/frontend artifact and a clean focused diff.

- [ ] **Step 1: Run complete affected backend tests under JDK 17**

```bash
JAVA_HOME=/opt/homebrew/Cellar/openjdk@17/17.0.15/libexec/openjdk.jdk/Contents/Home \
PATH=/opt/homebrew/Cellar/openjdk@17/17.0.15/bin:$PATH \
mvn -Dtest=TechRiskMetricUsageTest,TechRiskMetricUsageQueryValidationTest,TechRiskModelMetricPurposeTest,TechRiskModelMetricPurposeSnapshotTest,TechRiskModelVersionMetricVerificationTest,TechRiskModelDynamicRangeValidationTest,TechRiskModelConfigurationFormulaValidationTest test
```

Working directory: `webapi/koca-tech-risk`.

Expected: zero failures/errors.

- [ ] **Step 2: Validate all changed mapper XML files**

```bash
xmllint --noout \
  webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskMetricDao.xml \
  webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskModelVersionDao.xml
```

Expected: exit `0`.

- [ ] **Step 3: Run affected frontend tests**

```bash
pnpm exec jest \
  tests/metric-usage.spec.ts \
  tests/metric-verification-view.spec.ts \
  tests/model-metric-query.spec.ts \
  tests/model-configuration-validation.spec.ts \
  tests/model-metric-purpose-draft.spec.ts \
  tests/model-purpose-tabs.spec.ts \
  --runInBand --env=node
```

Working directory: `webapp`.

Expected: zero failed suites/tests. If the default jsdom environment fails on the local optional `canvas` binary, retain `--env=node` for these pure logic tests and report that environment fact.

- [ ] **Step 4: Run frontend type check and production build**

```bash
pnpm run type:check
pnpm run build
```

Expected: both exit `0`. If `vue-tsc` fails before source analysis because installed TypeScript `5.9.x` is incompatible with `vue-tsc 1.8.x`, do not rewrite the lockfile; record the exact toolchain blocker and rely on Jest plus the Vite production build for current-session evidence.

- [ ] **Step 5: Review migration and focused diff**

```bash
git diff --check
git status --short
git diff --stat -- \
  webapi/koca-tech-risk/src/main \
  webapi/koca-tech-risk/src/test \
  webapp/src/projects/audit/views/technology-risk-management \
  webapp/tests \
  docs/superpowers/specs/2026-08-29-tech-risk-model-metric-purpose-tabs-design.md \
  docs/superpowers/plans/2026-08-29-tech-risk-model-metric-purpose-tabs.md
```

Confirm no generated `target/`, `dist/`, bootstrap configuration, `.DS_Store`, logs, PID/port files, or unrelated user changes are staged.

- [ ] **Step 6: Final commit using repository commit conventions**

Before committing, invoke the repository `aigc-git-commit` skill and follow its staging/message rules. Stage only the reviewed files from this feature; do not use `git add .`.

Suggested subject:

```text
AIGC前后端：feat(科技风险)：分栏配置跑分与统计指标
```

Suggested body must report actual verification counts and any type-check environment blocker; do not claim commands that did not pass.
