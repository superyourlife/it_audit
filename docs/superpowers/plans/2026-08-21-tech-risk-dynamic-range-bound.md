# 科技风险模型动态范围边界实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 让数值型指标现有范围规则的上下限支持 `AVG`、`MAX`、`MIN`、`MEDIAN` 聚合表达式，并在本次运行全部所选对象取值完成后解析真实边界再评分。

**Architecture:** 保留 `RANGE` 规则类型和原数值列，新增表达式快照列及受限边界表达式解析器。评分引擎先完成整批对象固定指标与运算指标取值，再按指标计算聚合上下文、解析不可变范围快照，最后逐对象评分；批次执行器改为整批评分、分块持久化，确保统计样本不会被 100 条分块截断。

**Tech Stack:** Java 17、Spring、MyBatis、BigDecimal、JUnit 5、Mockito、Vue 3、TypeScript、KOCA-UI、Jest、Flyway、Vite

**Spec:** `docs/superpowers/specs/2026-08-21-tech-risk-dynamic-range-bound-design.md`

## Global Constraints

- 统计样本严格等于本次运行实际选择的全部对象，包含当前对象自身。
- 空值不参与聚合；非空但无法解析为数值的样本必须报错，禁止静默忽略。
- 仅支持 `AVG`、`MAX`、`MIN`、`MEDIAN`、数字、`+ - * /`、一元正负号和括号；不支持指标代码、字符串和函数。
- 动态上下限仅用于数值型 `RANGE` 规则，现有固定数值、空边界、离散规则和旧版本快照必须兼容。
- 所有数值运算使用 `BigDecimal`；除法采用 12 位小数、`HALF_UP`，最终展示去除无意义尾零。
- `MEDIAN` 偶数样本取中间两个值的算术平均数。
- 配置阶段校验语法，运行阶段解析实际边界并校验倒置、重叠和断档。
- 工作区已有未提交修改属于用户；只编辑和暂存本计划列出的目标文件，遇到重叠修改先读取并保留。

---

### Task 1: 后端受限边界表达式与聚合算法

**Files:**
- Create: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskRangeBoundExpression.java`
- Create: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskMetricAggregateContext.java`
- Create: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskDynamicRangeBoundTest.java`

**Interfaces:**
- Produces: `TechRiskRangeBoundExpression.parse(String expression)`；`evaluate(TechRiskMetricAggregateContext context)`；`isConstant()`；`getConstantValue()`；`getNormalizedExpression()`。
- Produces: `TechRiskMetricAggregateContext.from(Collection<String> rawValues)`；`valueOf(String variable)`；`describeReferenced(Set<String> variables)`。
- Consumes: Java `BigDecimal`，不依赖服务、DAO 或 Spring 容器。

- [ ] **Step 1: 写聚合算法失败测试**

```java
@Test
void calculatesAggregateVariablesAndIgnoresNullValues() {
    TechRiskMetricAggregateContext context = TechRiskMetricAggregateContext.from(
        Arrays.asList("10", null, "20", "40", "50"));
    assertEquals(new BigDecimal("30"), context.valueOf("AVG"));
    assertEquals(new BigDecimal("10"), context.valueOf("MIN"));
    assertEquals(new BigDecimal("50"), context.valueOf("MAX"));
    assertEquals(new BigDecimal("30"), context.valueOf("MEDIAN"));
}

@Test
void calculatesEvenMedianFromMiddlePair() {
    TechRiskMetricAggregateContext context = TechRiskMetricAggregateContext.from(
        List.of("1", "2", "10", "20"));
    assertEquals(new BigDecimal("6"), context.valueOf("MEDIAN"));
}
```

- [ ] **Step 2: 运行聚合测试并确认因类型缺失而失败**

Run:

```bash
env JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home \
PATH=/opt/homebrew/opt/openjdk@17/bin:/opt/homebrew/bin:/usr/local/bin:/usr/bin:/bin:/usr/sbin:/sbin \
mvn -f webapi/koca-tech-risk/pom.xml -Dtest=TechRiskDynamicRangeBoundTest test
```

Expected: test compilation fails because `TechRiskMetricAggregateContext` does not exist.

- [ ] **Step 3: 实现最小聚合上下文**

```java
public final class TechRiskMetricAggregateContext {
    private final Map<String, BigDecimal> values;

    public static TechRiskMetricAggregateContext from(Collection<String> rawValues) {
        List<BigDecimal> samples = rawValues.stream()
            .filter(value -> value != null && !value.trim().isEmpty())
            .map(value -> new BigDecimal(value.trim()))
            .sorted()
            .collect(Collectors.toList());
        // AVG、MIN、MAX、奇偶 MEDIAN 均在这里一次计算。
    }

    public BigDecimal valueOf(String variable) {
        BigDecimal value = values.get(variable.toUpperCase(Locale.ROOT));
        if (value == null) throw new IllegalArgumentException("聚合变量没有有效样本：" + variable);
        return value;
    }
}
```

- [ ] **Step 4: 写表达式解析与执行失败测试**

```java
@Test
void resolvesMedianArithmeticExpression() {
    TechRiskMetricAggregateContext context = TechRiskMetricAggregateContext.from(
        List.of("10", "20", "30"));
    TechRiskRangeBoundExpression expression =
        TechRiskRangeBoundExpression.parse("MEDIAN * 0.5 + 2");
    assertEquals(new BigDecimal("12"), expression.evaluate(context));
    assertEquals("MEDIAN * 0.5 + 2", expression.getNormalizedExpression());
}

@Test
void rejectsMetricCodesFunctionsAndDirectZeroDivision() {
    assertThrows(IllegalArgumentException.class,
        () -> TechRiskRangeBoundExpression.parse("OTHER_METRIC * 2"));
    assertThrows(IllegalArgumentException.class,
        () -> TechRiskRangeBoundExpression.parse("ROUND(AVG, 2)"));
    assertThrows(IllegalArgumentException.class,
        () -> TechRiskRangeBoundExpression.parse("AVG / 0"));
}
```

- [ ] **Step 5: 实现受限递归下降解析器**

```java
public final class TechRiskRangeBoundExpression {
    private static final Set<String> VARIABLES =
        Set.of("AVG", "MAX", "MIN", "MEDIAN");

    public static TechRiskRangeBoundExpression parse(String expression) {
        // Lexer 仅产生 NUMBER、VARIABLE、OPERATOR、LEFT_PAREN、RIGHT_PAREN、END。
        // Parser 按 additive -> multiplicative -> unary -> primary 构建节点。
        // parse 后必须消费 END，并拒绝直接除以常量零。
    }

    public BigDecimal evaluate(TechRiskMetricAggregateContext context) {
        // 除法固定 scale=12、HALF_UP；所有异常转换为明确业务参数错误。
    }
}
```

- [ ] **Step 6: 运行后端表达式测试直至通过**

Run:

```bash
env JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home \
PATH=/opt/homebrew/opt/openjdk@17/bin:/opt/homebrew/bin:/usr/local/bin:/usr/bin:/bin:/usr/sbin:/sbin \
mvn -f webapi/koca-tech-risk/pom.xml -Dtest=TechRiskDynamicRangeBoundTest test
```

Expected: all `TechRiskDynamicRangeBoundTest` tests pass with zero failures.

---

### Task 2: 规则快照字段、Flyway 迁移与旧数据兼容

**Files:**
- Create: `webapi/koca-tech-risk/src/main/resources/db/migration/V1_0_0_20260821_170000__add_score_rule_bound_expression_chenpengyang.sql`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/kocavo/TechRiskScoreRuleSaveVo.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskScoreRule.java`
- Modify: `webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskModelVersionDao.xml`
- Create: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskScoreRuleExpressionCompatibilityTest.java`

**Interfaces:**
- Consumes: `TechRiskRangeBoundExpression.parse(String)` from Task 1.
- Produces: `TechRiskScoreRuleSaveVo.lowerExpression/upperExpression` and `TechRiskScoreRule.lowerExpression/upperExpression`.
- Produces: `TechRiskScoreRule.getEffectiveLowerExpression()` and `getEffectiveUpperExpression()` fallback to legacy numeric columns.

- [ ] **Step 1: 写规则创建和旧快照回退失败测试**

```java
@Test
void createsDynamicRangeSnapshotAndKeepsNumericColumnsForConstants() {
    TechRiskScoreRuleSaveVo input = range("MEDIAN * 0.5", "MEDIAN");
    TechRiskScoreRule rule = TechRiskScoreRule.create("R1", "T1", "M1", input);
    assertEquals("MEDIAN * 0.5", rule.getLowerExpression());
    assertNull(rule.getLowerValue());
    assertEquals("MEDIAN", rule.getUpperExpression());
}

@Test
void readsLegacyNumericBoundsAsEffectiveExpressions() {
    TechRiskScoreRule rule = new TechRiskScoreRule();
    rule.setLowerValue(new BigDecimal("10.50"));
    assertEquals("10.5", rule.getEffectiveLowerExpression());
}
```

- [ ] **Step 2: 运行兼容测试并确认新属性缺失**

Run:

```bash
env JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home \
PATH=/opt/homebrew/opt/openjdk@17/bin:/opt/homebrew/bin:/usr/local/bin:/usr/bin:/bin:/usr/sbin:/sbin \
mvn -f webapi/koca-tech-risk/pom.xml \
-Dtest=TechRiskScoreRuleExpressionCompatibilityTest test
```

Expected: test compilation fails on missing expression accessors.

- [ ] **Step 3: 新增强类型字段和兼容行为**

```java
private String lowerExpression;
private String upperExpression;

public String getEffectiveLowerExpression() {
    if (lowerExpression != null && !lowerExpression.trim().isEmpty()) return lowerExpression;
    return lowerValue == null ? null : lowerValue.stripTrailingZeros().toPlainString();
}
```

`TechRiskScoreRule.create` parses nonblank expression, saves normalized text, and fills the legacy `BigDecimal` column only when `isConstant()` is true. `validateConfiguration` validates expression syntax and performs direct lower/upper comparison only when both sides are constants.

- [ ] **Step 4: 新增跨数据库兼容迁移和 Mapper 字段**

```sql
ALTER TABLE TB_M_TR_SCORE_RULE ADD LOWER_EXPRESSION VARCHAR(500);
ALTER TABLE TB_M_TR_SCORE_RULE ADD UPPER_EXPRESSION VARCHAR(500);
```

Update both `selectRules` and `insertRules` to map `LOWER_EXPRESSION lowerExpression` and `UPPER_EXPRESSION upperExpression`. Do not modify existing rows; Java fallback provides compatibility.

- [ ] **Step 5: 校验 XML、迁移脚本和兼容测试**

Run:

```bash
xmllint --noout webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskModelVersionDao.xml
env JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home \
PATH=/opt/homebrew/opt/openjdk@17/bin:/opt/homebrew/bin:/usr/local/bin:/usr/bin:/bin:/usr/sbin:/sbin \
mvn -f webapi/koca-tech-risk/pom.xml \
-Dtest=TechRiskScoreRuleExpressionCompatibilityTest,TechRiskDynamicRangeBoundTest test
```

Expected: XML validation and both test classes pass.

---

### Task 3: 前端表达式输入、提示与静态校验

**Files:**
- Create: `webapp/src/projects/audit/views/technology-risk-management/model-management/range-bound-expression.ts`
- Modify: `webapp/src/projects/audit/views/technology-risk-management/model-management/types.ts`
- Modify: `webapp/src/projects/audit/views/technology-risk-management/model-management/components/MetricRuleEditor.vue`
- Modify: `webapp/src/projects/audit/views/technology-risk-management/model-management/model-validation.ts`
- Create: `webapp/tests/dynamic-range-bound.spec.ts`

**Interfaces:**
- Produces: `normalizeRangeBoundExpression(value): string | undefined`.
- Produces: `validateRangeBoundExpression(value): { valid: boolean; message?: string; constantValue?: number }`.
- Produces: `TechRiskScoreRuleDraft.lowerExpression/upperExpression?: string` while retaining legacy `lowerValue/upperValue` response compatibility.

- [ ] **Step 1: 写前端表达式行为失败测试**

```ts
it('accepts aggregate arithmetic and rejects identifiers outside the whitelist', () => {
  expect(validateRangeBoundExpression('MEDIAN * 0.5').valid).toBe(true);
  expect(normalizeRangeBoundExpression(' median*0.5 ')).toBe('MEDIAN * 0.5');
  expect(validateRangeBoundExpression('OTHER_METRIC * 2')).toEqual({
    valid: false,
    message: '范围边界只支持 AVG、MAX、MIN、MEDIAN 和数值运算',
  });
});
```

- [ ] **Step 2: 运行 Jest 并确认模块缺失**

Run:

```bash
cd webapp && npx jest --env=node --runInBand tests/dynamic-range-bound.spec.ts
```

Expected: FAIL because `range-bound-expression.ts` does not exist.

- [ ] **Step 3: 实现前端同语法解析和规范化**

```ts
export const RANGE_AGGREGATE_VARIABLES = ['AVG', 'MAX', 'MIN', 'MEDIAN'] as const;

export function validateRangeBoundExpression(value: unknown): RangeBoundValidation {
  // Tokenize the full string, reject unknown identifiers/functions/chars,
  // validate parentheses and operator/value order, and expose constantValue
  // only when the expression contains no aggregate variable.
}
```

Frontend parsing must mirror the backend grammar; it is an early UX check, not a security boundary.

- [ ] **Step 4: 更新编辑器为表达式输入**

Replace the decimal parser on range-bound inputs with expression setters:

```vue
<kui-input
  :model-value="effectiveLowerExpression(rule)"
  placeholder="数字、AVG、MAX、MIN、MEDIAN；留空为 -∞"
  @update:model-value="setRuleExpression(rule, 'lowerExpression', $event)"
/>
```

Add `AVG / MAX / MIN / MEDIAN` insert buttons and the help text “按本次运行所选对象聚合，空值忽略”。 Preserve existing edits in `MetricRuleEditor.vue`; do not overwrite unrelated local changes.

- [ ] **Step 5: 更新完整模型校验**

For each range bound, call `validateRangeBoundExpression`. Keep infinity inclusion checks. Only place rules into the static overlap/gap calculation when every nonempty bound returns a finite `constantValue`; dynamic ranges defer continuity validation to runtime.

- [ ] **Step 6: 运行前端规则测试**

Run:

```bash
cd webapp && npx jest --env=node --runInBand \
tests/dynamic-range-bound.spec.ts
```

Expected: all tests pass and the three documented example ranges validate.

---

### Task 4: 后端模型保存、复制、发布和激活校验

**Files:**
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskModelValidationRules.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskModelVersionServiceImpl.java`
- Create: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskModelDynamicRangeValidationTest.java`
- Modify: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskModelVersionMetricVerificationTest.java`

**Interfaces:**
- Consumes: effective expressions and parser from Tasks 1–2.
- Produces: save/validate/publish/activate all reject invalid syntax and preserve expressions when copying versions.

- [ ] **Step 1: 写动态范围模型校验失败测试**

```java
@Test
void acceptsDynamicRangeSyntaxAndDefersOrderingUntilRuntime() {
    TechRiskModelMetric metric = numericMetricWithRanges(
        range("MEDIAN", null, false, false),
        range("MEDIAN * 0.5", "MEDIAN", true, false),
        range("0", "MEDIAN * 0.5", true, false));
    assertTrue(TechRiskModelValidationRules.validateMetrics(List.of(metric)).isValid());
}

@Test
void rejectsUnknownDynamicRangeVariable() {
    TechRiskModelMetric metric = numericMetricWithRanges(
        range("PERCENTILE * 0.5", null, false, false));
    assertTrue(errorCodes(metric).contains("RANGE_EXPRESSION_INVALID"));
}
```

- [ ] **Step 2: 运行测试并确认当前数值校验拒绝表达式**

Run:

```bash
env JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home \
PATH=/opt/homebrew/opt/openjdk@17/bin:/opt/homebrew/bin:/usr/local/bin:/usr/bin:/bin:/usr/sbin:/sbin \
mvn -f webapi/koca-tech-risk/pom.xml -Dtest=TechRiskModelDynamicRangeValidationTest test
```

Expected: FAIL because current validation can only compare legacy numeric bounds and has no expression syntax contract.

- [ ] **Step 3: 调整领域校验和版本复制**

Static validation parses every expression. It retains numeric overlap/gap checks for all-constant rules, while any metric containing a dynamic bound defers only value-dependent ordering checks. Version copy maps both expression properties exactly; no expression is reconstructed from display text.

- [ ] **Step 4: 运行模型保存和版本回归测试**

Run:

```bash
env JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home \
PATH=/opt/homebrew/opt/openjdk@17/bin:/opt/homebrew/bin:/usr/local/bin:/usr/bin:/bin:/usr/sbin:/sbin \
mvn -f webapi/koca-tech-risk/pom.xml \
-Dtest=TechRiskModelDynamicRangeValidationTest,TechRiskModelVersionMetricVerificationTest,TechRiskScoreRuleExpressionCompatibilityTest test
```

Expected: all selected tests pass.

---

### Task 5: 整批聚合、动态边界解析与评分追溯

**Files:**
- Create: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskResolvedScoreRule.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskScoringEngineImpl.java`
- Create: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskScoringEngineDynamicRangeTest.java`
- Modify: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskScoringEngineNumericFormulaTest.java`

**Interfaces:**
- Consumes: `TechRiskMetricAggregateContext` and effective rule expressions.
- Produces: immutable `TechRiskResolvedScoreRule.resolve(TechRiskScoreRule, TechRiskMetricAggregateContext)` with actual `BigDecimal` bounds and trace description.
- Changes: `TechRiskScoringEngineImpl.score` builds all object values first, then `Map<String, ResolvedMetricRules>` once per metric, then scores objects.

- [ ] **Step 1: 写用户示例的端到端评分失败测试**

```java
@Test
void scoresAllSelectedObjectsAgainstSharedMedianRanges() {
    TechRiskModelVersionSnapshot snapshot = snapshotWithRanges(
        range("MEDIAN", null, false, false, "100"),
        range("MEDIAN * 0.5", "MEDIAN", true, false, "80"),
        range("0", "MEDIAN * 0.5", true, false, "0"));
    handlerReturns(Map.of("O1", "5", "O2", "15", "O3", "20", "O4", "30", "O5", "40"));

    List<TechRiskRunObject> results = engine.score(snapshot, objects("O1", "O2", "O3", "O4", "O5"), timeRange());

    assertEquals(List.of("0", "80", "100", "100", "100"), scores(results));
    assertTrue(results.get(3).getScores().get(0).getMatchedRule().contains("MEDIAN=20"));
    assertTrue(results.get(3).getScores().get(0).getMatchedRule().contains("实际范围=(20,+∞)"));
}
```

- [ ] **Step 2: 写空值忽略、公式指标和运行时非法范围失败测试**

```java
@Test
void ignoresNullSamplesButIncludesFormulaMetricResults() {
    TechRiskModelVersionSnapshot snapshot = snapshotWithFormulaMetric(
        "FORMULA_RESULT", "FIXED_SOURCE * 2",
        range("AVG", null, false, false, "100"),
        range(null, "AVG", false, true, "0"));
    handlerReturns(Map.of("O1", "10", "O3", "30"));

    List<TechRiskRunObject> results = engine.score(snapshot,
        objects("O1", "O2", "O3"), timeRange());

    assertNull(rawValue(results, "O2", "FORMULA_RESULT"));
    assertEquals("0", score(results, "O1", "FORMULA_RESULT"));
    assertEquals("100", score(results, "O3", "FORMULA_RESULT"));
    assertTrue(ruleDescription(results, "O3", "FORMULA_RESULT").contains("AVG=40"));
}

@Test
void rejectsResolvedOverlapBeforeReturningAnyObjectResult() {
    assertThrows(IllegalArgumentException.class,
        () -> engine.score(snapshotWithOverlappingDynamicRanges(), objects(), timeRange()));
}
```

The first test uses literal expected aggregate and score values; the second asserts the message contains metric name, code, expression and “评分区间存在重叠”.

- [ ] **Step 3: 运行评分测试并确认旧引擎无法解析动态范围**

Run:

```bash
env JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home \
PATH=/opt/homebrew/opt/openjdk@17/bin:/opt/homebrew/bin:/usr/local/bin:/usr/bin:/bin:/usr/sbin:/sbin \
mvn -f webapi/koca-tech-risk/pom.xml \
-Dtest=TechRiskScoringEngineDynamicRangeTest test
```

Expected: FAIL because current engine compares only legacy `BigDecimal` bounds.

- [ ] **Step 4: 实现不可变解析规则和两阶段评分**

```java
Map<String, TechRiskMetricAggregateContext> aggregateContexts =
    buildAggregateContexts(snapshot.getMetrics(), targetObjects, values);
Map<String, List<TechRiskResolvedScoreRule>> resolvedRules =
    resolveAndValidateRules(snapshot.getMetrics(), aggregateContexts);

for (TechRiskObject object : targetObjects) {
    results.add(scoreObject(object, snapshot.getMetrics(), values, resolvedRules,
        totalWeight, totalScore, snapshot.getRatingSegments()));
}
```

Skip aggregate resolution only when an indicator has zero valid samples; all current object values are then null and existing empty-score behavior applies. Resolve rules once per metric, sort actual ranges, and run the existing overlap/gap inclusion checks against resolved bounds before object scoring.

- [ ] **Step 5: 生成可追溯命中说明**

`TechRiskResolvedScoreRule.describe()` returns a stable string such as:

```text
MEDIAN=20；配置范围=(MEDIAN,+∞)；实际范围=(20,+∞)
```

Constant rules preserve the existing compact range description so old result display does not regress.

- [ ] **Step 6: 运行评分引擎测试**

Run:

```bash
env JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home \
PATH=/opt/homebrew/opt/openjdk@17/bin:/opt/homebrew/bin:/usr/local/bin:/usr/bin:/bin:/usr/sbin:/sbin \
mvn -f webapi/koca-tech-risk/pom.xml \
-Dtest=TechRiskScoringEngineDynamicRangeTest,TechRiskScoringEngineNumericFormulaTest test
```

Expected: dynamic and existing numeric-formula scoring tests pass.

---

### Task 6: 批次整批评分与分块持久化

**Files:**
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskRunBatchExecutorImpl.java`
- Create: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskRunBatchExecutorDynamicRangeTest.java`

**Interfaces:**
- Consumes: unchanged `TechRiskScoringEngine.score(snapshot, allObjects, timeRange)` API.
- Produces: one scoring invocation with the full pending object list; `persistScoredChunks` persists returned results in `CHUNK_SIZE=100` transactions.

- [ ] **Step 1: 写跨 100 条边界的整批样本失败测试**

```java
@Test
void scoresAllPendingObjectsOnceAndPersistsInChunks() {
    List<TechRiskRunObject> pending = pendingObjects(150);
    when(runDao.selectPendingObjects("T1", "B1")).thenReturn(pending);
    when(scoringEngine.score(any(), anyList(), any())).thenAnswer(invocation -> {
        List<TechRiskObject> objects = invocation.getArgument(1);
        assertEquals(150, objects.size());
        return successfulResults(objects);
    });

    executor.executeAsync("B1");

    verify(scoringEngine, times(1)).score(any(), anyList(), any());
    verify(runDao, times(2)).updateRunObjects(anyList());
}
```

- [ ] **Step 2: 运行执行器测试并确认旧实现调用两次评分**

Run:

```bash
env JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home \
PATH=/opt/homebrew/opt/openjdk@17/bin:/opt/homebrew/bin:/usr/local/bin:/usr/bin:/bin:/usr/sbin:/sbin \
mvn -f webapi/koca-tech-risk/pom.xml -Dtest=TechRiskRunBatchExecutorDynamicRangeTest test
```

Expected: FAIL with a Mockito verification showing two scoring invocations or a first invocation containing only 100 objects.

- [ ] **Step 3: 将评分与持久化分离**

Before scoring, check the terminate flag once. Convert all pending snapshots to `TechRiskObject`, call `scoringEngine.score` once, map results by object id, then partition the already-scored persisted objects into 100-row transactions using existing `persistChunk`. A scoring-stage exception marks the entire pending set failed because a shared aggregate context cannot be partially valid.

- [ ] **Step 4: 保留终止与进度语义**

Check termination before the whole scoring call and before each persistence chunk. If termination arrives after scoring but before a chunk write, finish as `TERMINATED` without persisting remaining chunks. Each committed chunk still increments progress exactly once.

- [ ] **Step 5: 运行批次执行器和评分回归**

Run:

```bash
env JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home \
PATH=/opt/homebrew/opt/openjdk@17/bin:/opt/homebrew/bin:/usr/local/bin:/usr/bin:/bin:/usr/sbin:/sbin \
mvn -f webapi/koca-tech-risk/pom.xml \
-Dtest=TechRiskRunBatchExecutorDynamicRangeTest,TechRiskScoringEngineDynamicRangeTest,TechRiskScoringEngineNumericFormulaTest test
```

Expected: all selected tests pass.

---

### Task 7: 运行详情、全量回归与提交

**Files:**
- Verify: `webapp/src/projects/audit/views/technology-risk-management/model-management/components/RunObjectDetail.vue`
- Test: `webapp/tests/dynamic-range-bound.spec.ts`
- Modify: `docs/superpowers/plans/2026-08-21-tech-risk-dynamic-range-bound.md` (mark completed checkboxes only)

**Interfaces:**
- Consumes: existing `TechRiskRunScore.ruleDescription/matchedRule` response.
- Verifies: existing run detail renders the complete `ruleDescription` string; Task 5 already supplies original expression, aggregate value and resolved range without a new untyped payload.

- [ ] **Step 1: 复核运行结果说明契约**

Task 5 后端评分测试断言持久化 `matchedRule` 的完整内容。读取现有结果详情组件并确认它直接展示 API 的 `ruleDescription`，不存在数值范围专用解析或截断：

```bash
sed -n '190,230p' \
webapp/src/projects/audit/views/technology-risk-management/model-management/components/RunObjectDetail.vue
```

Expected: component renders `score.ruleDescription` as text；无需修改 `RunObjectDetail.vue`，实际内容正确性由 Task 5 强类型后端测试保障。

- [ ] **Step 2: 运行前端相关测试**

```bash
cd webapp && npx jest --env=node --runInBand \
tests/dynamic-range-bound.spec.ts \
tests/model-configuration-validation.spec.ts \
tests/metric-numeric-formula.spec.ts \
tests/metric-management-interaction.spec.ts \
tests/metric-verification-view.spec.ts
```

Expected: all suites pass with zero failures.

- [ ] **Step 3: 运行后端科技风险全量测试和 XML 校验**

```bash
xmllint --noout webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskModelVersionDao.xml
env JAVA_HOME=/opt/homebrew/opt/openjdk@17/libexec/openjdk.jdk/Contents/Home \
PATH=/opt/homebrew/opt/openjdk@17/bin:/opt/homebrew/bin:/usr/local/bin:/usr/bin:/bin:/usr/sbin:/sbin \
mvn -f webapi/koca-tech-risk/pom.xml test
```

Expected: XML valid and Maven reports `BUILD SUCCESS` with zero test failures.

- [ ] **Step 4: 运行前端生产构建**

```bash
cd webapp && npm run build
```

Expected: Vite exits 0; repository-existing warnings may remain but no build error is introduced.

- [ ] **Step 5: 检查精确差异和工作区隔离**

```bash
git diff --check
git status --short
git diff --stat -- \
  docs/superpowers/plans/2026-08-21-tech-risk-dynamic-range-bound.md \
  webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk \
  webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskModelVersionDao.xml \
  webapi/koca-tech-risk/src/main/resources/db/migration \
  webapp/src/projects/audit/views/technology-risk-management/model-management \
  webapp/tests/dynamic-range-bound.spec.ts
```

Review every target file and exclude unrelated pre-existing modifications from staging.

- [ ] **Step 6: 按 AIGC 规范提交**

Generate the final message with `.codex/skills/aigc-git-commit/scripts/build_commit_message.sh`, stage only reviewed task files, then commit using scope `AIGC前后端` and the real verification counts from Steps 2–4.
