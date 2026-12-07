# 科技风险指标分类按用途分栏维护 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 将评分指标与统计指标的分类树、指标管理入口和模型指标池彻底隔离，并自动迁移历史共享分类。

**Architecture:** 在现有 `TB_M_TR_METRIC_TYPE` 上增加单一用途字段，保留一套分类领域模型和接口，通过 `(domainId, typeUsage)` 隔离两棵树。指标管理拆为两个独立面板实例以隔离页面状态，模型配置分别加载评分分类与统计分类；服务端统一强制指标用途与分类用途相等。

**Tech Stack:** Java 17、Spring、MyBatis、Flyway SQL、JUnit 5、Mockito、Vue 3、TypeScript、KOCA-UI、Jest、Vite 5。

**Spec:** `docs/superpowers/specs/2026-08-31-tech-risk-metric-type-purpose-tabs-design.md`

## Global Constraints

- 指标用途与分类用途都只允许 `1` 或 `2`，不恢复用途 `3`。
- 首版迁移保持不可变；追加迁移将无跑分引用的原分类转到统计侧，只保留跑分指标需要的分类分支。
- 评分指标只能引用评分分类，统计指标只能引用统计分类。
- 分类用途创建后不可修改；相同领域不同用途允许相同分类编码。
- 模型版本只保留现有分类名称快照，不回写已发布版本。
- 不修改任务范围外的现有未提交文件，不执行 reset、clean 或回滚。
- 用户未明确要求，不创建 Git 提交；每个任务以定向测试和 `git diff --check` 作为检查点。

---

### Task 1: 分类用途字段与历史迁移

**Files:**
- Create: `webapi/koca-tech-risk/src/main/resources/db/migration/V1_0_0_20260831_160000__split_metric_type_usage_chenpengyang.sql`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/TechRiskMetricType.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/kocavo/TechRiskMetricTypeAddVo.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/pojo/kocavo/TechRiskMetricTypeQueryVo.java`
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/dao/TechRiskMetricTypeDao.java`
- Modify: `webapi/koca-tech-risk/src/main/resources/mybatis/techrisk/TechRiskMetricTypeDao.xml`
- Create: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/dao/TechRiskMetricTypePurposePersistenceContractTest.java`

**Interfaces:**
- Consumes: `TechRiskMetricUsage.SCORE=1` and `TechRiskMetricUsage.STAT=2`.
- Produces: `TechRiskMetricType#getTypeUsage()`、必填 `typeUsage` 查询/新增参数、按用途限定的分类编码 DAO。

- [ ] **Step 1: Write the failing persistence contract test**

```java
class TechRiskMetricTypePurposePersistenceContractTest {
    @Test
    void migrationCopiesStatisticsTreeAndMovesStatisticsMetrics() throws Exception {
        String sql = Files.readString(Path.of("src/main/resources/db/migration/"
            + "V1_0_0_20260831_160000__split_metric_type_usage_chenpengyang.sql"));
        assertTrue(sql.contains("ADD TYPE_USAGE INTEGER DEFAULT 1 NOT NULL"));
        assertTrue(sql.contains("MD5(CONCAT('STAT_METRIC_TYPE:', T.ID))"));
        assertTrue(sql.contains("MD5(CONCAT('STAT_METRIC_TYPE:', T.PARENT_ID))"));
        assertTrue(sql.contains("WHERE METRIC_USAGE = 2"));
        assertTrue(sql.contains("TYPE_USAGE IN (1, 2)"));
        assertTrue(sql.contains("DOMAIN_ID, TYPE_USAGE, TYPE_CODE"));
    }

    @Test
    void mapperScopesQueriesAndCodesByTypeUsage() throws Exception {
        String xml = Files.readString(Path.of(
            "src/main/resources/mybatis/techrisk/TechRiskMetricTypeDao.xml"));
        assertTrue(xml.contains("property=\"typeUsage\""));
        assertTrue(xml.contains("T.TYPE_USAGE = #{query.typeUsage}"));
        assertTrue(xml.contains("TYPE_USAGE = #{typeUsage}"));
        assertTrue(xml.contains("#{entity.typeUsage}"));
    }
}
```

- [ ] **Step 2: Run the test and verify it fails**

```bash
cd webapi/koca-tech-risk
mvn -Dtest=TechRiskMetricTypePurposePersistenceContractTest test
```

Expected: FAIL because the migration and purpose-aware mapping do not exist.

- [ ] **Step 3: Add the Flyway migration**

```sql
ALTER TABLE TB_M_TR_METRIC_TYPE
    ADD TYPE_USAGE INTEGER DEFAULT 1 NOT NULL;

INSERT INTO TB_M_TR_METRIC_TYPE (
    ID, DOMAIN_ID, PARENT_ID, TYPE_NAME, TYPE_CODE, TYPE_USAGE, SORT_NO, STATE,
    CREATED_USER_NO, GMT_CREATED, MODIFIED_USER_NO, GMT_MODIFIED, REVISION
)
SELECT
    MD5(CONCAT('STAT_METRIC_TYPE:', T.ID)), T.DOMAIN_ID,
    CASE WHEN T.PARENT_ID IS NULL OR T.PARENT_ID = '' THEN T.PARENT_ID
         ELSE MD5(CONCAT('STAT_METRIC_TYPE:', T.PARENT_ID)) END,
    T.TYPE_NAME, T.TYPE_CODE, 2, T.SORT_NO, T.STATE,
    T.CREATED_USER_NO, T.GMT_CREATED, T.MODIFIED_USER_NO, T.GMT_MODIFIED, T.REVISION
FROM TB_M_TR_METRIC_TYPE T
WHERE T.TYPE_USAGE = 1;

UPDATE TB_M_TR_METRIC
SET TYPE_ID = MD5(CONCAT('STAT_METRIC_TYPE:', TYPE_ID))
WHERE METRIC_USAGE = 2;

ALTER TABLE TB_M_TR_METRIC_TYPE
    ADD CONSTRAINT CK_TR_METRIC_TYPE_USAGE CHECK (TYPE_USAGE IN (1, 2));

CREATE UNIQUE INDEX UK_TR_METRIC_TYPE_CODE
    ON TB_M_TR_METRIC_TYPE (DOMAIN_ID, TYPE_USAGE, TYPE_CODE);
```

先用 `rg` 确认没有旧迁移创建 `(DOMAIN_ID, TYPE_CODE)` 唯一索引；数据库对象名称保持不超过 30 字符。

- [ ] **Step 4: Extend entity, VO, DAO, and Mapper**

在实体、新增 VO、查询 VO 增加：

```java
@NotNull(message = "指标分类用途不能为空")
@Min(value = 1, message = "指标分类用途不合法")
@Max(value = 2, message = "指标分类用途不合法")
private Integer typeUsage;
```

DAO 签名调整为：

```java
TechRiskMetricType selectByDomainAndCode(String domainId, Integer typeUsage, String typeCode);
List<String> selectCodesByPrefix(String domainId, Integer typeUsage, String codePrefix);
```

Mapper 的结果映射、列清单、查询条件、编码查询和插入语句全部加入 `TYPE_USAGE`。

- [ ] **Step 5: Run persistence verification**

```bash
cd webapi/koca-tech-risk
mvn -Dtest=TechRiskMetricTypePurposePersistenceContractTest test
xmllint --noout src/main/resources/mybatis/techrisk/TechRiskMetricTypeDao.xml
git diff --check
```

Expected: test PASS, XML valid, no whitespace errors.

---

### Task 2: 分类服务用途边界

**Files:**
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskMetricTypeServiceImpl.java`
- Create: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskMetricTypeServiceImplTest.java`

**Interfaces:**
- Consumes: Task 1 的必填 `typeUsage` 和用途限定 DAO。
- Produces: 分类查询、新增、修改、父节点选择和自动编码的用途隔离。

- [ ] **Step 1: Write failing service tests**

```java
@Test
void addRejectsParentFromAnotherPurpose() {
    when(typeDao.selectById("P1")).thenReturn(type("P1", 2));
    IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
        () -> service.add(addVo(1, "P1", "SCORE_CHILD")));
    assertEquals("父级指标分类必须属于同一用途", error.getMessage());
}

@Test
void modifyRejectsChangingTypeUsage() {
    when(typeDao.selectById("T1")).thenReturn(type("T1", 1));
    IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
        () -> service.modify(modifyVo(2)));
    assertEquals("指标分类用途不允许修改", error.getMessage());
}

@Test
void queryRejectsMissingOrUnknownTypeUsage() {
    assertThrows(IllegalArgumentException.class,
        () -> service.query(new TechRiskMetricTypeQueryVo()));
    TechRiskMetricTypeQueryVo query = new TechRiskMetricTypeQueryVo();
    query.setTypeUsage(3);
    assertThrows(IllegalArgumentException.class, () -> service.query(query));
}

@Test
void addScopesExplicitCodeByDomainAndUsage() {
    when(idGenerator.getId("TECH_RISK_METRIC_TYPE")).thenReturn("T1");
    when(typeDao.insert(any())).thenReturn(1);
    service.add(addVo(1, null, "COMMON"));
    verify(typeDao).selectByDomainAndCode("D1", 1, "COMMON");
}
```

- [ ] **Step 2: Run the tests and verify failure**

```bash
cd webapi/koca-tech-risk
mvn -Dtest=TechRiskMetricTypeServiceImplTest test
```

Expected: FAIL on missing purpose validation and old DAO signatures.

- [ ] **Step 3: Implement minimal service validation**

```java
private void assertSingleUsage(Integer typeUsage) {
    Assert.isTrue(TechRiskMetricUsage.isSingleUsage(typeUsage),
        "指标分类用途只能是评分或统计");
}
```

在 `query`、`add` 调用该校验；将父分类校验签名改为：

```java
private TechRiskMetricType assertParent(String domainId, Integer typeUsage,
    String parentId, String currentId)
```

父分类增加 `typeUsage.equals(parent.getTypeUsage())` 校验；修改时要求请求用途与持久化用途相同；显式编码和自动编码查询都传 `typeUsage`。

- [ ] **Step 4: Run service regression**

```bash
cd webapi/koca-tech-risk
mvn -Dtest=TechRiskMetricTypeServiceImplTest,TechRiskMetricTypePurposePersistenceContractTest test
git diff --check
```

Expected: PASS and no whitespace errors.

---

### Task 3: 指标与分类用途一致性

**Files:**
- Modify: `webapi/koca-tech-risk/src/main/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskMetricServiceImpl.java`
- Modify: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskMetricServiceImplTest.java`
- Modify: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskMetricMutationTest.java`
- Modify: `webapi/koca-tech-risk/src/test/java/com/szkingdom/audit/module/techrisk/service/impl/TechRiskMetricStatHandlerConfigurationTest.java`

**Interfaces:**
- Consumes: `TechRiskMetricTypeVo#getTypeUsage()`。
- Produces: 新增和修改统一调用 `assertActiveMetricType(domainId, typeId, metricUsage)`。

- [ ] **Step 1: Write failing mismatch tests**

```java
@Test
void addRejectsScoreMetricInStatisticsType() {
    metricType.setTypeUsage(2);
    IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
        () -> service.add(addVo(1)));
    assertEquals("指标用途必须与指标分类用途一致", error.getMessage());
}

@Test
void modifyRejectsStatisticsMetricInScoreType() {
    metricType.setTypeUsage(1);
    when(metricDao.selectById("METRIC001")).thenReturn(existingMetric("OLD_CODE"));
    TechRiskMetricModifyVo input = modifyVo("OLD_CODE");
    input.setMetricUsage(2);
    IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
        () -> service.modify(input));
    assertEquals("指标用途必须与指标分类用途一致", error.getMessage());
}
```

所有现有 `TechRiskMetricTypeVo` 测试夹具都设置与测试指标一致的 `typeUsage`。

- [ ] **Step 2: Run affected tests and verify failure**

```bash
cd webapi/koca-tech-risk
mvn -Dtest=TechRiskMetricServiceImplTest,TechRiskMetricMutationTest,TechRiskMetricStatHandlerConfigurationTest test
```

Expected: new mismatch cases FAIL.

- [ ] **Step 3: Enforce usage equality**

```java
private void assertActiveMetricType(String domainId, String typeId, Integer metricUsage) {
    TechRiskMetricTypeVo metricType = metricTypeService.queryById(typeId);
    Assert.isTrue(metricType.isActive(), "指标分类已停用");
    Assert.isTrue(domainId.equals(metricType.getDomainId()), "指标分类必须属于同一领域");
    Assert.isTrue(metricUsage.equals(metricType.getTypeUsage()),
        "指标用途必须与指标分类用途一致");
}
```

先校验指标用途为 `1/2`，再在新增和修改路径调用该 helper。

- [ ] **Step 4: Run metric regression**

```bash
cd webapi/koca-tech-risk
mvn -Dtest=TechRiskMetricServiceImplTest,TechRiskMetricMutationTest,TechRiskMetricStatHandlerConfigurationTest,TechRiskMetricDataTestServiceImplTest test
git diff --check
```

Expected: PASS and no whitespace errors.

---

### Task 4: 指标管理双页签与独立面板

**Files:**
- Modify: `webapp/src/projects/audit/views/technology-risk-management/domain-management/api/metric-type.ts`
- Modify: `webapp/src/projects/audit/views/technology-risk-management/domain-management/components/MetricManagement.vue`
- Create: `webapp/src/projects/audit/views/technology-risk-management/domain-management/components/MetricPurposePanel.vue`
- Modify: `webapp/src/projects/audit/views/technology-risk-management/domain-management/components/MetricTypeEditor.vue`
- Modify: `webapp/src/projects/audit/views/technology-risk-management/domain-management/components/MetricEditor.vue`
- Modify: `webapp/tests/metric-management-interaction.spec.ts`
- Modify: `webapp/tests/metric-usage.spec.ts`

**Interfaces:**
- Consumes: 后端 `typeUsage: 1 | 2`、指标查询 `usageMask: 1 | 2`、已有 `TechRiskMetricSingleUsage`。
- Produces: `MetricPurposePanel` props `{ domainId: string; metricUsage: 1 | 2 }` 和固定用途编辑器。

- [ ] **Step 1: Add failing front-end contracts**

```ts
it("renders independent score and statistics management panels", () => {
  const management = readFileSync(resolve(__dirname,
    "../src/projects/audit/views/technology-risk-management/domain-management/components/MetricManagement.vue"), "utf8");
  const panel = readFileSync(resolve(__dirname,
    "../src/projects/audit/views/technology-risk-management/domain-management/components/MetricPurposePanel.vue"), "utf8");
  expect(management).toContain('label="跑分指标设置"');
  expect(management).toContain('label="统计指标设置"');
  expect(management).toContain(':metric-usage="1"');
  expect(management).toContain(':metric-usage="2"');
  expect(panel).toContain("typeUsage: props.metricUsage");
  expect(panel).toContain("usageMask: props.metricUsage");
  expect(panel).not.toContain("metricUsageOptions");
});

it("fixes editor purpose to the active tab", () => {
  expect(panel).toContain(':type-usage="metricUsage"');
  expect(panel).toContain(':metric-usage="metricUsage"');
  expect(editor).not.toContain('v-model="form.metricPurpose"');
});
```

- [ ] **Step 2: Run Jest and verify failure**

```bash
cd webapp
pnpm run test:unit -- --runInBand tests/metric-management-interaction.spec.ts tests/metric-usage.spec.ts
```

Expected: FAIL because the independent panel and fixed-purpose props do not exist.

- [ ] **Step 3: Extend the metric type API**

在 `TechRiskMetricType`、`TechRiskMetricTypeQuery` 和 `TechRiskMetricTypeAdd` 增加 `typeUsage: TechRiskMetricSingleUsage`，复用 `api/metric.ts` 的单一用途类型，不重复定义数字联合类型。

- [ ] **Step 4: Extract one purpose panel**

把当前分类树、查询区、指标表格、分页、编辑器和测试弹窗移动到 `MetricPurposePanel.vue`：

```ts
const props = defineProps<{
  domainId: string;
  metricUsage: TechRiskMetricSingleUsage;
}>();
```

所有数据请求固定当前用途：

```ts
queryMetricTypes({ domainId: props.domainId, typeUsage: props.metricUsage });
queryMetrics({ domainId: props.domainId, usageMask: props.metricUsage });
buildMetricPageQuery({ ...query, usageMask: props.metricUsage });
```

移除 `metricUsageFilter`、`appliedMetricUsage`、`metricUsageOptions` 和用途筛选框。关键词、验证状态、分页、勾选和分类树范围保持为面板内部状态。

- [ ] **Step 5: Make the parent page own only the tabs**

`MetricManagement.vue` 保留页面标题、领域名和返回按钮，渲染两个长期挂载的面板：

```vue
<kui-tabs v-model="activePurposeTab" class="metric-purpose-tabs">
  <kui-tab-pane label="跑分指标设置" name="score">
    <metric-purpose-panel :domain-id="domainId" :metric-usage="1" />
  </kui-tab-pane>
  <kui-tab-pane label="统计指标设置" name="stat">
    <metric-purpose-panel :domain-id="domainId" :metric-usage="2" />
  </kui-tab-pane>
</kui-tabs>
```

两个面板实例分别保留分类选择、筛选、页码和勾选状态。

- [ ] **Step 6: Fix category and metric editors to one purpose**

`MetricTypeEditor.vue` 接收 `typeUsage` 并在新增/修改请求中提交：

```ts
typeUsage: props.typeUsage,
```

`MetricEditor.vue` 接收 `metricUsage`，使用该值初始化 `form.metricPurpose`，将用途单选改为只读文本或标签。编辑已有指标时校验数据用途与页签一致，禁止静默切换用途；评分/统计配置区继续使用固定后的 form purpose。

- [ ] **Step 7: Run focused Jest tests**

```bash
cd webapp
pnpm run test:unit -- --runInBand tests/metric-management-interaction.spec.ts tests/metric-usage.spec.ts tests/metric-verification-view.spec.ts
git diff --check
```

Expected: PASS and no whitespace errors.

---

### Task 5: 模型配置分类分别查询

**Files:**
- Modify: `webapp/src/projects/audit/views/technology-risk-management/model-management/api/index.ts`
- Modify: `webapp/src/projects/audit/views/technology-risk-management/model-management/components/ModelEditor.vue`
- Modify: `webapp/tests/model-purpose-tabs.spec.ts`

**Interfaces:**
- Consumes: 分类查询 `{ domainId, state: "1", typeUsage: 1 | 2 }`。
- Produces: `queryModelMetricTypes(domainId, typeUsage)`、`scoreMetricTypes`、`statMetricTypes`。

- [ ] **Step 1: Write the failing model resource test**

```ts
it("loads a separate classification tree for each model purpose", () => {
  const api = readFileSync(resolve(__dirname,
    "../src/projects/audit/views/technology-risk-management/model-management/api/index.ts"), "utf8");
  const editor = readFileSync(resolve(__dirname,
    "../src/projects/audit/views/technology-risk-management/model-management/components/ModelEditor.vue"), "utf8");
  expect(api).toContain("queryModelMetricTypes = (domainId: string, typeUsage:");
  expect(api).toContain("{ domainId, state: '1', typeUsage }");
  expect(editor).toContain("scoreMetricTypes");
  expect(editor).toContain("statMetricTypes");
  expect(editor).toContain("queryModelMetricTypes(domainId,1)");
  expect(editor).toContain("queryModelMetricTypes(domainId,2)");
  expect(editor).toContain(':metric-types="scoreMetricTypes"');
  expect(editor).toContain(':metric-types="statMetricTypes"');
});
```

- [ ] **Step 2: Run the test and verify failure**

```bash
cd webapp
pnpm run test:unit -- --runInBand tests/model-purpose-tabs.spec.ts
```

Expected: FAIL because both metric pools share one classification array.

- [ ] **Step 3: Update API and model editor**

```ts
export const queryModelMetricTypes = (
  domainId: string,
  typeUsage: TechRiskModelMetricPurpose,
) => httpClient.post<TechRiskMetricType[]>(`${prefix}techRisk/metricType/query`, {
  domainId,
  state: "1",
  typeUsage,
});
```

`ModelEditor.vue` 用 `scoreMetricTypes` 和 `statMetricTypes` 替换共享数组；并行加载评分指标、统计指标、评分分类、统计分类、时间策略、评级标准六类资源。两个 catalog 的分类路径分别使用自己的 type map，并把匹配的分类数组传给对应 `MetricPoolTree`。

- [ ] **Step 4: Run model tests**

```bash
cd webapp
pnpm run test:unit -- --runInBand tests/model-purpose-tabs.spec.ts tests/model-configuration-validation.spec.ts
git diff --check
```

Expected: PASS and no whitespace errors.

---

### Task 6: 全量回归与交付检查

**Files:**
- Verify only: Tasks 1–5 的全部改动。

**Interfaces:**
- Consumes: 完整的分类用途拆分。
- Produces: 后端、前端、迁移和构建的可追溯验证结果。

- [ ] **Step 1: Run backend focused tests**

```bash
cd webapi/koca-tech-risk
mvn -Dtest=TechRiskMetricTypePurposePersistenceContractTest,TechRiskMetricTypeServiceImplTest,TechRiskMetricServiceImplTest,TechRiskMetricMutationTest,TechRiskMetricStatHandlerConfigurationTest,TechRiskMetricDataTestServiceImplTest test
```

Expected: PASS.

- [ ] **Step 2: Run the technology-risk module suite**

```bash
cd webapi/koca-tech-risk
mvn test
```

Expected: all module tests PASS. 不修复无关失败；若基线阻断，记录具体测试和原因。

- [ ] **Step 3: Validate migration and MyBatis XML**

```bash
cd webapi/koca-tech-risk
xmllint --noout src/main/resources/mybatis/techrisk/TechRiskMetricTypeDao.xml
rg -n "T[B]D|T[O]DO|TYPE_USAGE = 3|METRIC_USAGE = 3" src/main/resources/db/migration/V1_0_0_20260831_160000__split_metric_type_usage_chenpengyang.sql
```

Expected: valid XML and no placeholder or combined-purpose migration logic.

- [ ] **Step 4: Run front-end tests**

```bash
cd webapp
pnpm run test:unit -- --runInBand tests/metric-management-interaction.spec.ts tests/metric-usage.spec.ts tests/metric-verification-view.spec.ts tests/model-purpose-tabs.spec.ts tests/model-configuration-validation.spec.ts
pnpm run test:unit -- --runInBand
```

Expected: focused and full Jest suites PASS.

- [ ] **Step 5: Run type check and production build**

```bash
cd webapp
pnpm run type:check
pnpm run build
```

Expected: production build PASS. 若类型检查仍被既有 `vue-tsc@1.8.27` 与 TypeScript `5.9.3` 兼容问题阻断，只记录问题，不在本任务调整依赖。

- [ ] **Step 6: Perform final diff audit**

```bash
git status --short
git diff --check
git diff --stat
```

确认本次只增加或修改计划内文件，不回滚、不暂存用户的其他改动。
