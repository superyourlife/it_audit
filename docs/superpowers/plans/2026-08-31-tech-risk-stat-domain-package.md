# Tech Risk Stat Domain Package Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 将证券机构统计处理器迁入独立领域包，并统一公共校验、筛选和结果构造能力。

**Architecture:** `handler.stat` 仅保留通用契约；所有依赖 `TechRiskSecurityOrgDao` 的基类和实现迁入 `handler.stat.securityorg`。具体实现通过证券机构模板基类或公共工具复用框架逻辑。

**Tech Stack:** Java 17、Spring Boot、JUnit 5、Mockito、Maven

**Spec:** `docs/superpowers/specs/2026-08-31-tech-risk-stat-domain-package-design.md`

## Global Constraints

- Spring Bean Code 必须保持不变。
- 不修改统计度量协议和现有业务计算口径。
- 所有手写方法必须具备 JavaDoc，复杂方法使用步骤注释。
- 不修改用户工作区中的无关变更。

---

### Task 1: 领域包契约

**Files:**
- Modify: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/handler/TechRiskHandlerPackageContractTest.java`

**Interfaces:**
- Consumes: 现有 Spring Bean Code
- Produces: `stat.securityorg.annual` 和 `stat.securityorg.realtime` 包约束

- [ ] 编写迁包前失败的包结构测试。
- [ ] 运行定向测试，确认旧包导致断言失败或新类不存在。

### Task 2: 证券机构公共基础

**Files:**
- Create: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/handler/stat/securityorg/TechRiskSecurityOrgStatHandlerUtils.java`
- Move: `AbstractStatMetricHandler.java`、`AbstractReportStatMetricHandler.java`、`AbstractAnnualStatMetricHandler.java`、`AbstractRealtimeStatMetricHandler.java`
- Test: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/handler/stat/TechRiskSecurityOrgStatHandlerUtilsTest.java`

**Interfaces:**
- Produces: 上下文校验、有效对象与指标筛选、机构编码、度量构造和明细过滤方法

- [ ] 编写公共方法失败测试。
- [ ] 实现公共方法并清理基类重复逻辑。
- [ ] 运行公共方法定向测试。

### Task 3: 具体处理器迁移清理

**Files:**
- Move: `handler/stat/annual/*.java` 至 `handler/stat/securityorg/annual/`
- Move: `handler/stat/realtime/*.java` 至 `handler/stat/securityorg/realtime/`
- Modify: 所有生产和测试引用

**Interfaces:**
- Consumes: Task 2 的证券机构模板和工具方法
- Produces: 保持原 Bean Code 与计算行为的领域化处理器

- [ ] 迁移全部处理器并修正包名和导入。
- [ ] 展开单行实现，补齐 JavaDoc 和步骤注释。
- [ ] 删除重复校验、筛选、编码解析和度量构造代码。
- [ ] 运行统计处理器行为测试与包契约测试。

### Task 4: 完整验证

**Files:**
- Verify: 所有本次修改文件

**Interfaces:**
- Consumes: Tasks 1-3 完成结果
- Produces: 可交付的领域包重构

- [ ] 扫描旧包和重复私有方法。
- [ ] 执行 `git diff --check`。
- [ ] 执行模块定向测试；若被既有环境问题阻断，记录准确错误。
