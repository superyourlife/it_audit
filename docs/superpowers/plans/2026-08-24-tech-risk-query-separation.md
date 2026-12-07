# 科技风险查询与分页查询分层重构实施计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:executing-plans to implement this plan task-by-task.

**Goal:** 让科技风险全量查询不再继承分页参数，分页查询仅通过专用分页入参触发分页拦截器。

**Architecture:** 每个资源定义基础 QueryVo 保存筛选条件，再定义继承基础 QueryVo 与 `PageParam` 的 PageQueryVo。Service/DAO 的 `query` 使用基础类，`queryPage` 使用分页类；前端目录和下拉继续调用全量 query，表格调用 queryPage。

**Tech Stack:** Java Spring/MyBatis、KOCA `PageParam`、Vue 3、TypeScript、Jest。

**Spec:** 用户确认的基础查询类与分页专属查询类分层方案。

## Global Constraints

- 全量 query 不得设置 `pageSize=100000` 作为绕过方案。
- 分页 query 保持现有 pageNum/pageSize 语义和接口行为。
- 全量查询必须保留原有筛选字段、租户隔离和排序。
- 先删除临时大分页修复，再完成类型分层。

### Task 1: 指标查询分层

**Files:**
- Create: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/kocavo/TechRiskMetricPageQueryVo.java`
- Modify: `TechRiskMetricQueryVo.java`, `TechRiskMetricDao.java`, `TechRiskMetricDao.xml`, `TechRiskMetricService.java`, `TechRiskMetricServiceImpl.java`, `TechRiskMetricController.java`
- Modify: `webapp/.../domain-management/api/metric.ts`
- Test: Java service/query contract tests and frontend request tests

- [ ] 基础 QueryVo 移除 `extends PageParam`，分页类继承基础类和 `PageParam`。
- [ ] DAO、Service、Controller 的分页方法切换到 PageQueryVo，全量方法保留基础 QueryVo。
- [ ] 删除 `pageSize=100000` 临时设置，模型保存校验使用基础 query。
- [ ] 前端 queryPage 类型改用分页入参，query 保持全量入参。

### Task 2: 其余资源查询分层

**Files:**
- Modify/Create matching QueryVo/PageQueryVo, DAO, XML, Service, ServiceImpl, Controller for domain, metric type, object, object category, scene, time strategy, rating standard, model, schedule.

- [ ] 为每个资源拆出基础查询类和分页查询类。
- [ ] 全量 query 方法改用基础类，queryPage 改用分页类。
- [ ] 删除所有服务层 `setPageNum(1)`、`setPageSize(100000)` 临时代码。
- [ ] 保持前端分页列表和全量下拉/目录调用路径不变。

### Task 3: 回归验证

- [ ] 新增超过 10 条指标的保存校验测试，确认第 11 条指标可被解析。
- [ ] 新增 QueryVo 类型契约测试，确认基础类不继承 `PageParam`、分页类继承 `PageParam`。
- [ ] 运行前端 Jest 定向测试、MyBatis XML 校验和 Maven 编译/测试；记录环境阻塞。
- [ ] `git diff --check` 和变更范围复核。
