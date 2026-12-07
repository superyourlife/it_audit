/*
 * <p>文件名称: TechRiskRunSummaryPersistenceContractTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.dao;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunStatResult;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunSummaryGroup;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunSummaryMember;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRunSummaryStrategy;
import org.junit.Test;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.InputSource;

import javax.xml.parsers.DocumentBuilderFactory;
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

/** 批次多汇总策略不可变快照持久化契约测试。 */
public class TechRiskRunSummaryPersistenceContractTest {

    private static final String MIGRATION =
        "db/migration/V1_0_0_20260901_120000__add_summary_strategies_chenpengyang.sql";

    /** 迁移应创建配置与三级运行快照，并以外键固化层级关系。 */
    @Test
    public void migrationShouldCreateSummaryConfigurationAndSnapshotHierarchy() throws Exception {
        // 第一步：解析真实迁移语句，确认配置表名与 Task 2 Mapper 完全一致。
        List<String> statements = sqlStatements(resource(MIGRATION));
        String strategy = statementStartingWith(statements, "CREATE TABLE TB_M_TR_SUM_STRATEGY (");
        String versionStrategy = statementStartingWith(statements,
            "CREATE TABLE TB_M_TR_VER_SUM_STRATEGY (");
        String runStrategy = statementStartingWith(statements,
            "CREATE TABLE TB_M_TR_RUN_SUM_STRATEGY (");
        String runGroup = statementStartingWith(statements, "CREATE TABLE TB_M_TR_RUN_SUM_GROUP (");
        String runMember = statementStartingWith(statements,
            "CREATE TABLE TB_M_TR_RUN_SUM_MEMBER (");

        // 第二步：校验租户、稳定身份、状态及对象展示快照字段均由表结构承接。
        assertColumns(strategy, "ID", "TENANT_ID", "DOMAIN_ID", "STRATEGY_NAME",
            "STRATEGY_DESC", "HANDLER_CODE", "SORT_NO", "STATE", "CREATED_USER_NO",
            "GMT_CREATED", "MODIFIED_USER_NO", "GMT_MODIFIED", "REVISION");
        assertColumns(versionStrategy, "TENANT_ID", "VERSION_ID", "STRATEGY_ID", "DOMAIN_ID",
            "STRATEGY_NAME", "HANDLER_CODE", "SORT_NO");
        assertColumns(runStrategy, "ID", "TENANT_ID", "BATCH_ID", "SOURCE_STRATEGY_ID",
            "STRATEGY_NAME", "HANDLER_CODE", "SORT_NO", "RESULT_STATUS", "ERROR_MESSAGE",
            "GMT_CREATED");
        assertColumns(runGroup, "ID", "TENANT_ID", "BATCH_ID", "SUMMARY_STRATEGY_ID",
            "GROUP_CODE", "GROUP_NAME", "GROUP_TYPE", "MEMBER_COUNT", "SUCCESS_COUNT",
            "RESULT_STATUS", "ERROR_MESSAGE", "GMT_CREATED");
        assertTrue(runGroup.contains(
            "CONSTRAINT UK_TR_RUN_SUM_GROUP UNIQUE "
                + "(TENANT_ID, BATCH_ID, SUMMARY_STRATEGY_ID, GROUP_CODE)"));
        assertColumns(runMember, "ID", "TENANT_ID", "BATCH_ID", "SUMMARY_GROUP_ID",
            "RUN_OBJECT_ID", "OBJECT_ID", "OBJECT_CODE", "OBJECT_NAME", "CATEGORY_CODE",
            "CATEGORY_NAME", "REGION_CODE", "REGION_NAME", "GMT_CREATED");

        // 第三步：快照层级及运行对象引用必须由数据库外键保护。
        assertTrue(versionStrategy.contains(
            "FOREIGN KEY (VERSION_ID) REFERENCES TB_M_TR_MODEL_VER (ID)"));
        assertTrue(versionStrategy.contains(
            "FOREIGN KEY (STRATEGY_ID) REFERENCES TB_M_TR_SUM_STRATEGY (ID)"));
        assertTrue(runStrategy.contains(
            "FOREIGN KEY (BATCH_ID) REFERENCES TB_M_TR_RUN_BATCH (ID)"));
        assertTrue(runGroup.contains(
            "FOREIGN KEY (TENANT_ID, BATCH_ID, SUMMARY_STRATEGY_ID) REFERENCES "
                + "TB_M_TR_RUN_SUM_STRATEGY (TENANT_ID, BATCH_ID, ID)"));
        assertTrue(runMember.contains(
            "FOREIGN KEY (TENANT_ID, BATCH_ID, SUMMARY_GROUP_ID) REFERENCES "
                + "TB_M_TR_RUN_SUM_GROUP (TENANT_ID, BATCH_ID, ID)"));
        assertTrue(runMember.contains(
            "FOREIGN KEY (TENANT_ID, BATCH_ID, RUN_OBJECT_ID) REFERENCES "
                + "TB_M_TR_RUN_OBJECT (TENANT_ID, BATCH_ID, ID)"));
    }

    /** 结果表应增加策略与分组维度，同时保留旧范围字段兼容历史批次。 */
    @Test
    public void migrationShouldExtendResultsWithoutOverwritingLegacyBatches() throws Exception {
        // 第一步：新增列保持可空，使迁移前的历史结果无需回填伪造策略快照；旧范围列继续满足既有写入契约。
        List<String> statements = sqlStatements(resource(MIGRATION));
        assertTrue(statements.contains(normalizeSql(
            "ALTER TABLE TB_M_TR_RUN_STAT_RESULT ADD SUMMARY_STRATEGY_ID VARCHAR(32)")));
        assertTrue(statements.contains(normalizeSql(
            "ALTER TABLE TB_M_TR_RUN_STAT_RESULT ADD SUMMARY_GROUP_ID VARCHAR(32)")));
        assertFalse(statements.stream().anyMatch(statement -> statement.contains("ALTER COLUMN")));
        assertFalse(statements.stream().anyMatch(statement -> statement.contains("MODIFY")));

        // 第二步：新结果唯一键以批次、策略、分组和模型指标作为完整身份。
        assertTrue(statements.contains(normalizeSql(
            "ALTER TABLE TB_M_TR_RUN_STAT_RESULT ADD CONSTRAINT UK_TR_RUN_STAT_SUM "
                + "UNIQUE (BATCH_ID, SUMMARY_STRATEGY_ID, SUMMARY_GROUP_ID, MODEL_METRIC_ID)")));
        assertFalse(statements.stream().anyMatch(statement -> statement.contains("DROP INDEX")));
        assertFalse(statements.stream().anyMatch(statement -> statement.contains("DROP CONSTRAINT")));
        assertTrue(statements.stream().anyMatch(statement -> statement.contains(
            "FOREIGN KEY (TENANT_ID, BATCH_ID, SUMMARY_STRATEGY_ID) REFERENCES "
                + "TB_M_TR_RUN_SUM_STRATEGY (TENANT_ID, BATCH_ID, ID)")));
        assertTrue(statements.stream().anyMatch(statement -> statement.contains(
            "FOREIGN KEY (TENANT_ID, BATCH_ID, SUMMARY_GROUP_ID, SUMMARY_STRATEGY_ID) REFERENCES "
                + "TB_M_TR_RUN_SUM_GROUP (TENANT_ID, BATCH_ID, ID, SUMMARY_STRATEGY_ID)")));

        // 第三步：迁移不得删除任何历史批次、统计结果或快照。
        assertFalse(statements.stream().anyMatch(statement -> statement.startsWith("DELETE ")));
        assertFalse(statements.stream().anyMatch(statement -> statement.startsWith("TRUNCATE ")));
        assertFalse(statements.stream().anyMatch(statement -> statement.startsWith("DROP TABLE ")));
    }

    /** 快照实体和统计结果实体应使用强类型字段承接全部新增列。 */
    @Test
    public void entitiesShouldExposeTypedSnapshotIdentity() {
        // 强类型实体字段缺失会直接阻止后续执行与查询层绕开快照契约。
        assertField(TechRiskRunSummaryStrategy.class, "summaryStrategyIdentity", String.class,
            "sourceStrategyId");
        assertField(TechRiskRunSummaryGroup.class, "groupIdentity", String.class,
            "summaryStrategyId", "groupCode");
        assertField(TechRiskRunSummaryMember.class, "memberIdentity", String.class,
            "summaryGroupId", "runObjectId", "objectCode");
        assertField(TechRiskRunStatResult.class, "resultIdentity", String.class,
            "summaryStrategyId", "summaryGroupId");
    }

    /** Mapper 应批量写入并按租户、批次、策略和分组读取不可变快照。 */
    @Test
    public void mapperShouldPersistAndReadTenantSafeSnapshots() throws Exception {
        // 第一步：批量插入必须写入真实快照表且不提供删除快照的语句。
        Document mapper = mapper("mybatis/techrisk/TechRiskRunDao.xml");
        assertInsertTable(mapper, "insertRunSummaryStrategies", "TB_M_TR_RUN_SUM_STRATEGY");
        assertInsertTable(mapper, "insertRunSummaryGroups", "TB_M_TR_RUN_SUM_GROUP");
        assertInsertTable(mapper, "insertRunSummaryMembers", "TB_M_TR_RUN_SUM_MEMBER");
        NodeList deletes = mapper.getElementsByTagName("delete");
        for (int index = 0; index < deletes.getLength(); index++) {
            String sql = normalizeSql(deletes.item(index).getTextContent());
            assertFalse("正常执行不得删除汇总快照", sql.contains("TB_M_TR_RUN_SUM_"));
        }

        // 第二步：策略、分组与成员查询逐层校验租户和批次归属。
        assertTenantBatchPredicate(elementById(mapper, "select", "selectRunSummaryStrategies"));
        Element groupQuery = elementById(mapper, "select", "selectRunSummaryGroups");
        assertTenantBatchPredicate(groupQuery);
        assertTrue(normalizeSql(groupQuery.getTextContent()).contains(
            "SUMMARY_STRATEGY_ID=#{SUMMARYSTRATEGYID}"));
        Element memberQuery = elementById(mapper, "select", "selectRunSummaryMembers");
        assertTenantBatchPredicate(memberQuery);
        String memberSql = normalizeSql(memberQuery.getTextContent());
        assertTrue(memberSql.contains("SUMMARY_STRATEGY_ID=#{SUMMARYSTRATEGYID}"));
        assertTrue(memberSql.contains("SUMMARY_GROUP_ID=#{SUMMARYGROUPID}"));

        // 第三步：结果写入同时携带新维度与旧范围兼容列。
        String resultInsert = normalizeSql(elementById(mapper, "insert",
            "insertRunStatResults").getTextContent());
        assertTrue(resultInsert.contains("SUMMARY_STRATEGY_ID"));
        assertTrue(resultInsert.contains("SUMMARY_GROUP_ID"));
        assertTrue(resultInsert.contains("SCOPE_TYPE"));
        assertTrue(resultInsert.contains("SCOPE_CODE"));
    }

    /** 多表对象明细查询必须用成员表别名限定租户字段，避免 TENANT_ID 歧义。 */
    @Test
    public void summaryObjectDetailsShouldQualifyMemberTenantColumn() throws Exception {
        Document mapper = mapper("mybatis/techrisk/TechRiskRunDao.xml");
        Element query = elementById(mapper, "select", "selectSummaryGroupObjectDetails");
        NodeList includes = query.getElementsByTagName("include");
        assertEquals(1, includes.getLength());
        assertEquals("summaryMemberTenantCondition",
            ((Element) includes.item(0)).getAttribute("refid"));
        Element condition = elementById(mapper, "sql", "summaryMemberTenantCondition");
        assertTrue(normalizeSql(condition.getTextContent()).contains("M.TENANT_ID"));
    }

    /** 校验指定实体声明一组同类型持久化字段。 */
    private static void assertField(Class<?> type, String contractName, Class<?> fieldType,
        String... fieldNames) {
        // 逐字段反射真实实体，避免 Lombok 访问器或 Mapper 别名掩盖模型缺口。
        for (String fieldName : fieldNames) {
            try {
                Field field = type.getDeclaredField(fieldName);
                assertEquals(contractName + ": " + fieldName, fieldType, field.getType());
            } catch (NoSuchFieldException exception) {
                throw new AssertionError(type.getSimpleName() + " 缺少字段 " + fieldName, exception);
            }
        }
    }

    /** 校验表定义完整包含指定列。 */
    private static void assertColumns(String createTable, String... expectedColumns) {
        // 解析顶层列定义，排除约束名恰好包含字段名造成的假阳性。
        String body = createTable.substring(createTable.indexOf('(') + 1,
            createTable.lastIndexOf(')'));
        Set<String> columns = splitTopLevel(body).stream()
            .map(String::trim)
            .filter(definition -> !definition.startsWith("CONSTRAINT "))
            .map(definition -> definition.split("\\s+", 2)[0])
            .collect(Collectors.toSet());
        assertTrue(columns.containsAll(Arrays.asList(expectedColumns)));
    }

    /** 按括号层级拆分表定义。 */
    private static List<String> splitTopLevel(String body) {
        // 只有最外层逗号分隔字段或约束，复合唯一键内部逗号不拆分。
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

    /** 校验批量插入节点的目标表。 */
    private static void assertInsertTable(Document mapper, String id, String table) {
        // 真实 insert 节点必须直接写目标表，注释或其他查询中的表名不能满足契约。
        String sql = normalizeSql(elementById(mapper, "insert", id).getTextContent());
        assertTrue(sql.startsWith("INSERT INTO " + table));
    }

    /** 校验查询同时应用租户和批次条件。 */
    private static void assertTenantBatchPredicate(Element select) throws Exception {
        // 保留动态租户标签结构，确认有租户和空租户两种隔离分支均存在。
        String xml = nodeXml(select);
        assertTrue(xml.contains("TENANTID != NULL"));
        assertTrue(xml.contains("TENANT_ID=#{TENANTID}"));
        assertTrue(xml.contains("TENANT_ID IS NULL"));
        assertTrue(xml.contains("BATCH_ID=#{BATCHID}"));
    }

    /** 按标签和主键查找 Mapper 元素。 */
    private static Element elementById(Document document, String tagName, String id) {
        // 仅接受真实节点和精确语句主键。
        NodeList elements = document.getElementsByTagName(tagName);
        for (int index = 0; index < elements.getLength(); index++) {
            Element element = (Element) elements.item(index);
            if (id.equals(element.getAttribute("id"))) {
                return element;
            }
        }
        throw new AssertionError("缺少 Mapper 元素: " + tagName + "#" + id);
    }

    /** 加载并解析 MyBatis XML。 */
    private static Document mapper(String path) throws Exception {
        // 禁止加载外部 DTD，测试只验证工作区内真实 Mapper。
        DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
        factory.setFeature("http://apache.org/xml/features/nonvalidating/load-external-dtd", false);
        factory.setFeature("http://xml.org/sax/features/external-general-entities", false);
        factory.setFeature("http://xml.org/sax/features/external-parameter-entities", false);
        var builder = factory.newDocumentBuilder();
        builder.setEntityResolver((publicId, systemId) -> new InputSource(new StringReader("")));
        try (InputStream input = requiredResource(path)) {
            return builder.parse(input);
        }
    }

    /** 将 XML 节点序列化后归一化。 */
    private static String nodeXml(Element element) throws Exception {
        // 动态 choose/when 标签不在 textContent 中，需保留完整结构验证租户分支。
        var transformer = javax.xml.transform.TransformerFactory.newInstance().newTransformer();
        var writer = new java.io.StringWriter();
        transformer.transform(new javax.xml.transform.dom.DOMSource(element),
            new javax.xml.transform.stream.StreamResult(writer));
        return normalizeSql(writer.toString());
    }

    /** 读取类路径文本资源。 */
    private static String resource(String path) throws Exception {
        // 通过 Maven 测试类路径读取将交付的实际迁移资源。
        try (InputStream input = requiredResource(path)) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    /** 打开必需类路径资源。 */
    private static InputStream requiredResource(String path) {
        // 缺失资源以明确断言失败暴露。
        InputStream input = TechRiskRunSummaryPersistenceContractTest.class
            .getClassLoader().getResourceAsStream(path);
        assertNotNull("缺少类路径资源: " + path, input);
        return input;
    }

    /** 将 SQL 文本拆分为归一化 SQL 语句。 */
    private static List<String> sqlStatements(String sql) {
        // 删除行注释后按分号拆分，不把注释文字当成数据库契约。
        String withoutComments = Arrays.stream(sql.split("\\R"))
            .map(line -> line.replaceFirst("--.*$", ""))
            .collect(Collectors.joining("\n"));
        return Arrays.stream(withoutComments.split(";"))
            .map(TechRiskRunSummaryPersistenceContractTest::normalizeSql)
            .filter(statement -> !statement.isEmpty())
            .collect(Collectors.toList());
    }

    /** 查找指定前缀的完整 SQL。 */
    private static String statementStartingWith(List<String> statements, String prefix) {
        // 前缀定位真实独立语句，并返回完整定义继续结构断言。
        String normalizedPrefix = normalizeSql(prefix);
        return statements.stream().filter(statement -> statement.startsWith(normalizedPrefix))
            .findFirst().orElseThrow(() -> new AssertionError("缺少 SQL: " + prefix));
    }

    /** 统一 SQL 与 XML 的大小写和空白。 */
    private static String normalizeSql(String sql) {
        // 契约关注结构，不绑定缩进和换行。
        return sql.replaceAll("\\s+", " ").trim().toUpperCase(Locale.ROOT);
    }
}
