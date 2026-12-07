/*
 * <p>文件名称: TechRiskUnifiedScopePersistenceContractTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.dao;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunBatch;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSchedule;
import org.junit.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilder;
import javax.xml.parsers.DocumentBuilderFactory;
import java.io.IOException;
import java.io.InputStream;
import java.io.StringReader;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

/** 统一运行范围父表持久化契约测试。 */
public class TechRiskUnifiedScopePersistenceContractTest {

    private static final String MIGRATION =
        "db/migration/V1_0_0_20260821_210000__unify_run_scope_chenpengyang.sql";

    /** 运行批次和定时任务都只保留统一范围主键。 */
    @Test
    public void runBatchAndScheduleShouldRetainOnlyScopeId() {
        // 父表实体必须暴露唯一范围主键，删除会使 MyBatis 无法承接统一范围。
        assertEquals(String.class, declaredField(TechRiskRunBatch.class, "scopeId").getType());
        assertEquals(String.class, declaredField(TechRiskSchedule.class, "scopeId").getType());
        // 两类父实体都不得保留可与统一范围主键分叉的第二份范围状态。
        assertNoDeclaredField(TechRiskRunBatch.class, "scopeType");
        assertNoDeclaredField(TechRiskRunBatch.class, "scopeIds");
        assertNoDeclaredField(TechRiskSchedule.class, "scopeType");
        assertNoDeclaredField(TechRiskSchedule.class, "scopeIds");
    }

    /** 父表 Mapper 只读写 SCOPE_ID，不再持久化旧范围类型与逗号分隔主键。 */
    @Test
    public void parentMappersShouldUseOnlyScopeId() throws Exception {
        // 解析真实 Mapper 结构，验证结果映射、SQL 读写和语句归属三层契约。
        Document run = mapper("mybatis/techrisk/TechRiskRunDao.xml");
        Document schedule = mapper("mybatis/techrisk/TechRiskScheduleDao.xml");
        // 只约束父表（批次、定时任务）的结果映射；统计汇总结果表保留自身的 SCOPE_TYPE/CODE/NAME 兼容字段。
        assertEquals(Set.of("scopeId"), scopeResultProperties(elementById(run, "resultMap", "BatchMap")));
        assertEquals(Set.of("scopeId"),
            scopeResultProperties(elementById(schedule, "resultMap", "ScheduleMap")));
        assertUsesOnlyScopeId(elementById(run, "insert", "insertBatch"));
        assertUsesOnlyScopeId(elementById(schedule, "insert", "insert"));
    }

    /** 动态对象查询必须读取并映射分类名称，供运行对象快照固化类型名称。 */
    @Test
    public void scopeObjectQueriesShouldSelectAndMapCategoryName() throws Exception {
        Document scope = mapper("mybatis/techrisk/TechRiskScopeDao.xml");

        // 第一步：对象结果映射必须把数据库分类名称交给强类型对象。
        Element objectMap = elementById(scope, "resultMap", "ObjectMap");
        assertEquals("CATEGORY_NAME", resultColumnForProperty(objectMap, "categoryName"));
        // 第二步：三个解析查询统一复用包含分类名称的对象列集合，防止分支口径漂移。
        Element objectColumns = elementById(scope, "sql", "objectColumns");
        assertTrue(normalizeSql(objectColumns.getTextContent()).contains("C.CATEGORY_NAME"));
        for (String selectId : List.of("selectAllObjects", "selectObjectsByCategories",
            "selectObjectsByScenes")) {
            assertTrue(selectId + " 必须复用 objectColumns",
                hasInclude(elementById(scope, "select", selectId), "objectColumns"));
        }
    }

    /** 范围查询必须同时支持有租户隔离和空租户跑分数据。 */
    @Test
    public void scopeQueriesShouldUseNullSafeTenantPredicate() throws Exception {
        // 第一步：读取所有按租户查询范围的语句，防止单条修复造成查询口径分叉。
        Document scope = mapper("mybatis/techrisk/TechRiskScopeDao.xml");
        for (String selectId : List.of("selectById", "selectByIds", "selectByType")) {
            Element select = elementById(scope, "select", selectId);
            String xml = nodeXml(select).toUpperCase(Locale.ROOT);

            // 第二步：有租户时继续使用等值隔离，空租户时只读取同为空租户的数据。
            assertTrue(selectId + " 必须判断 TENANTID 是否为空",
                xml.contains("TENANTID != NULL"));
            assertTrue(selectId + " 必须保留有租户等值条件",
                xml.contains("TENANT_ID = #{TENANTID}"));
            assertTrue(selectId + " 必须支持空租户条件",
                xml.contains("TENANT_ID IS NULL"));
        }
    }

    /** 迁移必须先按依赖顺序清空旧数据，再建立统一范围表并添加非空外键列。 */
    @Test
    public void migrationShouldDeleteLegacyRowsBeforeAddingRequiredScopeIds() throws IOException {
        // 将真实迁移拆成可执行语句，避免注释或无关文本满足顺序断言。
        List<String> statements = sqlStatements(resource(MIGRATION));
        assertOrdered(statements,
            "DELETE FROM TB_M_TR_RUN_SCORE",
            "DELETE FROM TB_M_TR_RUN_OBJECT",
            "DELETE FROM TB_M_TR_RUN_BATCH",
            "DELETE FROM TB_M_TR_SCHEDULE",
            "CREATE TABLE TB_M_TR_SCOPE",
            "CREATE TABLE TB_M_TR_SCOPE_ITEM",
            "ALTER TABLE TB_M_TR_RUN_BATCH ADD SCOPE_ID VARCHAR(32) NOT NULL",
            "ALTER TABLE TB_M_TR_RUN_BATCH DROP COLUMN SCOPE_TYPE",
            "ALTER TABLE TB_M_TR_RUN_BATCH DROP COLUMN SCOPE_IDS",
            "ALTER TABLE TB_M_TR_SCHEDULE ADD SCOPE_ID VARCHAR(32) NOT NULL",
            "ALTER TABLE TB_M_TR_SCHEDULE DROP COLUMN SCOPE_TYPE",
            "ALTER TABLE TB_M_TR_SCHEDULE DROP COLUMN SCOPE_IDS");

        // 表结构按生产 Mapper 的列协议精确建立，明细表严格保持四列。
        String scope = statementStartingWith(statements, "CREATE TABLE TB_M_TR_SCOPE (");
        assertTrue(scope.contains("ID VARCHAR(32) NOT NULL"));
        assertTrue(scope.contains("TENANT_ID VARCHAR(32)"));
        assertFalse(scope.contains("TENANT_ID VARCHAR(32) NOT NULL"));
        assertTrue(scope.contains("DOMAIN_ID VARCHAR(32) NOT NULL"));
        assertTrue(scope.contains("SCOPE_TYPE VARCHAR(16) NOT NULL"));
        assertTrue(scope.contains("CREATED_USER_NO VARCHAR(64) NOT NULL"));
        assertTrue(scope.contains("GMT_CREATED TIMESTAMP NOT NULL"));
        assertTrue(scope.contains("CONSTRAINT PK_TR_SCOPE PRIMARY KEY (ID)"));

        String item = statementStartingWith(statements, "CREATE TABLE TB_M_TR_SCOPE_ITEM (");
        assertEquals(Set.of("ID", "SCOPE_ID", "SCOPE_REF_ID", "GMT_CREATED"),
            tableColumns(item));
        assertTrue(item.contains("CONSTRAINT PK_TR_SCOPE_ITEM PRIMARY KEY (ID)"));
        assertTrue(item.contains(
            "CONSTRAINT UK_TR_SCOPE_ITEM_REF UNIQUE (SCOPE_ID, SCOPE_REF_ID)"));
        assertTrue(statements.contains(normalizeSql(
            "CREATE INDEX IDX_TR_SCOPE_QUERY ON TB_M_TR_SCOPE (TENANT_ID, DOMAIN_ID, SCOPE_TYPE)")));
        assertTrue(statements.contains(normalizeSql(
            "CREATE INDEX IDX_TR_SCOPE_ITEM_SCOPE ON TB_M_TR_SCOPE_ITEM (SCOPE_ID)")));
    }

    /** 按标签和主键查找 Mapper 元素。 */
    private static Element elementById(Document document, String tagName, String id) {
        // 只返回精确主键匹配的真实节点，避免相似语句满足契约。
        NodeList elements = document.getElementsByTagName(tagName);
        for (int index = 0; index < elements.getLength(); index++) {
            Element element = (Element) elements.item(index);
            if (id.equals(element.getAttribute("id"))) {
                return element;
            }
        }
        throw new AssertionError("缺少 Mapper 元素: " + tagName + "#" + id);
    }

    /** 将指定 XML 节点连同动态标签序列化为可断言文本。 */
    private static String nodeXml(Element element) throws Exception {
        // 动态 SQL 的 if/choose 标签不会出现在 textContent 中，因此保留完整节点结构。
        javax.xml.transform.Transformer transformer =
            javax.xml.transform.TransformerFactory.newInstance().newTransformer();
        java.io.StringWriter writer = new java.io.StringWriter();
        transformer.transform(new javax.xml.transform.dom.DOMSource(element),
            new javax.xml.transform.stream.StreamResult(writer));
        return normalizeSql(writer.toString());
    }

    /** 查询指定结果属性对应的数据库列。 */
    private static String resultColumnForProperty(Element resultMap, String property) {
        // 结果映射必须由显式 result 节点承接，不能依赖偶然的驼峰推断。
        NodeList results = resultMap.getElementsByTagName("result");
        for (int index = 0; index < results.getLength(); index++) {
            Element result = (Element) results.item(index);
            if (property.equals(result.getAttribute("property"))) {
                return result.getAttribute("column");
            }
        }
        throw new AssertionError("缺少结果属性映射: " + property);
    }

    /** 判断 SQL 语句是否复用指定列片段。 */
    private static boolean hasInclude(Element statement, String refId) {
        // 直接检查结构化 include 节点，排除注释和相似文本的干扰。
        NodeList includes = statement.getElementsByTagName("include");
        for (int index = 0; index < includes.getLength(); index++) {
            Element include = (Element) includes.item(index);
            if (refId.equals(include.getAttribute("refid"))) {
                return true;
            }
        }
        return false;
    }

    /** 精确提取 CREATE TABLE 中声明的字段名称。 */
    private static Set<String> tableColumns(String createTable) {
        // 第一步：取表定义最外层括号内容，并按顶层逗号拆分字段和约束。
        String body = createTable.substring(createTable.indexOf('(') + 1,
            createTable.lastIndexOf(')'));
        java.util.HashSet<String> columns = new java.util.HashSet<>();
        for (String definition : splitTopLevel(body)) {
            String normalized = definition.trim();
            if (!normalized.startsWith("CONSTRAINT ")) {
                columns.add(normalized.split("\\s+", 2)[0]);
            }
        }
        return columns;
    }

    /** 按括号层级拆分 SQL 定义，保留复合唯一约束为一个片段。 */
    private static List<String> splitTopLevel(String body) {
        // 单次扫描跟踪括号深度，只有最外层逗号才分隔字段定义。
        java.util.ArrayList<String> definitions = new java.util.ArrayList<>();
        int depth = 0;
        int start = 0;
        for (int index = 0; index < body.length(); index++) {
            char current = body.charAt(index);
            if (current == '(') {
                depth++;
            } else if (current == ')') {
                depth--;
            } else if (current == ',' && depth == 0) {
                definitions.add(body.substring(start, index));
                start = index + 1;
            }
        }
        definitions.add(body.substring(start));
        return definitions;
    }

    /** 查找实体声明字段，缺失时输出明确契约错误。 */
    private static Field declaredField(Class<?> type, String name) {
        // 只认可实体自身字段，避免继承或临时兼容访问器掩盖持久化模型未切换。
        try {
            return type.getDeclaredField(name);
        } catch (NoSuchFieldException exception) {
            throw new AssertionError(type.getSimpleName() + " 缺少字段 " + name, exception);
        }
    }

    /** 断言实体不再声明指定的过渡字段。 */
    private static void assertNoDeclaredField(Class<?> type, String name) {
        // 字段仍存在即表示运行边界保留了可与统一范围主键分叉的第二份状态。
        try {
            type.getDeclaredField(name);
            throw new AssertionError(type.getSimpleName() + " 不应继续声明字段 " + name);
        } catch (NoSuchFieldException expected) {
            // 缺失是本契约要求的结果。
        }
    }

    /** 加载并解析 MyBatis XML，同时禁止测试访问外部 DTD。 */
    private static Document mapper(String path) throws Exception {
        // 解析真实 XML 节点，确保断言不被注释文本或相似标识误命中。
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        DocumentBuilder builder = factory.newDocumentBuilder();
        builder.setEntityResolver((publicId, systemId) ->
            new InputSource(new StringReader("")));
        try (InputStream input = requiredResource(path)) {
            return builder.parse(input);
        }
    }

    /** 收集指定结果映射中的范围属性。 */
    private static Set<String> scopeResultProperties(Element resultMap) {
        // 只检查真实 result 节点，避免 SELECT 别名或其他范围表 SQL 干扰字段契约。
        NodeList results = resultMap.getElementsByTagName("result");
        java.util.HashSet<String> properties = new java.util.HashSet<>();
        for (int index = 0; index < results.getLength(); index++) {
            Element result = (Element) results.item(index);
            String property = result.getAttribute("property");
            if (property.toLowerCase(Locale.ROOT).startsWith("scope")) {
                properties.add(property);
            }
        }
        return properties;
    }

    /** 验证 Mapper 的有效 SQL 只引用统一范围主键列。 */
    private static void assertUsesOnlyScopeId(Element statement) {
        // 只检查父表写入语句；运行Mapper中的统计结果表可合法使用自身的SCOPE_TYPE。
        String sql = statement.getTextContent().toUpperCase(Locale.ROOT);
        assertTrue(sql.matches("(?s).*\\bSCOPE_ID\\b.*"));
        assertFalse(sql.matches("(?s).*\\bSCOPE_IDS\\b.*"));
        assertFalse(sql.matches("(?s).*\\bSCOPE_TYPE\\b.*"));
    }

    /** 读取类路径文本资源。 */
    private static String resource(String path) throws IOException {
        // 使用 Maven 实际测试类路径加载迁移，避免误读工作区同名文件。
        try (InputStream input = requiredResource(path)) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    /** 打开必需类路径资源。 */
    private static InputStream requiredResource(String path) {
        // 缺失资源是明确的持久化契约失败，而不是后续空指针错误。
        InputStream input = TechRiskUnifiedScopePersistenceContractTest.class
            .getClassLoader().getResourceAsStream(path);
        assertNotNull("缺少类路径资源: " + path, input);
        return input;
    }

    /** 将 SQL 文本归一化为非空 SQL 语句。 */
    private static List<String> sqlStatements(String sql) {
        // 去除行注释后按分号拆分，保留括号内表结构以校验真实 DDL。
        String withoutComments = Arrays.stream(sql.split("\\R"))
            .map(line -> line.replaceFirst("--.*$", ""))
            .collect(Collectors.joining("\n"));
        return Arrays.stream(withoutComments.split(";"))
            .map(TechRiskUnifiedScopePersistenceContractTest::normalizeSql)
            .filter(statement -> !statement.isEmpty())
            .collect(Collectors.toList());
    }

    /** 验证一组 SQL 前缀严格按给定顺序出现。 */
    private static void assertOrdered(List<String> statements, String... expectedPrefixes) {
        // 每个前缀必须由后续独立 SQL 语句满足，不能由同一段文本重复命中。
        int previous = -1;
        for (String prefix : expectedPrefixes) {
            int current = indexStartingWith(statements, normalizeSql(prefix));
            assertTrue("缺少 SQL: " + prefix, current >= 0);
            assertTrue("SQL 顺序错误: " + prefix, current > previous);
            previous = current;
        }
    }

    /** 查找以指定前缀开始的 SQL 语句。 */
    private static String statementStartingWith(List<String> statements, String prefix) {
        // 返回真实完整语句供列结构断言复用。
        int index = indexStartingWith(statements, normalizeSql(prefix));
        assertTrue("缺少 SQL: " + prefix, index >= 0);
        return statements.get(index);
    }

    /** 查找以指定前缀开始的 SQL 语句下标。 */
    private static int indexStartingWith(List<String> statements, String prefix) {
        // 语句顺序直接对应数据库脚本执行顺序。
        for (int index = 0; index < statements.size(); index++) {
            if (statements.get(index).startsWith(prefix)) {
                return index;
            }
        }
        return -1;
    }

    /** 统一 SQL 大小写与空白，隔离格式差异。 */
    private static String normalizeSql(String sql) {
        // 契约关注 SQL 结构与执行顺序，不绑定缩进或换行风格。
        return sql.replaceAll("\\s+", " ").trim().toUpperCase(Locale.ROOT);
    }
}
