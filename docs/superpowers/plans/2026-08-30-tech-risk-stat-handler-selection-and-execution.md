# 科技风险统计处理器选择与执行实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 为统计指标增加独立统计处理器选择能力，并基于处理器完成机构级取值、三级统计汇总和结果查询。

**Architecture:** 指标主档保留评分处理器 `HANDLER_CODE`，新增统计处理器 `STAT_HANDLER_CODE`；一个指标可分别配置两个处理器。统计处理器只返回机构级强类型度量，统计引擎负责 `ORG/REGION/INDUSTRY` 汇总，运行权限不参与取值 SQL。

**Tech Stack:** Java 17、Spring Boot、MyBatis XML、Flyway、Vue 3、TypeScript、Jest、Maven、KOCA-UI。

**Spec:** `docs/superpowers/specs/2026-08-30-tech-risk-institution-statistics-execution-design.md`

## Global Constraints

- 统计处理器独立于现有评分处理器，不能用一个字段配置两个处理器。
- “参与评分”使用 `HANDLER_CODE`；“参与统计”使用 `STAT_HANDLER_CODE`。
- 统计处理器只按批次机构对象返回机构级度量，不按登录用户角色直接汇总。
- 年报、实时 SQL 只选 `PASS/SEALED` 最新有效报送，并按 `ORG_CODE + REPORT_YEAR` 关联明细，不按 `REPORT_VERSION` 关联。
- 同一主档指标同时用于评分和统计时，底层取值最多执行一次，两个结果语义独立。
- `1100402_COUNT_ORG` 当前只按风险评估日期非空判断，忽略自由文本结论 `1100404`，并在指标说明中备注。
- 纯统计模型允许运行；统计失败不能破坏已成功的评分结果。
- 所有 Java 测试使用 JDK 17；不得回滚或覆盖工作区既有无关改动；不自动提交未授权的文件。

---

### Task 1: 统计处理器接口与目录查询

**Files:**
- Create: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/handler/stat/TechRiskStatMetricHandler.java`
- Create: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/handler/stat/TechRiskStatMeasureType.java`
- Create: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/handler/stat/TechRiskStatMeasure.java`
- Create: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/handler/stat/TechRiskStatMetricLoadContext.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/vo/TechRiskMetricHandlerVo.java`
- Create: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/kocavo/TechRiskStatHandlerQueryVo.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/TechRiskMetricService.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskMetricServiceImpl.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/controller/TechRiskMetricController.java`
- Create: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/handler/stat/TechRiskStatMetricHandlerContractTest.java`

**Interfaces:**
- `TechRiskStatMetricHandler#getDisplayName()`, `getSortNo()`, `getSupportedDomainCodes()`, `getMeasureType()`, `batchLoad(TechRiskStatMetricLoadContext)`。
- `TechRiskStatMeasure` carries `objectId`, `metricCode`, `rawValue`, `numericValue`, `matchedFlag`, `numeratorValue`, `denominatorValue`, `resultStatus`, `errorMessage`。
- 新增统计处理器查询接口，返回 `beanName/displayName/sortNo/measureType`。

- [ ] 先写接口行为测试并验证 RED。
- [ ] 实现强类型度量和统计处理器目录接口。
- [ ] 验证统计处理器查询按领域、关键词和排序返回。
- [ ] 校验 XML、运行定向 JDK 17 测试并提交独立变更。

### Task 2: 指标主档统计处理器配置

**Files:**
- Create: `webapi/koca-tech-risk/src/main/resources/db/migration/V1_0_0_20260830_100000__add_metric_stat_handler_chenpengyang.sql`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskMetric.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/kocavo/TechRiskMetricAddVo.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/kocavo/TechRiskMetricModifyVo.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskMetricServiceImpl.java`
- Modify: `webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskMetricDao.xml`
- Modify: `webapp/src/projects/audit/views/technology-risk-management/domain-management/api/metric.ts`
- Modify: `webapp/src/projects/audit/views/technology-risk-management/domain-management/components/MetricEditor.vue`
- Modify: `webapp/tests/metric-usage.spec.ts`

**Interfaces:**
- 新增 `statHandlerCode` 字段及持久化映射。
- `参与统计` 时 `statHandlerCode` 必填；取消统计时清空并持久化为空。
- `参与评分` 时沿用 `handlerCode` 约束；评分和统计可分别配置。

- [ ] 写测试覆盖统计处理器字段和评分/统计独立配置，先验证 RED。
- [ ] 添加 Flyway 列、实体/VO/Mapper 字段和服务端校验。
- [ ] 前端按用途展示两个处理器选择控件及清空规则。
- [ ] 运行后端和前端定向测试。

### Task 3: 首批年报/实时统计处理器

**Files:**
- Create: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/handler/stat/AbstractAnnualStatMetricHandler.java`
- Create: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/handler/stat/AbstractRealtimeStatMetricHandler.java`
- Create: concrete handlers under `handler/stat/annual/` and `handler/stat/realtime/` for首批指标。
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/dao/securityorg/TechRiskSecurityOrgDao.java`
- Modify: `webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskSecurityOrgDao.xml`
- Create: handler contract and SQL tests under `src/test/java/.../handler/stat/`。

**Interfaces:**
- 年报和实时抽象类统一批次机构、最新有效报送和 `ORG_CODE + REPORT_YEAR` 关联。
- 具体处理器只声明底层指标编码和机构级度量规则。
- `1100402_COUNT_ORG` 只按 `1100402` 日期非空判断，忽略 `1100404`。

- [ ] 先写每类处理器机构级取值测试并验证 RED。
- [ ] 实现年报/实时批量 DAO 和强类型度量映射。
- [ ] 覆盖无报送、空值、非数字、日期边界和同一机构去重。
- [ ] 验证处理器不读取登录用户角色参数。

### Task 4: 统计明细与三级汇总引擎

**Files:**
- Create: Flyway tables `TB_M_TR_RUN_STAT` and `TB_M_TR_RUN_STAT_RESULT`。
- Modify: `TB_M_TR_RUN_BATCH` migration/entity/mapper for independent statistic status。
- Modify: `TechRiskRunBatchExecutorImpl.java` and related run domain classes。
- Create: `TechRiskStatisticsEngine.java` and implementation。
- Create: statistic result POJO/VO/DAO/Mapper classes。

**Interfaces:**
- 统计引擎接收模型版本、批次机构快照和统计处理器度量，输出统计明细与三级结果。
- `SUM` 汇总 `numericValue`；`MATCH_COUNT` 统计 `matchedFlag=true`；`RATIO` 先汇总分子分母再相除。
- 分母为零返回空结果并保留分子/分母，不伪造百分比。

- [ ] 写三种聚合和评分/统计隔离测试，先验证 RED。
- [ ] 实现统计明细持久化及机构、辖区、行业汇总。
- [ ] 让纯统计模型跳过评分分支，混合模型两分支独立完成。
- [ ] 验证单指标失败隔离、部分成功状态和批次幂等。

### Task 5: 统计结果查询与权限下钻

**Files:**
- Create: statistic result query VO/Controller/Service/Mapper。
- Modify: `TechRiskRunController.java` and run result frontend API/types。
- Modify: result detail frontend components to add statistic tab and institution drill-down。
- Create: frontend statistics result tests。

**Interfaces:**
- 后端按可信用户上下文选择 `ORG/REGION/INDUSTRY`，不接受前端角色和机构编码作为权限依据。
- 科技司读取 `INDUSTRY/INDUSTRY`，证监局读取自身 `REGION`，机构读取自身 `ORG`。
- 证监局和科技司可按同一批次下钻机构组成；机构只能查看自身。

- [ ] 写权限和下钻测试并验证 RED。
- [ ] 实现结果查询、单位/精度/失败状态展示。
- [ ] 增加行业正式批次发布条件校验，禁止部分范围批次替换行业结果。
- [ ] 运行前后端定向回归。

### Task 6: 全链路验证与交付

- [ ] 运行 JDK 17 后端统计处理器、统计引擎和历史跑分回归。
- [ ] 运行前端 Jest、生产构建和可执行的类型检查。
- [ ] 校验全部 Flyway/MyBatis XML、迁移索引和 `git diff --check`。
- [ ] 检查只暂存本功能文件，不纳入工作区既有配置、日志、构建产物和其他测试改动。
