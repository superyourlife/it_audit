package com.szkingdom.module.sync;

import com.szkingdom.common.crypto.StorageCrypto;
import com.szkingdom.common.crypto.StorageCryptoInterceptor;
import com.szkingdom.module.sync.config.SyncProperties;
import com.szkingdom.module.sync.core.RowApplier;
import com.szkingdom.module.sync.deletelog.DeleteLogInterceptor;
import com.szkingdom.module.sync.deletelog.DeleteLogReader;
import com.szkingdom.module.sync.file.FileStorage;
import com.szkingdom.module.sync.file.ZlwFileSync;
import com.szkingdom.module.sync.internet.InternetCleanupJob;
import com.szkingdom.module.sync.internet.InternetSyncService;
import com.szkingdom.module.sync.internet.SnapshotCacheEvictor;
import com.szkingdom.module.sync.jdbc.ReconQueries;
import com.szkingdom.module.sync.jdbc.RowStore;
import com.szkingdom.module.sync.jdbc.SyncDb;
import com.szkingdom.module.sync.jdbc.TableMetaCache;
import com.szkingdom.module.sync.meta.SyncRegistry;
import com.szkingdom.module.sync.meta.SyncTable;
import com.szkingdom.module.sync.remote.InternetSyncClient;
import com.szkingdom.module.sync.remote.SyncApi;
import com.szkingdom.module.sync.remote.SyncSigner;
import com.szkingdom.module.sync.state.SyncStateStore;
import com.szkingdom.module.sync.support.SyncJson;
import com.szkingdom.module.sync.zlw.MergeRunner;
import com.szkingdom.module.sync.zlw.MirrorSyncService;
import com.szkingdom.module.sync.zlw.ReconService;
import com.szkingdom.module.sync.zlw.RetryService;
import com.szkingdom.module.sync.zlw.RunBatchSyncService;
import com.szkingdom.module.sync.zlw.ScanSyncService;
import com.szkingdom.module.sync.zlw.SchemaGuard;
import com.szkingdom.module.sync.zlw.StreamSyncService;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.mapping.Environment;
import org.apache.ibatis.session.Configuration;
import org.apache.ibatis.session.SqlSession;
import org.apache.ibatis.session.SqlSessionFactory;
import org.apache.ibatis.session.SqlSessionFactoryBuilder;
import org.apache.ibatis.transaction.jdbc.JdbcTransactionFactory;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.support.DefaultListableBeanFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.datasource.DriverManagerDataSource;

import javax.sql.DataSource;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.HashMap;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 端到端：两个库分别当证联网和互联网（默认 H2 的 MySQL 模式，可用 -Dsync.it.mysql 换成真实 MySQL 8），
 * 接口走进程内调用（含签名校验和 JSON 序列化），
 * 跑完整的同步流程：增量双向、按列合并、加密落库、删除日志、用户比对、镜像快照、附件、清理、对账。
 */
class SyncEndToEndTest {

    private static final String KEY = "0123456789abcdef0123456789abcdef";
    private static final String SIGN_KEY = "end-to-end-test-sign-key";
    private static final String MIGRATION = "db/migration/V1_0_3_20261215_160000__sync_tables_and_time_columns_xuyz.sql";

    /** 删除日志拦截器用的业务 Mapper。 */
    public interface OrgInfoMapper {
        @Delete("<script>DELETE FROM TSGZ_NOTICE_ORG_INFO WHERE NOTICE_ID = #{noticeId} AND ORG_CODE IN "
            + "<foreach collection='orgs' item='o' open='(' separator=',' close=')'>#{o}</foreach></script>")
        int deleteOrgs(@Param("noticeId") String noticeId, @Param("orgs") List<String> orgs);
    }

    /** 审核通过生成指标明细：和 IndicatorDataDao 的 saveBatch、deleteByConditions 同样写法。 */
    public interface IndicatorDataMapper {
        @Insert("<script>INSERT INTO TSGZ_INDICATOR_DATA (ORG_CODE, REPORT_YEAR, REPORT_PERIOD, PARENT_ID, INDICATOR_CODE, "
            + "INDICATOR_VALUE, REMARK, REPORT_VERSION, CREATED_AT, UPDATED_AT) VALUES "
            + "<foreach collection='list' item='item' separator=','>(#{item.orgCode,jdbcType=VARCHAR}, '2026', '年报', "
            + "#{item.parentId,jdbcType=VARCHAR}, #{item.indicatorCode,jdbcType=VARCHAR}, #{item.indicatorValue,jdbcType=VARCHAR}, "
            + "#{item.remark,jdbcType=VARCHAR}, #{item.reportVersion,jdbcType=VARCHAR}, "
            + "IFNULL(#{item.createdAt,jdbcType=TIMESTAMP}, NOW()), IFNULL(#{item.createdAt,jdbcType=TIMESTAMP}, NOW()))</foreach></script>")
        int saveBatch(@Param("list") List<Map<String, Object>> list);

        @Delete("<script>DELETE FROM TSGZ_INDICATOR_DATA WHERE "
            + "<foreach collection='list' item='item' separator=' OR ' open='(' close=')'>(ORG_CODE = #{item.orgCode} "
            + "AND REPORT_YEAR = #{item.reportYear} AND "
            + "<foreach collection='item.indicatorCodePrefixes' item='prefix' separator=' OR ' open='(' close=')'>"
            + "INDICATOR_CODE LIKE concat(#{prefix}, '%')</foreach>)</foreach></script>")
        int deleteByConditions(@Param("list") List<Map<String, Object>> list);
    }

    /** 一端的组件。 */
    static final class Side {
        final DataSource ds;
        final JdbcTemplate jdbc;
        final SyncDb db;
        final RowStore store;
        final SyncStateStore state;
        final RowApplier applier;
        final StorageCrypto crypto;
        final FileStorage files;
        final Path fileRoot;

        Side(String name, boolean internet, SyncProperties props, Path fileRoot) throws Exception {
            this.ds = dataSource(name);
            DataSource d = ds;
            this.jdbc = new JdbcTemplate(d);
            this.db = new SyncDb(d);
            this.crypto = internet ? new StorageCrypto(true, "v1", Map.of("v1", KEY)) : new StorageCrypto(false, "v1", Map.of());
            this.store = new RowStore(jdbc, new TableMetaCache(jdbc), crypto);
            this.state = new SyncStateStore(db);
            this.applier = new RowApplier(db, store, internet ? state::isNoticeCleaned : id -> false);
            this.files = new FileStorage(store, jdbc, props.getFile());
            this.fileRoot = fileRoot;
            createSchema();
        }

        void createSchema() throws Exception {
            String sql;
            try (InputStream in = getClass().getClassLoader().getResourceAsStream(MIGRATION)) {
                sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            }
            // 只取迁移脚本第 1 部分（同步状态表）在 H2 上执行；业务表用下面的简化结构
            String part1 = sql.substring(sql.indexOf("CREATE TABLE SYNC_CURSOR"), sql.indexOf("-- ===================================================================== 2."));
            for (String stmt : part1.split(";")) {
                if (!stmt.isBlank()) {
                    jdbc.execute(stmt);
                }
            }
            String ts = "DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP";
            jdbc.execute("CREATE TABLE TSGZ_NOTICE_INFO (NOTICE_ID VARCHAR(32) PRIMARY KEY, NOTICE_TYPE VARCHAR(16), "
                + "TITLE VARCHAR(64), CREATED_AT DATETIME, UPDATED_AT " + ts + ")");
            jdbc.execute("CREATE TABLE TSGZ_NOTICE_ORG_INFO (ID BIGINT PRIMARY KEY, NOTICE_ID VARCHAR(32), ORG_CODE VARCHAR(32), "
                + "STATUS VARCHAR(16), CREATED_AT DATETIME, UPDATED_AT " + ts + ")");
            jdbc.execute("CREATE TABLE TSGZ_ANNUAL_INDICATOR_REPORT_RECORD (ID BIGINT AUTO_INCREMENT PRIMARY KEY, ORG_CODE VARCHAR(32), "
                + "NOTICE_ID VARCHAR(32), ORG_INFO MEDIUMTEXT, STAFF_INPUT MEDIUMTEXT, AUDIT_STATUS VARCHAR(32), "
                + "AUDIT_OPTION VARCHAR(500), AMOUNT DECIMAL(18,4), CREATED_AT DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL, "
                + "UPDATED_AT " + ts + " NOT NULL)");
            jdbc.execute("CREATE TABLE TSGZ_REALTIME_INDICATOR_REPORT_RECORD (ID BIGINT AUTO_INCREMENT PRIMARY KEY, "
                + "NOTICE_ID VARCHAR(32), IT_EXECUTIVE MEDIUMTEXT, CREATED_AT DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL, "
                + "UPDATED_AT " + ts + " NOT NULL)");
            jdbc.execute("CREATE TABLE TSGZ_WARN_ATTACHMENT (ATTACHMENT_ID VARCHAR(32) PRIMARY KEY, BIZ_ID VARCHAR(32), "
                + "FILE_ID VARCHAR(64), CREATED_AT DATETIME DEFAULT CURRENT_TIMESTAMP NOT NULL)");
            jdbc.execute("CREATE TABLE TSGZ_INDICATOR_DATA (ID BIGINT AUTO_INCREMENT PRIMARY KEY, ORG_CODE VARCHAR(32), "
                + "REPORT_YEAR VARCHAR(16), REPORT_PERIOD VARCHAR(16), PARENT_ID VARCHAR(32), INDICATOR_CODE VARCHAR(32), "
                + "INDICATOR_VALUE VARCHAR(2200), REMARK VARCHAR(1100), REPORT_VERSION VARCHAR(32), CREATED_AT DATETIME, UPDATED_AT DATETIME)");
            jdbc.execute("CREATE TABLE KOCA_USER_PWD (USER_NO VARCHAR(32) PRIMARY KEY, PWD VARCHAR(64), PWD_STATUS VARCHAR(2), "
                + "UPDATE_TIME DATETIME, WRONG_TIME INT DEFAULT 0)");
            jdbc.execute("CREATE TABLE KOCA_USER_ROLE_INFO (USER_NO VARCHAR(32), ROLE_NO VARCHAR(8), TENANT_ID VARCHAR(32), "
                + "PRIMARY KEY (USER_NO, ROLE_NO, TENANT_ID))");
            jdbc.execute("CREATE TABLE KOCA_SYS_DICTIONARY_ITEM (DICT_CODE VARCHAR(32), ORG_CODE VARCHAR(8), DICT_ITEM VARCHAR(32), "
                + "ITEM_NAME VARCHAR(64), PRIMARY KEY (DICT_CODE, ORG_CODE, DICT_ITEM))");
            jdbc.execute("CREATE TABLE KOCA_FILE_INFO (FILE_CODE VARCHAR(64) PRIMARY KEY, FILE_NAME VARCHAR(255), FILE_SIZE BIGINT, "
                + "STORAGE_PATH VARCHAR(1024), STORAGE_NAME VARCHAR(255), STATE INT)");
            jdbc.execute("CREATE TABLE KOCA_FILE_STORAGE_CONFIG_INFO (BIZ_TYPE VARCHAR(64), STORAGE_WAY VARCHAR(32), "
                + "STORAGE_ROOT_PATH VARCHAR(1024), STORAGE_CHILD_PATH VARCHAR(1024))");
            jdbc.update("INSERT INTO KOCA_FILE_STORAGE_CONFIG_INFO VALUES ('NOTICE', 'local', ?, '')", fileRoot.toString());
            createTechRiskSchema();
        }

        /** 科技风险：3 张有外键的配置表、8 张跑批结果表，外键和生产库一致（简化了列）。 */
        void createTechRiskSchema() {
            jdbc.execute("CREATE TABLE TB_M_TR_MODEL_VER (ID VARCHAR(64) PRIMARY KEY, VERSION_NO VARCHAR(32), GMT_CREATED DATETIME)");
            jdbc.execute("CREATE TABLE TB_M_TR_SUM_STRATEGY (ID VARCHAR(32) PRIMARY KEY, STRATEGY_NAME VARCHAR(200))");
            jdbc.execute("CREATE TABLE TB_M_TR_VER_SUM_STRATEGY (VERSION_ID VARCHAR(32), STRATEGY_ID VARCHAR(32), SORT_NO INT, "
                + "PRIMARY KEY (VERSION_ID, STRATEGY_ID), FOREIGN KEY (STRATEGY_ID) REFERENCES TB_M_TR_SUM_STRATEGY (ID), "
                + "FOREIGN KEY (VERSION_ID) REFERENCES TB_M_TR_MODEL_VER (ID))");
            jdbc.execute("CREATE TABLE TB_M_TR_RUN_BATCH (ID VARCHAR(64) PRIMARY KEY, TENANT_ID VARCHAR(64), MODEL_ID VARCHAR(64) NOT NULL, "
                + "BATCH_STATUS VARCHAR(20) NOT NULL, OBJECT_COUNT INT NOT NULL, ERROR_SUMMARY VARCHAR(2000), GMT_STARTED DATETIME, "
                + "GMT_FINISHED DATETIME, GMT_CREATED DATETIME NOT NULL, REVISION INT NOT NULL, "
                + "STAT_STATUS VARCHAR(20) DEFAULT 'NONE' NOT NULL)");
            jdbc.execute("CREATE TABLE TB_M_TR_RUN_SUM_STRATEGY (ID VARCHAR(32) PRIMARY KEY, TENANT_ID VARCHAR(32), "
                + "BATCH_ID VARCHAR(32) NOT NULL, STRATEGY_NAME VARCHAR(200), SORT_NO INT, GMT_CREATED TIMESTAMP(0) NOT NULL, "
                + "UNIQUE (TENANT_ID, BATCH_ID, ID), FOREIGN KEY (BATCH_ID) REFERENCES TB_M_TR_RUN_BATCH (ID))");
            jdbc.execute("CREATE TABLE TB_M_TR_RUN_SUM_GROUP (ID VARCHAR(32) PRIMARY KEY, TENANT_ID VARCHAR(32), "
                + "BATCH_ID VARCHAR(32) NOT NULL, SUMMARY_STRATEGY_ID VARCHAR(32) NOT NULL, GROUP_NAME VARCHAR(200), "
                + "MEMBER_COUNT INT, GMT_CREATED TIMESTAMP(0) NOT NULL, UNIQUE (TENANT_ID, BATCH_ID, ID), "
                + "UNIQUE (TENANT_ID, BATCH_ID, ID, SUMMARY_STRATEGY_ID), FOREIGN KEY (TENANT_ID, BATCH_ID, SUMMARY_STRATEGY_ID) "
                + "REFERENCES TB_M_TR_RUN_SUM_STRATEGY (TENANT_ID, BATCH_ID, ID))");
            jdbc.execute("CREATE TABLE TB_M_TR_RUN_OBJECT (ID VARCHAR(64) PRIMARY KEY, TENANT_ID VARCHAR(64), BATCH_ID VARCHAR(64) NOT NULL, "
                + "OBJECT_CODE VARCHAR(100), OBJECT_NAME VARCHAR(200), FINAL_SCORE DECIMAL(26,8), GRADE_NAME VARCHAR(30), "
                + "UNIQUE (TENANT_ID, BATCH_ID, ID))");
            jdbc.execute("CREATE TABLE TB_M_TR_RUN_SUM_MEMBER (ID VARCHAR(32) PRIMARY KEY, TENANT_ID VARCHAR(32), "
                + "BATCH_ID VARCHAR(32) NOT NULL, SUMMARY_GROUP_ID VARCHAR(32) NOT NULL, RUN_OBJECT_ID VARCHAR(32) NOT NULL, "
                + "OBJECT_NAME VARCHAR(200), GMT_CREATED TIMESTAMP(0) NOT NULL, "
                + "FOREIGN KEY (TENANT_ID, BATCH_ID, SUMMARY_GROUP_ID) REFERENCES TB_M_TR_RUN_SUM_GROUP (TENANT_ID, BATCH_ID, ID), "
                + "FOREIGN KEY (TENANT_ID, BATCH_ID, RUN_OBJECT_ID) REFERENCES TB_M_TR_RUN_OBJECT (TENANT_ID, BATCH_ID, ID))");
            jdbc.execute("CREATE TABLE TB_M_TR_RUN_SCORE (ID VARCHAR(64) PRIMARY KEY, TENANT_ID VARCHAR(64), "
                + "RUN_OBJECT_ID VARCHAR(64) NOT NULL, METRIC_CODE VARCHAR(100), RAW_VALUE VARCHAR(1000), "
                + "SCORE_VALUE DECIMAL(26,8), SORT_NO INT NOT NULL)");
            jdbc.execute("CREATE TABLE TB_M_TR_RUN_STAT (ID VARCHAR(32) PRIMARY KEY, TENANT_ID VARCHAR(32), BATCH_ID VARCHAR(32) NOT NULL, "
                + "RUN_OBJECT_ID VARCHAR(32) NOT NULL, METRIC_CODE VARCHAR(100), RAW_VALUE VARCHAR(2000), NUMERIC_VALUE DECIMAL(50,8), "
                + "MATCHED_FLAG CHAR(1), GMT_CREATED TIMESTAMP(0) NOT NULL, DISTINCT_VALUES TEXT)");
            jdbc.execute("CREATE TABLE TB_M_TR_RUN_STAT_RESULT (ID VARCHAR(32) PRIMARY KEY, TENANT_ID VARCHAR(32), "
                + "BATCH_ID VARCHAR(32) NOT NULL, METRIC_CODE VARCHAR(100), SCOPE_TYPE VARCHAR(20), RESULT_VALUE DECIMAL(50,8), "
                + "GMT_CREATED TIMESTAMP(0) NOT NULL, SUMMARY_STRATEGY_ID VARCHAR(32), SUMMARY_GROUP_ID VARCHAR(32), "
                + "FOREIGN KEY (TENANT_ID, BATCH_ID, SUMMARY_GROUP_ID, SUMMARY_STRATEGY_ID) "
                + "REFERENCES TB_M_TR_RUN_SUM_GROUP (TENANT_ID, BATCH_ID, ID, SUMMARY_STRATEGY_ID), "
                + "FOREIGN KEY (TENANT_ID, BATCH_ID, SUMMARY_STRATEGY_ID) REFERENCES TB_M_TR_RUN_SUM_STRATEGY (TENANT_ID, BATCH_ID, ID))");
        }

        /**
         * 写一个科技风险批次：1 个汇总策略和分组、objects 个对象（每个对象 2 条评分、1 条统计明细）、1 条统计结果。
         */
        void runBatch(String model, String id, String status, String created, int objects) {
            jdbc.update("INSERT INTO TB_M_TR_RUN_BATCH (ID, TENANT_ID, MODEL_ID, BATCH_STATUS, OBJECT_COUNT, GMT_STARTED, "
                + "GMT_FINISHED, GMT_CREATED, REVISION, STAT_STATUS) VALUES (?, 'T1', ?, ?, ?, ?, ?, ?, 3, 'SUCCESS')",
                id, model, status, objects, created, "RUNNING".equals(status) ? null : created, created);
            jdbc.update("INSERT INTO TB_M_TR_RUN_SUM_STRATEGY VALUES (?, 'T1', ?, '按地区', 1, ?)", id + "S", id, created);
            jdbc.update("INSERT INTO TB_M_TR_RUN_SUM_GROUP VALUES (?, 'T1', ?, ?, '上海', ?, ?)", id + "G", id, id + "S", objects, created);
            for (int i = 1; i <= objects; i++) {
                String o = id + "O" + i;
                jdbc.update("INSERT INTO TB_M_TR_RUN_OBJECT VALUES (?, 'T1', ?, ?, ?, ?, ?)", o, id, "ORG" + i, "机构" + i,
                    new BigDecimal("87.12500000"), "A");
                jdbc.update("INSERT INTO TB_M_TR_RUN_SUM_MEMBER VALUES (?, 'T1', ?, ?, ?, ?, ?)", id + "M" + i, id, id + "G", o, "机构" + i, created);
                jdbc.update("INSERT INTO TB_M_TR_RUN_SCORE VALUES (?, 'T1', ?, '1020102', '是', 10.5, 1)", o + "C1", o);
                jdbc.update("INSERT INTO TB_M_TR_RUN_SCORE VALUES (?, 'T1', ?, '1030101', NULL, 0, 2)", o + "C2", o);
                jdbc.update("INSERT INTO TB_M_TR_RUN_STAT VALUES (?, 'T1', ?, ?, '1020102', '120', 120, '1', ?, ?)",
                    o + "T", id, o, created, "[\"是\",\"否\"]");
            }
            jdbc.update("INSERT INTO TB_M_TR_RUN_STAT_RESULT VALUES (?, 'T1', ?, '1020102', 'ALL', 1234.5, ?, ?, ?)",
                id + "R", id, created, id + "S", id + "G");
        }

        /** 一个批次在各结果表里的行：表名 → 主键 → 整行摘要。 */
        Map<String, Map<String, String>> batchDigests(String id) {
            Map<String, Map<String, String>> result = new java.util.LinkedHashMap<>();
            for (SyncTable t : SyncRegistry.batchTables()) {
                Map<String, String> rows = new java.util.TreeMap<>();
                for (Map<String, String> row : store.pageByBatch(t, id, null, 10_000, Long.MAX_VALUE).rows()) {
                    rows.put(com.szkingdom.module.sync.core.PkKey.of(t, row), com.szkingdom.module.sync.core.Digests.rowDigest(row));
                }
                result.put(t.name(), rows);
            }
            return result;
        }

        List<String> batchIds() {
            return jdbc.queryForList("SELECT ID FROM TB_M_TR_RUN_BATCH ORDER BY ID", String.class);
        }

        int batchRows(String id) {
            int n = 0;
            for (SyncTable t : SyncRegistry.batchTables()) {
                n += count("SELECT COUNT(*) FROM " + t.name() + " WHERE " + t.batchFilter(), id);
            }
            return n;
        }

        /**
         * 默认用 H2（MySQL 模式）。指定 -Dsync.it.mysql=jdbc:mysql://localhost:3306/ 时改用真实 MySQL 8，
         * 每次新建两个库（用户名、密码取 sync.it.user / sync.it.password，默认 sync / sync）。
         */
        static DataSource dataSource(String name) {
            String mysql = System.getProperty("sync.it.mysql");
            String db = name + "_" + UUID.randomUUID().toString().substring(0, 8);
            if (mysql == null || mysql.isBlank()) {
                return new DriverManagerDataSource("jdbc:h2:mem:" + db + ";MODE=MySQL;DB_CLOSE_DELAY=-1", "sa", "");
            }
            String user = System.getProperty("sync.it.user", "sync");
            String password = System.getProperty("sync.it.password", "sync");
            String options = "?useUnicode=true&characterEncoding=utf8&allowPublicKeyRetrieval=true&useSSL=false";
            new JdbcTemplate(new DriverManagerDataSource(mysql + options, user, password))
                .execute("CREATE DATABASE " + db + " DEFAULT CHARSET utf8mb4");
            return new DriverManagerDataSource(mysql + db + options, user, password);
        }

        String one(String sql, Object... args) {
            return jdbc.queryForObject(sql, String.class, args);
        }

        int count(String sql, Object... args) {
            Integer n = jdbc.queryForObject(sql, Integer.class, args);
            return n == null ? 0 : n;
        }
    }

    @TempDir
    Path tmp;

    private Side zlw;
    private Side internet;
    private SyncProperties zlwProps;
    private InternetSyncService internetService;
    private InternetCleanupJob cleanup;
    private StreamSyncService stream;
    private ScanSyncService scan;
    private MirrorSyncService mirror;
    private RunBatchSyncService runBatch;
    /** 证联网调用互联网各接口的次数。 */
    private final Map<String, Integer> calls = new java.util.concurrent.ConcurrentHashMap<>();
    private RetryService retry;
    private ReconService recon;
    private ZlwFileSync fileSync;
    private SchemaGuard guard;
    private SnapshotCacheEvictor evictor;

    @BeforeEach
    void setUp() throws Exception {
        Path zRoot = Files.createDirectories(tmp.resolve("zlw-files"));
        Path iRoot = Files.createDirectories(tmp.resolve("internet-files"));
        zlwProps = props("zlw");
        zlwProps.getFile().setPathMappings(List.of(iRoot + "=" + zRoot));
        SyncProperties internetProps = props("internet");
        internetProps.getFile().setPathMappings(List.of(zRoot + "=" + iRoot));
        internetProps.getCleanup().setEnabled(true);

        zlw = new Side("zlw", false, zlwProps, zRoot);
        internet = new Side("internet", true, internetProps, iRoot);

        evictor = new SnapshotCacheEvictor(List.of(), new DefaultListableBeanFactory().getBeanProvider(StringRedisTemplate.class));
        internetService = new InternetSyncService(internetProps, internet.db, internet.store, internet.applier, internet.state,
            new DeleteLogReader(internet.state, internet.store), internet.files, evictor);
        cleanup = new InternetCleanupJob(internetProps, internet.db, internet.state);

        SyncSigner zlwSigner = new SyncSigner(SIGN_KEY, 300);
        SyncSigner internetSigner = new SyncSigner(SIGN_KEY, 300);
        InternetSyncClient client = new InternetSyncClient(zlwProps, zlwSigner, (action, sig, body) -> {
            calls.merge(action, 1, Integer::sum);
            try {
                internetSigner.verify(action, sig[0], sig[1], sig[2], body);
                return new InternetSyncClient.Transport.Response(200, SyncJson.write(internetService.handle(action, body)));
            } catch (RuntimeException e) {
                return new InternetSyncClient.Transport.Response(500, String.valueOf(e).getBytes(StandardCharsets.UTF_8));
            }
        });
        guard = new SchemaGuard(zlw.store.metaCache());
        fileSync = new ZlwFileSync(zlw.files, client, zlw.state, zlwProps.getFile());
        MergeRunner merger = new MergeRunner(zlw.db, zlw.applier, zlw.state, client, fileSync);
        stream = new StreamSyncService(zlwProps, client, zlw.store, zlw.applier, merger, zlw.state,
            new DeleteLogReader(zlw.state, zlw.store), guard);
        scan = new ScanSyncService(client, zlw.store, merger, zlw.state, guard);
        mirror = new MirrorSyncService(client, zlw.store, guard);
        zlwProps.getRunBatch().setPageRows(2);   // 小页，覆盖按主键分页
        runBatch = new RunBatchSyncService(client, zlw.store, guard, zlwProps);
        retry = new RetryService(zlw.store, merger, zlw.state, guard, 200);
        recon = new ReconService(zlwProps, zlw.db, client, guard);
    }

    @AfterEach
    void tearDown() {
        evictor.shutdown();
    }

    private static SyncProperties props(String role) {
        SyncProperties p = new SyncProperties();
        p.setEnabled(true);
        p.setRole(role);
        p.setSignKey(SIGN_KEY);
        p.setPageMaxRows(2);   // 小页，覆盖分页和游标
        p.setLookbackSeconds(300);
        p.getFile().setChunkSize(7);   // 小分片，覆盖多分片传输
        return p;
    }

    private void cycle() {
        stream.runOnce();
        scan.runOnce();
        retry.runOnce();
        mirror.runOnce();
    }

    @Test
    void fullSyncScenario() throws Exception {
        // ---------- 1. 新数据双向：证联网发通知，互联网填报（加密落库）和建用户
        zlw.jdbc.update("INSERT INTO TSGZ_NOTICE_INFO (NOTICE_ID, NOTICE_TYPE, TITLE, CREATED_AT) VALUES ('N1', 'BS_NOTICE', '年报', CURRENT_TIMESTAMP)");
        zlw.jdbc.update("INSERT INTO TSGZ_NOTICE_ORG_INFO (ID, NOTICE_ID, ORG_CODE, STATUS, CREATED_AT) VALUES (1, 'N1', 'A', 'TODO', CURRENT_TIMESTAMP)");
        zlw.jdbc.update("INSERT INTO TSGZ_NOTICE_ORG_INFO (ID, NOTICE_ID, ORG_CODE, STATUS, CREATED_AT) VALUES (2, 'N1', 'B', 'TODO', CURRENT_TIMESTAMP)");
        internet.jdbc.update("INSERT INTO TSGZ_ANNUAL_INDICATOR_REPORT_RECORD (ORG_CODE, NOTICE_ID, ORG_INFO, AUDIT_STATUS, AMOUNT) VALUES ('A', 'N1', ?, 'WAIT', 12.5000)",
            internet.crypto.encrypt("机构信息"));
        internet.jdbc.update("INSERT INTO KOCA_USER_PWD (USER_NO, PWD, PWD_STATUS, WRONG_TIME) VALUES ('U1', 'p1', '0', 0)");
        internet.jdbc.update("INSERT INTO KOCA_USER_ROLE_INFO VALUES ('U1', 'R1', 'T')");
        zlw.jdbc.update("INSERT INTO KOCA_SYS_DICTIONARY_ITEM VALUES ('SEX', '0', '1', '男'), ('SEX', '0', '2', '女')");
        // 上线前已有的数据：4 个月前发的任务通知和主动报送，最近 10 分钟内没有改动
        zlw.jdbc.update("INSERT INTO TSGZ_NOTICE_INFO (NOTICE_ID, NOTICE_TYPE, TITLE, CREATED_AT, UPDATED_AT) VALUES "
            + "('OLD', 'BS_NOTICE', '旧任务', TIMESTAMPADD(MONTH, -4, CURRENT_TIMESTAMP), TIMESTAMPADD(MINUTE, -10, CURRENT_TIMESTAMP)), "
            + "('SELF', 'ZD_NOTICE', '主动报送', TIMESTAMPADD(MONTH, -4, CURRENT_TIMESTAMP), TIMESTAMPADD(MINUTE, -10, CURRENT_TIMESTAMP))");
        internet.jdbc.update("INSERT INTO TSGZ_ANNUAL_INDICATOR_REPORT_RECORD (ORG_CODE, NOTICE_ID, ORG_INFO, AUDIT_STATUS, UPDATED_AT) "
            + "VALUES ('A', 'OLD', ?, 'PASS', TIMESTAMPADD(MINUTE, -10, CURRENT_TIMESTAMP))", internet.crypto.encrypt("旧填报"));
        internet.jdbc.update("INSERT INTO KOCA_SYS_DICTIONARY_ITEM VALUES ('SEX', '0', '2', '女士'), ('SEX', '0', '9', '多余')");

        cycle();

        assertEquals("机构信息", zlw.one("SELECT ORG_INFO FROM TSGZ_ANNUAL_INDICATOR_REPORT_RECORD WHERE ORG_CODE = 'A' AND NOTICE_ID = 'N1'"), "证联网存明文");
        assertEquals(0, new java.math.BigDecimal("12.5").compareTo(
            zlw.jdbc.queryForObject("SELECT AMOUNT FROM TSGZ_ANNUAL_INDICATOR_REPORT_RECORD WHERE ID = 1", java.math.BigDecimal.class)));
        assertEquals("年报", internet.one("SELECT TITLE FROM TSGZ_NOTICE_INFO WHERE NOTICE_ID = 'N1'"));
        assertEquals(2, internet.count("SELECT COUNT(*) FROM TSGZ_NOTICE_ORG_INFO"));
        assertEquals("p1", zlw.one("SELECT PWD FROM KOCA_USER_PWD WHERE USER_NO = 'U1'"));
        assertEquals(1, zlw.count("SELECT COUNT(*) FROM KOCA_USER_ROLE_INFO"));
        assertEquals(List.of("男", "女"), internet.jdbc.queryForList(
            "SELECT ITEM_NAME FROM KOCA_SYS_DICTIONARY_ITEM ORDER BY DICT_ITEM", String.class), "镜像表以证联网为准");
        assertEquals(sameTime("TSGZ_ANNUAL_INDICATOR_REPORT_RECORD", "ID = 1"), true);

        // ---------- 2. 两边改同一行的不同列：都保留；互联网落库仍是密文
        zlw.jdbc.update("UPDATE TSGZ_ANNUAL_INDICATOR_REPORT_RECORD SET AUDIT_STATUS = 'PASS' WHERE ID = 1");
        internet.jdbc.update("UPDATE TSGZ_ANNUAL_INDICATOR_REPORT_RECORD SET STAFF_INPUT = ? WHERE ID = 1", internet.crypto.encrypt("人员投入"));
        cycle();
        for (Side s : List.of(zlw, internet)) {
            assertEquals("PASS", s.one("SELECT AUDIT_STATUS FROM TSGZ_ANNUAL_INDICATOR_REPORT_RECORD WHERE ID = 1"));
            assertEquals("人员投入", s.crypto.decrypt(s.one("SELECT STAFF_INPUT FROM TSGZ_ANNUAL_INDICATOR_REPORT_RECORD WHERE ID = 1")));
        }
        String raw = internet.one("SELECT ORG_INFO FROM TSGZ_ANNUAL_INDICATOR_REPORT_RECORD WHERE ID = 1");
        assertTrue(raw.startsWith("v1:"), "互联网落库是密文");
        assertTrue(sameTime("TSGZ_ANNUAL_INDICATOR_REPORT_RECORD", "ID = 1"));

        // ---------- 3. 同一列冲突：更新时间新的一边为准
        zlw.jdbc.update("UPDATE TSGZ_ANNUAL_INDICATOR_REPORT_RECORD SET AUDIT_OPTION = '证联网意见' WHERE ID = 1");
        internet.jdbc.update("UPDATE TSGZ_ANNUAL_INDICATOR_REPORT_RECORD SET AUDIT_OPTION = '互联网意见', "
            + "UPDATED_AT = TIMESTAMPADD(SECOND, 30, CURRENT_TIMESTAMP) WHERE ID = 1");
        cycle();
        assertEquals("互联网意见", zlw.one("SELECT AUDIT_OPTION FROM TSGZ_ANNUAL_INDICATOR_REPORT_RECORD WHERE ID = 1"));

        // ---------- 4. 业务通过 MyBatis 删除：拦截器记日志，同步后对方也删；回滚的删除不记
        SqlSessionFactory factory = mybatis(internet.ds);
        try (SqlSession session = factory.openSession(false)) {
            session.getMapper(OrgInfoMapper.class).deleteOrgs("N1", List.of("B"));
            session.rollback();
        }
        assertEquals(0, internet.count("SELECT COUNT(*) FROM SYNC_DELETE_LOG"));
        try (SqlSession session = factory.openSession(false)) {
            assertEquals(1, session.getMapper(OrgInfoMapper.class).deleteOrgs("N1", List.of("B", "X")));
            session.commit();
        }
        assertEquals("[\"2\"]", internet.one("SELECT PK_KEY FROM SYNC_DELETE_LOG"));
        cycle();
        assertEquals(1, zlw.count("SELECT COUNT(*) FROM TSGZ_NOTICE_ORG_INFO"));
        assertEquals(0, zlw.count("SELECT COUNT(*) FROM TSGZ_NOTICE_ORG_INFO WHERE ID = 2"));

        // ---------- 5. 用户：证联网改密码、互联网登录失败次数各自维护；证联网删角色，互联网跟着删
        zlw.jdbc.update("UPDATE KOCA_USER_PWD SET PWD = 'p2' WHERE USER_NO = 'U1'");
        internet.jdbc.update("UPDATE KOCA_USER_PWD SET WRONG_TIME = 3 WHERE USER_NO = 'U1'");
        zlw.jdbc.update("DELETE FROM KOCA_USER_ROLE_INFO WHERE USER_NO = 'U1'");
        cycle();
        assertEquals("p2", internet.one("SELECT PWD FROM KOCA_USER_PWD WHERE USER_NO = 'U1'"));
        assertEquals("3", internet.one("SELECT WRONG_TIME FROM KOCA_USER_PWD WHERE USER_NO = 'U1'"));
        assertEquals("0", zlw.one("SELECT WRONG_TIME FROM KOCA_USER_PWD WHERE USER_NO = 'U1'"));
        assertEquals(0, internet.count("SELECT COUNT(*) FROM KOCA_USER_ROLE_INFO"));

        // ---------- 6. 附件：互联网的附件下载到证联网，证联网的附件上传到互联网
        Path iFile = Files.createDirectories(internet.fileRoot.resolve("notice/2026")).resolve("a.txt");
        Files.writeString(iFile, "互联网附件内容-0123456789");
        internet.jdbc.update("INSERT INTO KOCA_FILE_INFO VALUES ('F1', 'a.txt', ?, ?, 'a.txt', 1)", Files.size(iFile), iFile.getParent().toString());
        internet.jdbc.update("INSERT INTO TSGZ_WARN_ATTACHMENT (ATTACHMENT_ID, BIZ_ID, FILE_ID) VALUES ('AT1', 'N1', 'F1')");
        Path zFile = Files.createDirectories(zlw.fileRoot.resolve("notice/2026")).resolve("b.txt");
        Files.writeString(zFile, "证联网附件");
        zlw.jdbc.update("INSERT INTO KOCA_FILE_INFO VALUES ('F2', 'b.txt', ?, ?, 'b.txt', 1)", Files.size(zFile), zFile.getParent().toString());
        zlw.jdbc.update("INSERT INTO TSGZ_WARN_ATTACHMENT (ATTACHMENT_ID, BIZ_ID, FILE_ID) VALUES ('AT2', 'N1', 'F2')");
        cycle();
        assertEquals(2, zlw.count("SELECT COUNT(*) FROM TSGZ_WARN_ATTACHMENT"));
        assertEquals("PENDING", zlw.one("SELECT STATUS FROM SYNC_FILE_TASK WHERE FILE_CODE = 'F1'"));
        fileSync.runDownloads();
        assertEquals("DONE", zlw.one("SELECT STATUS FROM SYNC_FILE_TASK WHERE FILE_CODE = 'F1'"));
        assertEquals("互联网附件内容-0123456789", Files.readString(zlw.fileRoot.resolve("notice/2026/a.txt")));
        assertEquals(zlw.fileRoot.resolve("notice/2026").toString(), zlw.one("SELECT STORAGE_PATH FROM KOCA_FILE_INFO WHERE FILE_CODE = 'F1'"));
        assertEquals("证联网附件", Files.readString(internet.fileRoot.resolve("notice/2026/b.txt")));
        assertEquals(2, internet.count("SELECT COUNT(*) FROM TSGZ_WARN_ATTACHMENT"));

        // ---------- 7. 互联网清理满 3 个月的任务通知，证联网保留；之后证联网再改也不会在互联网重建
        internet.jdbc.update("INSERT INTO TSGZ_REALTIME_INDICATOR_REPORT_RECORD (NOTICE_ID, IT_EXECUTIVE) VALUES ('N1', ?)",
            internet.crypto.encrypt("实时填报"));
        cycle();
        cycle();   // 第二轮把本端拉取进度告诉互联网
        assertEquals(1, zlw.count("SELECT COUNT(*) FROM TSGZ_ANNUAL_INDICATOR_REPORT_RECORD WHERE NOTICE_ID = 'OLD'"));
        assertEquals("实时填报", zlw.one("SELECT IT_EXECUTIVE FROM TSGZ_REALTIME_INDICATOR_REPORT_RECORD"));
        cleanup.runOnce();
        assertEquals(0, internet.count("SELECT COUNT(*) FROM TSGZ_NOTICE_INFO WHERE NOTICE_ID = 'OLD'"));
        assertEquals(0, internet.count("SELECT COUNT(*) FROM TSGZ_ANNUAL_INDICATOR_REPORT_RECORD WHERE NOTICE_ID = 'OLD'"));
        assertEquals(1, internet.count("SELECT COUNT(*) FROM TSGZ_NOTICE_INFO WHERE NOTICE_ID = 'SELF'"), "主动报送不清理");
        assertEquals(1, internet.count("SELECT COUNT(*) FROM TSGZ_NOTICE_INFO WHERE NOTICE_ID = 'N1'"), "未满 3 个月不清理");
        assertEquals(0, internet.count("SELECT COUNT(*) FROM SYNC_DELETE_LOG WHERE PK_KEY <> '[\"2\"]'"), "清理不写删除日志");
        zlw.jdbc.update("UPDATE TSGZ_NOTICE_INFO SET TITLE = '旧任务-改' WHERE NOTICE_ID = 'OLD'");
        cycle();
        assertEquals(0, internet.count("SELECT COUNT(*) FROM TSGZ_NOTICE_INFO WHERE NOTICE_ID = 'OLD'"), "清理后不重建");
        assertEquals(1, zlw.count("SELECT COUNT(*) FROM TSGZ_NOTICE_INFO WHERE NOTICE_ID = 'OLD'"), "证联网永久保留");
        assertEquals(0, zlw.count("SELECT COUNT(*) FROM SYNC_ERROR"), "没有遗留失败行");

        // ---------- 8. 对账：两边口径一致
        String from = java.time.LocalDate.now().minusDays(200).toString();
        String cutoff = com.szkingdom.module.sync.support.SyncTimes.format(java.time.LocalDateTime.now().minusMonths(3).plusDays(1).withNano(0));
        for (String table : List.of("TSGZ_NOTICE_INFO", "TSGZ_ANNUAL_INDICATOR_REPORT_RECORD")) {
            var t = SyncRegistry.require(table);
            assertEquals(ReconQueries.countByDay(zlw.jdbc, t, from, cutoff), ReconQueries.countByDay(internet.jdbc, t, from, cutoff), table);
        }
        recon.runOnce();

        // ---------- 9. 表结构不一致的表暂停同步
        internet.jdbc.execute("ALTER TABLE KOCA_SYS_DICTIONARY_ITEM ADD COLUMN EXTRA VARCHAR(8)");
        internet.store.metaCache().clear();
        stream.runOnce();
        assertTrue(guard.blockedTables().contains("KOCA_SYS_DICTIONARY_ITEM"));
        assertFalse(guard.blockedTables().contains("TSGZ_ANNUAL_INDICATOR_REPORT_RECORD"));
    }

    @Test
    void staleWriteIsRejectedAndConvergesNextCycle() {
        // 读取后又被业务改过：写入放弃、记失败表，下一轮按最新数据合并成功
        zlw.jdbc.update("INSERT INTO TSGZ_NOTICE_INFO (NOTICE_ID, NOTICE_TYPE, TITLE, CREATED_AT) VALUES ('N2', 'BS_NOTICE', 'v1', CURRENT_TIMESTAMP)");
        cycle();
        zlw.jdbc.update("UPDATE TSGZ_NOTICE_INFO SET TITLE = 'v2' WHERE NOTICE_ID = 'N2'");
        // 模拟“读取后、写入前”互联网被改：直接改互联网，再用旧快照的期望摘要写入
        Map<String, String> stale = internet.store.fetch(SyncRegistry.require("TSGZ_NOTICE_INFO"), List.of("[\"N2\"]")).get("[\"N2\"]");
        internet.jdbc.update("UPDATE TSGZ_NOTICE_INFO SET TITLE = 'v3' WHERE NOTICE_ID = 'N2'");
        var result = internet.applier.applyBatch(SyncRegistry.require("TSGZ_NOTICE_INFO"), List.of(
            com.szkingdom.module.sync.core.RowOp.update(List.of("N2"), Map.of("TITLE", "v2"),
                com.szkingdom.module.sync.core.Digests.rowDigest(stale))));
        assertEquals(com.szkingdom.module.sync.core.ApplyResult.Status.CONFLICT, result.get(0).status());
        assertEquals("v3", internet.one("SELECT TITLE FROM TSGZ_NOTICE_INFO WHERE NOTICE_ID = 'N2'"));
        cycle();
        String z = zlw.one("SELECT TITLE FROM TSGZ_NOTICE_INFO WHERE NOTICE_ID = 'N2'");
        assertEquals(z, internet.one("SELECT TITLE FROM TSGZ_NOTICE_INFO WHERE NOTICE_ID = 'N2'"), "两边收敛");
        assertNotEquals("v1", z);
    }

    @Test
    void recordIdCollisionIsNotMergedAndRecoversAfterRekey() {
        // 证联网自己新建的记录在号段 1 亿以上；同步到互联网后，MySQL 会把互联网的自增值推高到同一号段（12-15 实测）
        String t = "TSGZ_ANNUAL_INDICATOR_REPORT_RECORD";
        zlw.jdbc.update("INSERT INTO " + t + " (ID, ORG_CODE, NOTICE_ID, AUDIT_STATUS) VALUES (100000001, 'Z1', 'N1', 'WAIT')");
        cycle();
        assertEquals("Z1", internet.one("SELECT ORG_CODE FROM " + t + " WHERE ID = 100000001"));

        // 推高后：互联网新建的记录落进证联网号段（照常同步、告警），同一轮两边又各建了同一个 ID（撞号）
        internet.jdbc.update("INSERT INTO " + t + " (ID, ORG_CODE, NOTICE_ID, AUDIT_STATUS) VALUES (100000002, 'I1', 'N1', 'WAIT')");
        zlw.jdbc.update("INSERT INTO " + t + " (ID, ORG_CODE, NOTICE_ID, AUDIT_STATUS) VALUES (100000003, 'Z2', 'N1', 'WAIT')");
        internet.jdbc.update("INSERT INTO " + t + " (ID, ORG_CODE, NOTICE_ID, AUDIT_STATUS) VALUES (100000003, 'I2', 'N1', 'WAIT')");
        cycle();
        assertEquals("I1", zlw.one("SELECT ORG_CODE FROM " + t + " WHERE ID = 100000002"), "号段内的互联网新记录照常同步");
        assertEquals("Z2", zlw.one("SELECT ORG_CODE FROM " + t + " WHERE ID = 100000003"), "撞号不合并，证联网的记录不被覆盖");
        assertEquals("I2", internet.one("SELECT ORG_CODE FROM " + t + " WHERE ID = 100000003"), "撞号不合并，互联网的记录不被覆盖");
        assertEquals(1, zlw.count("SELECT COUNT(*) FROM SYNC_ERROR WHERE TABLE_NAME = ? AND PK_KEY = ? AND ERROR_MSG LIKE '%撞号%'",
            t, "[\"100000003\"]"));
        cycle();
        assertEquals("I2", internet.one("SELECT ORG_CODE FROM " + t + " WHERE ID = 100000003"), "重试时仍然拦住");

        // 人工处理：互联网那条改用新 ID，下一轮两条记录各自同步到对方，失败记录清掉
        internet.jdbc.update("UPDATE " + t + " SET ID = 100000004 WHERE ID = 100000003");
        cycle();
        cycle();
        assertEquals("Z2", internet.one("SELECT ORG_CODE FROM " + t + " WHERE ID = 100000003"));
        assertEquals("I2", zlw.one("SELECT ORG_CODE FROM " + t + " WHERE ID = 100000004"));
        assertEquals(0, zlw.count("SELECT COUNT(*) FROM SYNC_ERROR"));
    }

    @Test
    void techRiskLatestBatchPerModelIsPushedWholeAndConfigMirroredInForeignKeyOrder() {
        // ---------- 1. 证联网：模型 M1 有旧的成功批次 B0、最新成功批次 B1、还在跑的 B2、更晚但失败的 B3；模型 M2 有 C1。
        //               互联网：上线初始化带过来的 B0，和一个自己跑的 B9（关跑批开关之前）
        zlw.runBatch("M1", "B0", "SUCCESS", "2026-11-20 08:00:00", 2);
        zlw.runBatch("M1", "B1", "SUCCESS", "2026-12-10 08:00:00", 3);
        zlw.runBatch("M1", "B2", "RUNNING", "2026-12-12 08:00:00", 2);
        zlw.runBatch("M1", "B3", "FAILED", "2026-12-14 08:00:00", 1);
        zlw.runBatch("M2", "C1", "SUCCESS", "2026-12-05 08:00:00", 1);
        internet.runBatch("M1", "B0", "SUCCESS", "2026-11-20 08:00:00", 2);
        internet.runBatch("M1", "B9", "SUCCESS", "2026-12-11 08:00:00", 2);
        cycle();   // 表结构核对

        // ---------- 2. 每个模型只推最新成功批次（和页面取法一致），互联网其他批次整组删掉
        runBatch.runOnce();
        assertEquals(List.of("B1", "C1"), internet.batchIds());
        assertEquals(zlw.batchDigests("B1"), internet.batchDigests("B1"));
        assertEquals(zlw.batchDigests("C1"), internet.batchDigests("C1"));
        assertEquals(1 + 1 + 1 + 3 + 3 + 3 * 2 + 3 + 1, internet.batchRows("B1"), "批次、策略、分组、对象、成员、评分、统计、结果");
        assertEquals(0, internet.batchRows("B0") + internet.batchRows("B9"));

        // ---------- 3. 推送中断（批次行停在运行中、明细缺一部分）：下一轮整组重推
        internet.jdbc.update("UPDATE TB_M_TR_RUN_BATCH SET BATCH_STATUS = 'RUNNING' WHERE ID = 'B1'");
        internet.jdbc.update("DELETE FROM TB_M_TR_RUN_SCORE WHERE RUN_OBJECT_ID = 'B1O2'");
        internet.jdbc.update("DELETE FROM TB_M_TR_RUN_STAT_RESULT WHERE BATCH_ID = 'B1'");
        runBatch.runOnce();
        assertEquals(zlw.batchDigests("B1"), internet.batchDigests("B1"));

        // ---------- 4. B2 跑完成为最新；推送失败时互联网保留 B1（页面只取成功批次，仍显示 B1），修好后推上去再删 B1
        zlw.jdbc.update("UPDATE TB_M_TR_RUN_BATCH SET BATCH_STATUS = 'SUCCESS', GMT_FINISHED = GMT_CREATED, "
            + "REVISION = REVISION + 1 WHERE ID = 'B2'");
        internet.jdbc.update("INSERT INTO TB_M_TR_RUN_SCORE VALUES ('B2O1C1', 'T1', 'X', 'm', NULL, 0, 1)");   // 让推送主键冲突
        runBatch.runOnce();
        assertEquals(List.of("B1", "B2", "C1"), internet.batchIds());
        assertEquals("SUCCESS", internet.one("SELECT BATCH_STATUS FROM TB_M_TR_RUN_BATCH WHERE ID = 'B1'"));
        assertEquals("RUNNING", internet.one("SELECT BATCH_STATUS FROM TB_M_TR_RUN_BATCH WHERE ID = 'B2'"));
        internet.jdbc.update("DELETE FROM TB_M_TR_RUN_SCORE WHERE RUN_OBJECT_ID = 'X'");
        runBatch.runOnce();
        assertEquals(List.of("B2", "C1"), internet.batchIds());
        assertEquals(zlw.batchDigests("B2"), internet.batchDigests("B2"));
        assertEquals("[\"是\",\"否\"]", internet.one("SELECT DISTINCT_VALUES FROM TB_M_TR_RUN_STAT WHERE ID = 'B2O1T'"));
        calls.clear();
        runBatch.runOnce();   // 没有变化时只比一次摘要，不重推
        assertEquals(Map.of(SyncApi.BATCH_LIST, 1), calls);

        // ---------- 5. 模型配置走镜像：父表先插；删除时子表的行先删，一轮就删干净
        zlw.jdbc.update("INSERT INTO TB_M_TR_MODEL_VER VALUES ('V1', '1.0', CURRENT_TIMESTAMP)");
        zlw.jdbc.update("INSERT INTO TB_M_TR_SUM_STRATEGY VALUES ('S1', '按地区')");
        zlw.jdbc.update("INSERT INTO TB_M_TR_VER_SUM_STRATEGY VALUES ('V1', 'S1', 1)");
        mirror.runOnce();
        assertEquals(1, internet.count("SELECT COUNT(*) FROM TB_M_TR_VER_SUM_STRATEGY WHERE VERSION_ID = 'V1' AND STRATEGY_ID = 'S1'"));
        zlw.jdbc.update("DELETE FROM TB_M_TR_VER_SUM_STRATEGY");
        zlw.jdbc.update("DELETE FROM TB_M_TR_SUM_STRATEGY");
        mirror.runOnce();
        assertEquals(0, internet.count("SELECT COUNT(*) FROM TB_M_TR_SUM_STRATEGY"));
        assertEquals(0, internet.count("SELECT COUNT(*) FROM TB_M_TR_VER_SUM_STRATEGY"));
        assertEquals(1, internet.count("SELECT COUNT(*) FROM TB_M_TR_MODEL_VER"));
    }

    @Test
    void indicatorDataSyncsToInternetEncryptedAndFollowsReapproval() {
        String t = "TSGZ_INDICATOR_DATA";
        SqlSessionFactory zlwMybatis = mybatis(zlw.ds, null);
        SqlSessionFactory internetMybatis = mybatis(internet.ds, internet.crypto);

        // ---------- 1. 证联网审核通过生成指标明细，同步到互联网后是密文
        approve(zlwMybatis, null, List.of(
            row("A", "1020102", "120", "人员备注", "V1"),
            row("A", "1030101", "35.5", null, "V1"),
            row("B", "1020102", "80", null, "V2")));
        cycle();
        assertEquals(3, internet.count("SELECT COUNT(*) FROM " + t));
        String raw = internet.one("SELECT INDICATOR_VALUE FROM " + t + " WHERE ORG_CODE = 'A' AND INDICATOR_CODE = '1020102'");
        assertTrue(raw.startsWith("v1:"), "互联网落库是密文");
        assertEquals("120", internet.crypto.decrypt(raw));
        assertEquals("人员备注", internet.crypto.decrypt(
            internet.one("SELECT REMARK FROM " + t + " WHERE ORG_CODE = 'A' AND INDICATOR_CODE = '1020102'")));
        assertEquals("120", zlw.one("SELECT INDICATOR_VALUE FROM " + t + " WHERE ORG_CODE = 'A' AND INDICATOR_CODE = '1020102'"),
            "证联网存明文");
        assertEquals(zlw.jdbc.queryForList("SELECT ID FROM " + t + " ORDER BY ID", Long.class),
            internet.jdbc.queryForList("SELECT ID FROM " + t + " ORDER BY ID", Long.class), "带原 ID 写入");

        // ---------- 2. 证联网重新审核 A：按机构、年度、指标前缀先删后插，互联网跟着删旧行、加新行
        approve(zlwMybatis, Map.of("A", List.of("10201")), List.of(row("A", "1020102", "130", null, "V3")));
        cycle();
        assertEquals(List.of("130"), internetValues("A", "1020102"));
        assertEquals(List.of("35.5"), internetValues("A", "1030101"), "前缀外的指标不受影响");
        assertEquals(3, internet.count("SELECT COUNT(*) FROM " + t));

        // ---------- 3. 监管角色在互联网点了审核通过（少见）：互联网经拦截器加密写入，同步回证联网是明文
        // 互联网的自增值会被证联网带来的 ID 推高（MySQL、金仓）；H2 不推高，这里手动调到同样的位置
        long next = zlw.jdbc.queryForObject("SELECT MAX(ID) FROM " + t, Long.class) + 1;
        internet.jdbc.execute("ALTER TABLE " + t + " AUTO_INCREMENT = " + next);
        approve(internetMybatis, Map.of("B", List.of("10201")), List.of(row("B", "1020102", "90", "互联网审核", "V4")));
        assertTrue(internet.one("SELECT INDICATOR_VALUE FROM " + t + " WHERE ORG_CODE = 'B'").startsWith("v1:"));
        cycle();
        assertEquals("90", zlw.one("SELECT INDICATOR_VALUE FROM " + t + " WHERE ORG_CODE = 'B'"));
        assertEquals("互联网审核", zlw.one("SELECT REMARK FROM " + t + " WHERE ORG_CODE = 'B'"));
        assertEquals(3, zlw.count("SELECT COUNT(*) FROM " + t), "B 的旧行在证联网也删了");
        assertEquals(0, zlw.count("SELECT COUNT(*) FROM SYNC_ERROR"));

        // ---------- 4. 两边同一轮各自审核、生成了同一个 ID：不合并，记失败表，两边的行都不被覆盖
        long id = next + 100;
        zlw.jdbc.update("INSERT INTO " + t + " (ID, ORG_CODE, REPORT_YEAR, REPORT_PERIOD, INDICATOR_CODE, INDICATOR_VALUE, "
            + "CREATED_AT, UPDATED_AT) VALUES (?, 'C', '2026', '年报', '1020102', '1', NOW(), NOW())", id);
        internet.jdbc.update("INSERT INTO " + t + " (ID, ORG_CODE, REPORT_YEAR, REPORT_PERIOD, INDICATOR_CODE, INDICATOR_VALUE, "
            + "CREATED_AT, UPDATED_AT) VALUES (?, 'D', '2026', '年报', '1020102', ?, NOW(), NOW())", id, internet.crypto.encrypt("2"));
        cycle();
        assertEquals("C", zlw.one("SELECT ORG_CODE FROM " + t + " WHERE ID = ?", id));
        assertEquals("D", internet.one("SELECT ORG_CODE FROM " + t + " WHERE ID = ?", id));
        assertEquals(1, zlw.count("SELECT COUNT(*) FROM SYNC_ERROR WHERE TABLE_NAME = ? AND ERROR_MSG LIKE '%撞号%'", t));
    }

    private static Map<String, Object> row(String org, String code, String value, String remark, String version) {
        Map<String, Object> m = new HashMap<>();
        m.put("orgCode", org);
        m.put("parentId", null);
        m.put("indicatorCode", code);
        m.put("indicatorValue", value);
        m.put("remark", remark);
        m.put("reportVersion", version);
        m.put("createdAt", null);
        return m;
    }

    /** 模拟审核通过后的同步任务：先按机构、年度、指标前缀删除，再批量插入。 */
    private static void approve(SqlSessionFactory factory, Map<String, List<String>> deletePrefixes, List<Map<String, Object>> rows) {
        try (SqlSession session = factory.openSession(false)) {
            IndicatorDataMapper mapper = session.getMapper(IndicatorDataMapper.class);
            if (deletePrefixes != null) {
                List<Map<String, Object>> conditions = new java.util.ArrayList<>();
                deletePrefixes.forEach((org, prefixes) -> conditions.add(Map.of(
                    "orgCode", org, "reportYear", "2026", "indicatorCodePrefixes", prefixes)));
                mapper.deleteByConditions(conditions);
            }
            mapper.saveBatch(rows);
            session.commit();
        }
    }

    private List<String> internetValues(String org, String code) {
        return internet.jdbc.queryForList("SELECT INDICATOR_VALUE FROM TSGZ_INDICATOR_DATA WHERE ORG_CODE = ? AND INDICATOR_CODE = ?",
            String.class, org, code).stream().map(internet.crypto::decrypt).toList();
    }

    private boolean sameTime(String table, String where) {
        String sql = "SELECT UPDATED_AT FROM " + table + " WHERE " + where;
        return zlw.jdbc.queryForObject(sql, java.sql.Timestamp.class).equals(internet.jdbc.queryForObject(sql, java.sql.Timestamp.class));
    }

    private static SqlSessionFactory mybatis(DataSource ds) {
        return mybatis(ds, null);
    }

    /** 业务用的 MyBatis：删除日志拦截器；互联网再加落库加密拦截器（证联网不配密钥，不注册）。 */
    private static SqlSessionFactory mybatis(DataSource ds, StorageCrypto crypto) {
        Configuration configuration = new Configuration(new Environment("test", new JdbcTransactionFactory(), ds));
        configuration.addInterceptor(new DeleteLogInterceptor());
        if (crypto != null) {
            configuration.addInterceptor(new StorageCryptoInterceptor(() -> crypto));
        }
        configuration.addMapper(OrgInfoMapper.class);
        configuration.addMapper(IndicatorDataMapper.class);
        return new SqlSessionFactoryBuilder().build(configuration);
    }
}
