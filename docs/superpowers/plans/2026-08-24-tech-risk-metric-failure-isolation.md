# 科技风险跑分指标失败隔离实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 补齐动态范围配置断档校验，使单指标失败按零分隔离并在部分成功结果中展示批次级去重错误，同时补充动态表达式实际运算值。

**Architecture:** 评分引擎由仅返回对象列表改为返回强类型 `TechRiskScoringResult`，其中包含对象评分结果和按指标去重的错误；指标错误在引擎内隔离，失败指标仍生成零分明细。批次执行器据错误集合写入批次摘要并形成 `PARTIAL_SUCCESS`，MyBatis 仅持久化指标状态而不复制错误文本，前端通过批次摘要与指标状态展示诊断信息。

**Tech Stack:** JDK 17、Spring Boot、MyBatis XML、Flyway、JUnit 5、Mockito、Vue 3、TypeScript、KOCA-UI、Jest。

**Spec:** `docs/superpowers/specs/2026-08-24-tech-risk-metric-failure-isolation-design.md`

## Global Constraints

- 失败指标得分和加权分为零，模型全部正权重总和保持不变。
- 指标级共享错误只写 `TB_M_TR_RUN_BATCH.ERROR_SUMMARY`，不得写 `TB_M_TR_RUN_OBJECT.ERROR_SUMMARY`。
- `SUCCESS_COUNT`、`FAILURE_COUNT` 继续表示机构数量；指标错误决定批次是否为 `PARTIAL_SUCCESS`。
- 数据库脚本新增为 `V1_0_0_20260824_*.sql`，不得修改已经执行的迁移脚本。
- 保留工作区中模型公式校验移除、规则编辑布局等既有未提交改动，只在相同文件内追加本需求所需逻辑。

---

### Task 1: 动态表达式相同边界的静态连续性校验

**Files:**
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskRangeBoundExpression.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskModelValidationRules.java`
- Modify: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskModelDynamicRangeValidationTest.java`
- Modify: `webapp/src/projects/audit/views/technology-risk-management/model-management/model-validation.ts`
- Modify: `webapp/tests/model-configuration-validation.spec.ts`

**Interfaces:**
- Produces: `TechRiskRangeBoundExpression.normalized()`，返回忽略空白、变量大小写和数字尾零后的稳定表达式文本。
- Produces: 前后端 `RULE_GAP` / `RULE_OVERLAP`，消息包含指标名称、指标代码和共同动态边界。

- [x] **Step 1: 写后端失败测试**

在 `TechRiskModelDynamicRangeValidationTest` 增加三项断言：`[0, AVG * 1.50)` 与 `(avg*1.5,+∞)` 报断档；两侧都包含时报重叠；恰好一侧包含时通过。

- [ ] **Step 2: 运行后端测试并确认 RED**

Run: `mvn -pl webapi/koca-tech-risk -Dtest=TechRiskModelDynamicRangeValidationTest test`

Expected: 双开和双闭动态边界未产生 `RULE_GAP` / `RULE_OVERLAP`。

- [x] **Step 3: 实现最小后端规范化和连续性校验**

解析表达式后生成结构化稳定文本；范围校验不再整体跳过动态规则，而是对“常量相等”或“规范化动态表达式相等”的相邻边界执行包含关系判断：

```java
if (sameBoundary(previous.getEffectiveUpperExpression(), current.getEffectiveLowerExpression())) {
    validateSharedBoundary(metric, previous, current, result, target);
}
```

- [ ] **Step 4: 运行后端测试并确认 GREEN**

Run: `mvn -pl webapi/koca-tech-risk -Dtest=TechRiskModelDynamicRangeValidationTest test`

Expected: PASS。

- [ ] **Step 5: 写前端失败测试并确认 RED**

在 `model-configuration-validation.spec.ts` 使用与后端相同三组边界，执行：

`cd webapp && pnpm exec jest tests/model-configuration-validation.spec.ts --runInBand`

Expected: 动态双开/双闭用例失败。

- [x] **Step 6: 实现前端同口径校验并确认 GREEN**

在 `model-validation.ts` 增加仅用于边界比较的 `normalizeRangeExpression`，对相同动态表达式执行断档/重叠判断；运行同一 Jest 命令并确认 PASS。

### Task 2: 评分结果契约与动态规则错误隔离

**Files:**
- Create: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskMetricRunError.java`
- Create: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskScoringResult.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/TechRiskScoringEngine.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskScoringEngineImpl.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskRunScore.java`
- Modify: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskScoringEngineDynamicRangeTest.java`

**Interfaces:**
- Produces: `TechRiskScoringResult score(...)`，其中 `getObjects()` 返回全部机构结果，`getMetricErrors()` 返回按模型顺序的 `TechRiskMetricRunError`。
- Produces: `TechRiskRunScore.failed(metric, rawValue)`，状态为 `FAILED`，得分和加权分为零且不保存错误文本。

- [ ] **Step 1: 写动态范围隔离失败测试**

构造两个指标：指标 A 的相邻动态规则运行后断档，指标 B 规则合法；断言所有机构都存在 A 的 `FAILED/0` 明细、B 正常得分，错误集合只包含一次 A，机构状态仍为成功。

- [ ] **Step 2: 运行测试并确认 RED**

Run: `mvn -pl webapi/koca-tech-risk -Dtest=TechRiskScoringEngineDynamicRangeTest test`

Expected: 当前 `score` 直接抛出 A 的断档异常。

- [x] **Step 3: 实现强类型评分结果与逐指标范围解析**

将 `resolveRangeRules` 对每个指标的异常捕获为 `TechRiskMetricRunError`；`scoreObject` 根据错误索引为失败指标调用 `TechRiskRunScore.failed`，其他指标继续评分；最终返回：

```java
return TechRiskScoringResult.of(results, metricErrors);
```

- [ ] **Step 4: 运行测试并确认 GREEN**

Run: `mvn -pl webapi/koca-tech-risk -Dtest=TechRiskScoringEngineDynamicRangeTest test`

Expected: PASS，且合法动态范围旧用例仍通过。

- [ ] **Step 5: 增加取数和公式依赖隔离测试**

增加不同 handler 中一个失败、一个成功，以及公式依赖失败但无关公式成功的用例；失败 handler 按单指标回退调用，依赖错误只沿公式依赖传播。

- [x] **Step 6: 实现取数组回退和公式错误传播**

每个 handler 组首次失败后逐指标调用同一只读 `batchLoad`；逐指标仍失败才记录错误。公式计算前检查引用指标错误集合，失败时记录“依赖指标 X 计算失败”并跳过该指标，无关拓扑节点继续。

- [ ] **Step 7: 运行评分引擎定向测试**

Run: `mvn -pl webapi/koca-tech-risk -Dtest=TechRiskScoringEngineDynamicRangeTest,TechRiskScoringEngineNumericFormulaTest test`

Expected: PASS。

### Task 3: 表达式实际值规则说明

**Files:**
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskResolvedScoreRule.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskMetricAggregateContext.java`
- Modify: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskScoringEngineDynamicRangeTest.java`

**Interfaces:**
- Produces: 动态规则说明 `AVG=24；AVG * 1.5=36；配置范围=...；实际范围=...`。

- [ ] **Step 1: 写规则说明失败测试并确认 RED**

断言已有动态范围用例的 `matchedRule` 包含 `AVG * 1.5=36`，并且同一表达式在单条说明中只出现一个计算项。

Run: `mvn -pl webapi/koca-tech-risk -Dtest=TechRiskScoringEngineDynamicRangeTest test`

Expected: 缺少表达式计算值。

- [x] **Step 2: 实现表达式值描述并确认 GREEN**

解析上下界时收集非常量表达式及其求值结果，使用插入有序集合去重，再拼接到聚合变量描述之后；常量表达式不追加计算项。

Run: `mvn -pl webapi/koca-tech-risk -Dtest=TechRiskScoringEngineDynamicRangeTest test`

Expected: PASS。

### Task 4: 批次部分成功、去重错误持久化与指标状态

**Files:**
- Create: `webapi/koca-tech-risk/src/main/resources/db/migration/V1_0_0_20260824_150000__add_run_score_status_chenpengyang.sql`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/constant/TechRiskRunBatchState.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskRunBatchExecutorImpl.java`
- Modify: `webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskRunDao.xml`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/vo/TechRiskRunScoreVo.java`
- Modify: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskRunBatchExecutorDynamicRangeTest.java`
- Create: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/dao/TechRiskRunScoreStatusPersistenceContractTest.java`

**Interfaces:**
- Consumes: `TechRiskScoringResult`。
- Produces: `PARTIAL_SUCCESS` 批次、按指标去重的 `ERROR_SUMMARY`、`TB_M_TR_RUN_SCORE.RESULT_STATUS`。

- [ ] **Step 1: 写批次执行失败测试**

模拟评分结果包含成功机构和一条指标错误；断言所有机构按成功累计、对象错误摘要为空、批次以 `PARTIAL_SUCCESS` 结束且摘要只含一次指标错误。

- [ ] **Step 2: 运行测试并确认 RED**

Run: `mvn -pl webapi/koca-tech-risk -Dtest=TechRiskRunBatchExecutorDynamicRangeTest test`

Expected: 当前接口不接受 `TechRiskScoringResult`，且批次不会进入部分成功。

- [x] **Step 3: 实现批次汇总和安全日志**

执行器保存评分结果中的对象，按错误集合形成完整条目摘要；有指标错误时结束为 `PARTIAL_SUCCESS`。主流程异常使用日志记录 `batchId` 和堆栈，但持久化仍只保存根因摘要。

- [ ] **Step 4: 写并运行迁移/MyBatis 契约 RED**

测试断言迁移新增 `result_status` 默认 `SUCCESS`，插入和查询 SQL 均映射状态；运行：

`mvn -pl webapi/koca-tech-risk -Dtest=TechRiskRunScoreStatusPersistenceContractTest test`

- [ ] **Step 5: 实现 Flyway 与 MyBatis 映射并确认 GREEN**

迁移使用跨库兼容 DDL；`insertRunScores` 写入状态，`selectRunScores` 返回状态。运行 Task 4 两个测试类并确认 PASS。

### Task 5: 部分成功结果页面与失败指标展示

**Files:**
- Modify: `webapp/src/projects/audit/views/technology-risk-management/model-management/types.ts`
- Modify: `webapp/src/projects/audit/views/technology-risk-management/model-management/components/RunBatchList.vue`
- Modify: `webapp/src/projects/audit/views/technology-risk-management/model-management/components/RunBatchDetail.vue`
- Modify: `webapp/src/projects/audit/views/technology-risk-management/model-management/components/RunObjectDetail.vue`
- Create: `webapp/tests/metric-run-failure-view.spec.ts`

**Interfaces:**
- Consumes: `PARTIAL_SUCCESS`、批次 `errorSummary`、指标 `resultStatus`。
- Produces: 部分成功查看结果入口、批次错误提示、失败指标零分错误样式和说明。

- [ ] **Step 1: 写前端视图失败测试**

提取并测试纯函数：部分成功属于可查看结果状态；失败指标说明为“指标计算失败，原因见本次运行错误描述”；失败指标零值不被格式化成破折号。

- [ ] **Step 2: 运行测试并确认 RED**

Run: `cd webapp && pnpm exec jest tests/metric-run-failure-view.spec.ts --runInBand`

Expected: 新状态和视图函数不存在。

- [x] **Step 3: 实现页面协议和展示**

类型联合加入 `PARTIAL_SUCCESS`；列表增加“部分成功”标签与查看结果入口；批次详情顶部展示错误摘要；机构详情失败指标行增加错误 class，得分显示 `0`，规则说明显示统一失败提示。

- [ ] **Step 4: 运行前端测试并确认 GREEN**

Run: `cd webapp && pnpm exec jest tests/metric-run-failure-view.spec.ts tests/model-configuration-validation.spec.ts --runInBand`

Expected: PASS。

### Task 6: 综合验证与提交

**Files:**
- Verify all files above.

- [ ] **Step 1: 运行后端相关回归**

Run: `mvn -pl webapi/koca-tech-risk -Dtest=TechRiskModelDynamicRangeValidationTest,TechRiskScoringEngineDynamicRangeTest,TechRiskScoringEngineNumericFormulaTest,TechRiskRunBatchExecutorDynamicRangeTest,TechRiskRunScoreStatusPersistenceContractTest,TechRiskRunServiceImplTest test`

Expected: PASS。

- [ ] **Step 2: 校验 MyBatis XML 和迁移脚本**

使用 XML 解析器验证 `TechRiskRunDao.xml`，检查迁移命名、字段长度和 `git diff --check`。

- [ ] **Step 3: 运行前端回归与生产构建**

Run: `cd webapp && pnpm exec jest tests/metric-run-failure-view.spec.ts tests/model-configuration-validation.spec.ts --runInBand`

Run: `cd webapp && pnpm run build`

Expected: PASS。

- [ ] **Step 4: 只暂存本需求文件并按 AIGC 规范提交**

检查 `git diff`，明确排除工作区既有配置、统一范围和界面布局改动；若本需求与既有未提交文件行级重叠，仅暂存本需求对应补丁块。提交信息由 `.codex/skills/aigc-git-commit/scripts/build_commit_message.sh` 生成。
