package com.szkingdom.module.sync;

import com.szkingdom.module.sync.core.BaseState;
import com.szkingdom.module.sync.core.Digests;
import com.szkingdom.module.sync.core.IdRangeGuard;
import com.szkingdom.module.sync.core.MergeEngine;
import com.szkingdom.module.sync.core.MergeEngine.BaseAction;
import com.szkingdom.module.sync.core.MergeEngine.Outcome;
import com.szkingdom.module.sync.core.PkKey;
import com.szkingdom.module.sync.core.RowOp;
import com.szkingdom.module.sync.deletelog.DeleteSqlParser;
import com.szkingdom.module.sync.jdbc.ValueCodec;
import com.szkingdom.module.sync.meta.SyncMode;
import com.szkingdom.module.sync.meta.SyncRegistry;
import com.szkingdom.module.sync.meta.SyncTable;
import com.szkingdom.module.sync.remote.SyncSigner;
import com.szkingdom.module.sync.support.SyncTimes;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** 同步的纯逻辑：按列合并、值转换、删除语句改写、签名、同步清单。 */
class SyncUnitTest {

    private static final SyncTable RECORD = SyncRegistry.require("TSGZ_ANNUAL_INDICATOR_REPORT_RECORD");
    private static final SyncTable USER_ROLE = SyncRegistry.require("KOCA_USER_ROLE_INFO");
    private static final String KEY = PkKey.of(List.of("1"));

    private static Map<String, String> row(String... kv) {
        Map<String, String> m = new LinkedHashMap<>();
        for (int i = 0; i < kv.length; i += 2) {
            m.put(kv[i], kv[i + 1]);
        }
        return m;
    }

    private static Map<String, String> record(String audit, String orgInfo, String time) {
        return row("ID", "1", "AUDIT_STATUS", audit, "ORG_INFO", orgInfo, "UPDATED_AT", time);
    }

    private static BaseState base(Map<String, String> r) {
        return new BaseState(MergeEngine.hashes(RECORD, r), Digests.rowDigest(r));
    }

    // ------------------------------------------------------------------ 按列合并

    @Test
    void eachSideChangedDifferentColumnsBothKept() {
        Map<String, String> b = record("WAIT", "旧内容", "2026-12-15 10:00:00");
        Map<String, String> l = record("PASS", "旧内容", "2026-12-15 10:01:00");   // 证联网审核
        Map<String, String> r = record("WAIT", "新内容", "2026-12-15 10:02:00");   // 互联网改内容
        Outcome o = MergeEngine.merge(RECORD, KEY, l, r, base(b));
        assertEquals(Map.of("ORG_INFO", "新内容", "UPDATED_AT", "2026-12-15 10:02:00"), o.zlwOp().values());
        assertEquals(Map.of("AUDIT_STATUS", "PASS", "UPDATED_AT", "2026-12-15 10:02:00"), o.internetOp().values());
        assertEquals(Digests.rowDigest(l), o.zlwOp().expectDigest());
        assertEquals(Digests.rowDigest(r), o.internetOp().expectDigest());
        assertEquals(BaseAction.SET, o.baseAction());
    }

    @Test
    void sameColumnConflictNewerWinsTieGoesToZlw() {
        Map<String, String> b = record("WAIT", "旧", "2026-12-15 10:00:00");
        Outcome newerRemote = MergeEngine.merge(RECORD, KEY, record("WAIT", "证联网改", "2026-12-15 10:01:00"),
            record("WAIT", "互联网改", "2026-12-15 10:02:00"), base(b));
        assertEquals("互联网改", newerRemote.zlwOp().values().get("ORG_INFO"));
        assertNull(newerRemote.internetOp());

        Outcome tie = MergeEngine.merge(RECORD, KEY, record("WAIT", "证联网改", "2026-12-15 10:01:00"),
            record("WAIT", "互联网改", "2026-12-15 10:01:00"), base(b));
        assertNull(tie.zlwOp());
        assertEquals("证联网改", tie.internetOp().values().get("ORG_INFO"));
    }

    @Test
    void identicalRowsNoWritesAndBaseKeptWhenUnchanged() {
        Map<String, String> r = record("PASS", "内容", "2026-12-15 10:00:00");
        Outcome first = MergeEngine.merge(RECORD, KEY, r, new LinkedHashMap<>(r), null);
        assertFalse(first.hasWrites());
        assertEquals(BaseAction.SET, first.baseAction());
        Outcome again = MergeEngine.merge(RECORD, KEY, r, new LinkedHashMap<>(r), new BaseState(first.newBase(), first.rowDigest()));
        assertFalse(again.hasWrites());
        assertEquals(BaseAction.KEEP, again.baseAction());
    }

    @Test
    void sameContentDifferentTimeAlignsOlderSide() {
        Outcome o = MergeEngine.merge(RECORD, KEY, record("PASS", "内容", "2026-12-15 10:00:00"),
            record("PASS", "内容", "2026-12-15 10:05:00"), null);
        assertEquals(Map.of("UPDATED_AT", "2026-12-15 10:05:00"), o.zlwOp().values());
        assertNull(o.internetOp());
    }

    @Test
    void newRowsInsertedToOtherSideAndStreamAbsenceWithBaseIsIgnored() {
        Map<String, String> r = record("WAIT", "内容", "2026-12-15 10:00:00");
        Outcome insert = MergeEngine.merge(RECORD, KEY, null, r, null);
        assertEquals(RowOp.OpType.INSERT, insert.zlwOp().type());
        assertNull(insert.internetOp());

        // 业务表：有基准、一边没了（对方删除走删除日志，或互联网已清理），这里不动
        Outcome gone = MergeEngine.merge(RECORD, KEY, r, null, base(r));
        assertFalse(gone.hasWrites());
        assertEquals(BaseAction.KEEP, gone.baseAction());
    }

    @Test
    void scanTableFollowsDeletes() {
        String key = PkKey.of(List.of("U1", "R1", "T1"));
        Map<String, String> r = row("USER_NO", "U1", "ROLE_NO", "R1", "TENANT_ID", "T1");
        BaseState b = new BaseState(MergeEngine.hashes(USER_ROLE, r), Digests.rowDigest(r));
        Outcome deletedOnZlw = MergeEngine.merge(USER_ROLE, key, null, r, b);
        assertEquals(RowOp.OpType.DELETE, deletedOnZlw.internetOp().type());
        assertEquals(BaseAction.REMOVE, deletedOnZlw.baseAction());
        Outcome createdOnInternet = MergeEngine.merge(USER_ROLE, key, null, r, null);
        assertEquals(RowOp.OpType.INSERT, createdOnInternet.zlwOp().type());
    }

    @Test
    void nullAndEmptyStringAreDifferentValues() {
        assertTrue(!Digests.columnHash(null).equals(Digests.columnHash("")));
        Outcome o = MergeEngine.merge(RECORD, KEY, record("WAIT", null, "2026-12-15 10:00:00"),
            record("WAIT", "", "2026-12-15 10:01:00"), null);
        assertEquals("", o.zlwOp().values().get("ORG_INFO"));
    }

    // ------------------------------------------------------------------ 值转换

    @Test
    void valueCodecCanonicalForms() {
        assertEquals("2026-12-15 10:00:00", ValueCodec.toText(Timestamp.valueOf("2026-12-15 10:00:00")));
        assertEquals("2026-12-15 10:00:00.5", ValueCodec.toText(LocalDateTime.of(2026, 12, 15, 10, 0, 0, 500_000_000)));
        assertEquals("12.5", ValueCodec.toText(new BigDecimal("12.5000")));
        assertEquals("0", ValueCodec.toText(new BigDecimal("0.000")));
        assertEquals("100", ValueCodec.toText(new BigDecimal("1E+2")));
        assertEquals("1", ValueCodec.toText(Boolean.TRUE));
        assertEquals(Timestamp.valueOf("2026-12-15 10:00:00.5"), ValueCodec.toJdbc("2026-12-15 10:00:00.5", Types.TIMESTAMP));
        assertEquals(42L, ValueCodec.toJdbc("42", Types.BIGINT));
        assertEquals(1, ValueCodec.toJdbc("1", Types.TINYINT));
        assertEquals(new BigDecimal("12.5"), ValueCodec.toJdbc("12.5", Types.DECIMAL));
        assertTrue(ValueCodec.comparePk("9", "10") < 0, "数值主键按数值比较");
        assertTrue(ValueCodec.comparePk("a9", "a10") > 0);
    }

    @Test
    void timesCompareAndShift() {
        assertTrue(SyncTimes.compare("2026-12-15 10:00:00", "2026-12-15 10:00:00.1") < 0);
        assertTrue(SyncTimes.compare(null, "2026-12-15 10:00:00") < 0);
        assertEquals("2026-12-15 09:55:00", SyncTimes.minusSeconds("2026-12-15 10:00:00", 300));
        assertEquals("2026-12-15 00:00:00", SyncTimes.format(SyncTimes.parse("2026-12-15")));
    }

    // ------------------------------------------------------------------ 删除语句改写

    @Test
    void deleteStatementsRewrittenToPkSelect() {
        DeleteSqlParser.Parsed p = DeleteSqlParser.parse("delete from TSGZ_WARN_ATTACHMENT\n  where biz_id = ? and biz_type = ?");
        assertNotNull(p);
        assertEquals("TSGZ_WARN_ATTACHMENT", p.table());
        assertEquals("SELECT ATTACHMENT_ID FROM TSGZ_WARN_ATTACHMENT where biz_id = ? and biz_type = ?",
            DeleteSqlParser.selectPk(p, "ATTACHMENT_ID"));

        DeleteSqlParser.Parsed aliased = DeleteSqlParser.parse("DELETE FROM koca_zzjs_data.`TSGZ_WARN_CC` c WHERE c.notice_id = ?");
        assertEquals("TSGZ_WARN_CC", aliased.table());
        assertEquals("SELECT c.CC_ID FROM koca_zzjs_data.`TSGZ_WARN_CC` c WHERE c.notice_id = ?",
            DeleteSqlParser.selectPk(aliased, "CC_ID"));

        DeleteSqlParser.Parsed all = DeleteSqlParser.parse("DELETE FROM TSGZ_WARN_CC");
        assertEquals("SELECT CC_ID FROM TSGZ_WARN_CC", DeleteSqlParser.selectPk(all, "CC_ID"));

        assertNull(DeleteSqlParser.parse("DELETE a FROM TSGZ_WARN_CC a JOIN X b ON a.id = b.id"));
        assertTrue(DeleteSqlParser.mentions("DELETE a FROM TSGZ_WARN_CC a JOIN X", "TSGZ_WARN_CC"));
    }

    // ------------------------------------------------------------------ 签名

    @Test
    void signatureVerifiesAndRejectsTamperingAndReplay() {
        SyncSigner zlw = new SyncSigner("a-shared-sign-key-for-test", 300);
        SyncSigner internet = new SyncSigner("a-shared-sign-key-for-test", 300);
        byte[] body = "{\"table\":\"T\"}".getBytes(StandardCharsets.UTF_8);
        String[] sig = zlw.sign("pull", body);
        internet.verify("pull", sig[0], sig[1], sig[2], body);
        assertThrows(SecurityException.class, () -> internet.verify("pull", sig[0], sig[1], sig[2], body), "重放");

        String[] sig2 = zlw.sign("pull", body);
        assertThrows(SecurityException.class, () -> internet.verify("apply", sig2[0], sig2[1], sig2[2], body), "换接口");
        String[] sig3 = zlw.sign("pull", body);
        assertThrows(SecurityException.class,
            () -> internet.verify("pull", sig3[0], sig3[1], sig3[2], "{}".getBytes(StandardCharsets.UTF_8)), "改报文");
        String[] sig4 = zlw.sign("pull", body);
        String old = String.valueOf(System.currentTimeMillis() - 3_600_000);
        assertThrows(SecurityException.class, () -> internet.verify("pull", old, sig4[1], sig4[2], body), "过期");
        String[] sig5 = new SyncSigner("another-key-another-key", 300).sign("pull", body);
        assertThrows(SecurityException.class, () -> internet.verify("pull", sig5[0], sig5[1], sig5[2], body), "密钥不同");
        assertThrows(IllegalStateException.class, () -> new SyncSigner("short", 300));
    }

    // ------------------------------------------------------------------ 同步清单

    @Test
    void recordIdRangeGuard() {
        SyncTable t = SyncRegistry.require("TSGZ_ANNUAL_INDICATOR_REPORT_RECORD");
        Map<String, String> a = Map.of("ID", "100000005", "ORG_CODE", "A", "UPDATED_AT", "2026-12-15 10:00:00");
        Map<String, String> sameContentOtherTime = Map.of("ID", "100000005", "ORG_CODE", "A", "UPDATED_AT", "2026-12-15 10:05:00");
        Map<String, String> b = Map.of("ID", "100000005", "ORG_CODE", "B", "UPDATED_AT", "2026-12-15 10:00:00");
        String key = PkKey.of(List.of("100000005"));
        BaseState base = new BaseState(MergeEngine.hashes(t, a), Digests.rowDigest(a));
        assertEquals(IdRangeGuard.Verdict.COLLISION, IdRangeGuard.check(t, key, a, b, null));
        assertEquals(IdRangeGuard.Verdict.OK, IdRangeGuard.check(t, key, a, b, base), "有基准说明是同一条记录，正常按列合并");
        assertEquals(IdRangeGuard.Verdict.OK, IdRangeGuard.check(t, key, a, sameContentOtherTime, null));
        assertEquals(IdRangeGuard.Verdict.INTERNET_ID_IN_ZLW_RANGE, IdRangeGuard.check(t, key, null, b, null));
        assertEquals(IdRangeGuard.Verdict.OK, IdRangeGuard.check(t, key, a, null, null), "证联网新建的行正常插入互联网");
        String low = PkKey.of(List.of("3824"));
        assertEquals(IdRangeGuard.Verdict.OK, IdRangeGuard.check(t, low, a, b, null), "互联网号段不检查");
        assertEquals(IdRangeGuard.Verdict.OK,
            IdRangeGuard.check(SyncRegistry.require("TSGZ_NOTICE_INFO"), PkKey.of(List.of("100000005")), a, b, null));

        // 指标明细：不分号段，任何 ID 两边各自新建了不同内容都算撞号；互联网新建的行照常同步、不告警
        SyncTable data = SyncRegistry.require("TSGZ_INDICATOR_DATA");
        assertEquals(IdRangeGuard.Verdict.COLLISION, IdRangeGuard.check(data, low, a, b, null));
        assertEquals(IdRangeGuard.Verdict.OK, IdRangeGuard.check(data, low, a, sameContentOtherTime, null), "上线初始化两边一致");
        assertEquals(IdRangeGuard.Verdict.OK, IdRangeGuard.check(data, low, a, b, base));
        assertEquals(IdRangeGuard.Verdict.OK, IdRangeGuard.check(data, key, null, b, null));
    }

    @Test
    void registryMatchesConfirmedScope() {
        SyncTable data = SyncRegistry.require("TSGZ_INDICATOR_DATA");
        assertEquals(SyncMode.STREAM, data.mode(), "指标明细双向增量同步（12-16 确认）");
        assertEquals(List.of("INDICATOR_VALUE", "REMARK"), data.encryptedColumns(), "互联网落库加密");
        assertTrue(data.idCollisionCheck());
        assertNull(data.noticeIdColumn(), "指标明细不在任务通知清理范围");
        assertNull(SyncRegistry.find("KOCA_FILE_INFO"), "文件信息按附件引用同步，不整表同步");
        for (SyncTable t : SyncRegistry.streamTables()) {
            assertNotNull(t.timeColumn(), t.name());
            assertTrue(t.singlePk(), t.name());
        }
        assertEquals(SyncMode.SCAN, SyncRegistry.require("koca_user_pwd").mode());
        assertTrue(SyncRegistry.require("KOCA_USER_PWD").excludedColumns().contains("WRONG_TIME"));
        assertEquals(SyncMode.MIRROR, SyncRegistry.require("KOCA_SYS_MENU").mode());
        assertEquals(List.of("ORG_INFO", "STAFF_INPUT"), RECORD.encryptedColumns().subList(0, 2));
        assertEquals(4, SyncRegistry.streamTables().stream().filter(t -> t.noticeIdColumn() != null).count(),
            "任务通知清理范围：通知、下发机构、年度和实时填报记录");
    }

    @Test
    void techRiskTablesAreMirroredOrPushedByBatchInForeignKeyOrder() {
        // 30 张科技风险表全登记：22 张配置走镜像，8 张跑批结果按批次推送，结果不加密（12-16 确认可明文）
        List<SyncTable> techRisk = SyncRegistry.all().stream().filter(t -> t.name().startsWith("TB_M_TR_")).toList();
        assertEquals(30, techRisk.size());
        assertEquals(22, techRisk.stream().filter(t -> t.mode() == SyncMode.MIRROR).count());
        assertTrue(techRisk.stream().allMatch(t -> t.encryptedColumns().isEmpty()));
        List<String> batch = SyncRegistry.batchTables().stream().map(SyncTable::name).toList();
        assertEquals(List.of("TB_M_TR_RUN_BATCH", "TB_M_TR_RUN_SUM_STRATEGY", "TB_M_TR_RUN_SUM_GROUP", "TB_M_TR_RUN_OBJECT",
            "TB_M_TR_RUN_SUM_MEMBER", "TB_M_TR_RUN_SCORE", "TB_M_TR_RUN_STAT", "TB_M_TR_RUN_STAT_RESULT"), batch);
        // 镜像的外键父表（模型版本、汇总策略）登记在“版本汇总策略”前面
        List<String> mirror = SyncRegistry.mirrorTables().stream().map(SyncTable::name).toList();
        int child = mirror.indexOf("TB_M_TR_VER_SUM_STRATEGY");
        assertTrue(mirror.indexOf("TB_M_TR_MODEL_VER") < child && mirror.indexOf("TB_M_TR_SUM_STRATEGY") < child);
        assertEquals(List.of("VERSION_ID", "STRATEGY_ID"), SyncRegistry.require("TB_M_TR_VER_SUM_STRATEGY").pk());
        assertThrows(IllegalArgumentException.class, () -> SyncTable.batch("X", "ID", "A = ? AND B = ?").build());
    }
}
