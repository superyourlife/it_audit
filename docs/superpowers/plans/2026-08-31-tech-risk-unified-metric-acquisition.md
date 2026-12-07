# Tech Risk Unified Metric Acquisition Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 让混合模型统一准备评分值和统计度量，随后先评分、再按机构、对象分类和全部机构计算统计，并补充 `MAX/MIN/MEDIAN`。

**Architecture:** 批次执行器调用独立取值协调器生成不可变取值结果，评分和统计引擎分别消费评分值与统计度量。运行对象固化对象分类快照，统计引擎按快照生成 `ORG/CATEGORY/ALL` 结果；统计指标可通过评分指标 ID 复用当前评分取值配置。

**Tech Stack:** Java 17、Spring Boot、MyBatis、JUnit 5、Mockito、Vue 3、TypeScript、Jest、Maven、pnpm

**Spec:** `docs/superpowers/specs/2026-08-31-tech-risk-unified-metric-acquisition-design.md`

## Global Constraints

- 保留当前工作树中所有既有未提交修改。
- 不修改评分规则、权重、动态范围和评级口径。
- 评分与统计保持独立状态和失败边界。
- 对象分类编码使用批次快照，不在历史结果查询时回读主档。
- 新增行为必须先编写失败测试并观察预期失败。
- 用户未要求提交，不创建 Git commit。

---

### Task 1: 数值聚合方式扩展

**Files:**
- Modify: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskStatisticsEngineImplTest.java`
- Modify: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/handler/stat/TechRiskStatAggregationCompatibilityTest.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskStatisticsEngineImpl.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/handler/stat/TechRiskStatAggregationCompatibility.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskModelMetric.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskModelValidationRules.java`
- Modify: `webapp/src/projects/audit/views/technology-risk-management/model-management/types.ts`
- Modify: `webapp/src/projects/audit/views/technology-risk-management/model-management/components/StatMetricEditor.vue`
- Test: `webapp/tests/model-configuration-validation.spec.ts`

**Interfaces:**
- Consumes: `TechRiskRunStat.numericValue`, `TechRiskModelMetric.statAggType`
- Produces: `MAX/MIN/MEDIAN` 聚合与配置校验

- [ ] 添加失败测试，使用机构值 `10/30/20/40` 断言 `MAX=40`、`MIN=10`、`MEDIAN=25.0000`。
- [ ] 运行 `mvn -pl koca-tech-risk -Dtest=TechRiskStatisticsEngineImplTest,TechRiskStatAggregationCompatibilityTest test`，确认因不支持新枚举失败。
- [ ] 在统计引擎增加最大、最小和中位数计算；中位数偶数样本按展示精度四舍五入。
- [ ] 扩展后端模型校验和 `NUMBER` 度量兼容规则。
- [ ] 扩展前端联合类型、下拉项和本地校验测试。
- [ ] 运行后端定向测试和前端 Jest 定向测试，确认通过。

### Task 2: 对象分类运行快照与统计层级

**Files:**
- Modify: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskStatisticsEngineImplTest.java`
- Modify: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskRunServiceImplTest.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskRunObject.java`
- Modify: `webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskRunDao.xml`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskStatisticsEngineImpl.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskStatisticsResultServiceImpl.java`
- Create: `webapi/koca-tech-risk/src/main/resources/db/migration/V1_0_0_20260831_150000__add_run_object_category_code_chenpengyang.sql`
- Modify: `webapp/src/projects/audit/views/technology-risk-management/model-management/types.ts`

**Interfaces:**
- Consumes: `TechRiskObject.categoryId/categoryName` and object category `categoryCode`
- Produces: run snapshot `categoryId/categoryCode/categoryName`, statistics scopes `ORG/CATEGORY/ALL`

- [ ] 添加失败测试，证明分类代码相同的机构汇总为一个 `CATEGORY` 结果，`ALL` 覆盖所有机构。
- [ ] 添加失败测试，证明批次对象创建时固化分类代码，不从统计查询回读主档。
- [ ] 运行定向测试，确认当前 `REGION/INDUSTRY` 行为导致失败。
- [ ] 增加运行对象分类代码字段、SQL 映射和数据库迁移。
- [ ] 将统计分组改为 `CATEGORY/ALL`，分类缺失只导致分类层部分失败。
- [ ] 兼容查询历史 `REGION/INDUSTRY` 结果。
- [ ] 运行统计、运行服务和 MyBatis XML 校验。

### Task 3: 统一评分取值快照

**Files:**
- Create: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskMetricAcquisition.java`
- Create: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/TechRiskMetricAcquisitionService.java`
- Create: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskMetricAcquisitionServiceImpl.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/TechRiskScoringEngine.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskScoringEngineImpl.java`
- Test: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskMetricAcquisitionServiceImplTest.java`
- Modify: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskScoringEngineDynamicRangeTest.java`
- Modify: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskScoringEngineNumericFormulaTest.java`
- Modify: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskRunBatchExecutorDynamicRangeTest.java`

**Interfaces:**
- Produces: `TechRiskMetricAcquisition acquire(snapshot, objects, timeRange)`
- Produces: `TechRiskScoringResult score(snapshot, objects, acquisition)`

- [ ] 添加失败测试，断言同一 Handler 的评分指标只批量取值一次，公式值进入同一快照。
- [ ] 添加失败测试，断言评分引擎使用传入快照后不再调用 Handler。
- [ ] 运行测试，确认新接口不存在或评分仍自行取值。
- [ ] 把固定指标取值、公式拓扑计算和错误索引从评分引擎移动到取值服务。
- [ ] 让评分引擎只处理动态范围、规则、权重、否决和评级。
- [ ] 保留旧 `score(snapshot, objects, timeRange)` 兼容入口，由其委托取值服务，批次执行器改用新入口。
- [ ] 运行评分引擎及动态范围回归测试。

### Task 4: 统计引用评分指标

**Files:**
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskMetric.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/kocavo/TechRiskMetricAddVo.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/kocavo/TechRiskMetricModifyVo.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/vo/TechRiskMetricVo.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskMetricServiceImpl.java`
- Modify: `webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskMetricDao.xml`
- Modify: `webapp/src/projects/audit/views/technology-risk-management/domain-management/api/metric.ts`
- Modify: `webapp/src/projects/audit/views/technology-risk-management/domain-management/components/MetricEditor.vue`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskMetricAcquisitionServiceImpl.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskRunBatchExecutorImpl.java`
- Create: `webapi/koca-tech-risk/src/main/resources/db/migration/V1_0_0_20260831_151000__add_stat_metric_scoring_reference_chenpengyang.sql`
- Test: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskMetricMutationTest.java`
- Test: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskMetricAcquisitionServiceImplTest.java`
- Test: `webapp/tests/metric-verification-view.spec.ts`

**Interfaces:**
- Produces: statistical source mode `STAT_HANDLER/SCORING_METRIC_REFERENCE`
- Produces: `referencedScoringMetricId`

- [ ] 添加失败测试，创建引用型统计指标后保存评分指标 ID，并拒绝非评分、失效或类型不兼容引用。
- [ ] 添加失败测试，评分指标没有进入模型评分页签时仍被统一取值，随后映射为统计指标代码。
- [ ] 运行测试，确认字段和映射行为缺失。
- [ ] 增加主档字段、保存校验、候选查询和影响检查。
- [ ] 统一取值服务解析评分指标当前最新配置并去重取值。
- [ ] 把引用值转换为统计 `TechRiskStatMeasure`，不执行评分规则。
- [ ] 增加前端来源选择、评分指标选择和类型过滤。
- [ ] 运行后端、前端定向测试。

### Task 5: 批次执行顺序与独立状态

**Files:**
- Modify: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskRunBatchExecutorStatisticsTest.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskRunBatchExecutorImpl.java`

**Interfaces:**
- Consumes: unified `TechRiskMetricAcquisition`
- Produces: `统一取值 -> 评分 -> 统计 -> 分类汇总 -> 全部汇总`

- [ ] 添加失败测试，记录真实服务调用顺序并断言取值先于评分、评分先于统计。
- [ ] 添加失败测试，评分失败时统计仍执行，统计失败时评分结果仍持久化。
- [ ] 运行定向测试，确认当前先统计后评分导致失败。
- [ ] 批次执行器先调用统一取值，再将同一快照分别传给评分和统计。
- [ ] 在评分后执行统计持久化；保持纯统计和纯评分模型兼容。
- [ ] 重新计算混合模型主状态和独立统计状态。
- [ ] 运行批次执行、统计、评分回归测试。

### Task 6: 综合验证

**Files:**
- Verify only

**Interfaces:**
- Consumes: Tasks 1-5
- Produces: fresh verification evidence

- [ ] 运行 `koca-tech-risk` 受影响测试集合。
- [ ] 解析全部受影响 MyBatis XML。
- [ ] 运行前端相关 Jest 测试。
- [ ] 运行前端类型检查和生产构建。
- [ ] 运行 `git diff --check` 并核对只修改本次范围文件。
