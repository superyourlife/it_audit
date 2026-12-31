package com.szkingdom.module.sync.meta;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static com.szkingdom.module.sync.meta.SyncTable.batch;
import static com.szkingdom.module.sync.meta.SyncTable.mirror;
import static com.szkingdom.module.sync.meta.SyncTable.scan;
import static com.szkingdom.module.sync.meta.SyncTable.stream;

/**
 * 同步表清单（12-15 确认的范围）。登记在代码里，改范围要发版，避免配置错了把不该同步的表同步过去。
 *
 * <p>增量表按这里的顺序处理：同一业务里的明细表（附件、抄送、审核记录、回执）排在主表前面，
 * 主表落库时它的明细已经到了，页面不会看到“有主表没明细”的中间状态。</p>
 *
 * <p>科技风险（12-16 确认）：只在证联网跑批，模型配置走镜像，跑批结果按批次整组推到互联网（{@link SyncMode#BATCH}）。</p>
 *
 * <p>不在清单里的表两边各自维护：参数、审计日志、文件下载记录等。</p>
 */
public final class SyncRegistry {

    /** 任务通知表：清理和对账按它的 NOTICE_TYPE 判断是否为“任务通知”。 */
    public static final String NOTICE_TABLE = "TSGZ_NOTICE_INFO";
    public static final String NOTICE_ID_COLUMN = "NOTICE_ID";
    public static final String NOTICE_TYPE_COLUMN = "NOTICE_TYPE";
    public static final String NOTICE_CREATED_COLUMN = "CREATED_AT";
    /** 任务通知类型；主动报送不清理。 */
    public static final String TASK_NOTICE_TYPE = "BS_NOTICE";
    /**
     * 填报记录自增 ID 的证联网号段起点，和 docs/sql/双网同步_仅证联网执行_xuyz.sql 里调整的自增起始值一致。
     */
    public static final long ZLW_ID_FLOOR = 100_000_000L;
    /** 科技风险批次表：批次表清单的第一张。 */
    public static final String RUN_BATCH_TABLE = "TB_M_TR_RUN_BATCH";

    private static final Map<String, SyncTable> TABLES;
    private static final List<SyncTable> STREAM_TABLES;
    private static final List<SyncTable> SCAN_TABLES;
    private static final List<SyncTable> MIRROR_TABLES;
    private static final List<SyncTable> BATCH_TABLES;

    static {
        List<SyncTable> all = new ArrayList<>();

        // ===== 增量表：业务数据，两边都可能产生和修改 =====
        // 数据报送：任务通知、下发机构、填报记录、指标明细、Excel 导入
        all.add(stream("TSGZ_NOTICE_ORG_INFO", "ID", "UPDATED_AT").created("CREATED_AT").noticeId("NOTICE_ID").build());
        all.add(stream("TSGZ_ANNUAL_INDICATOR_REPORT_RECORD", "ID", "UPDATED_AT").created("CREATED_AT").noticeId("NOTICE_ID")
            .zlwIdFloor(ZLW_ID_FLOOR).build());
        all.add(stream("TSGZ_REALTIME_INDICATOR_REPORT_RECORD", "ID", "UPDATED_AT").created("CREATED_AT").noticeId("NOTICE_ID")
            .zlwIdFloor(ZLW_ID_FLOOR).build());
        all.add(stream("TSGZ_NOTICE_INFO", "NOTICE_ID", "UPDATED_AT").created("CREATED_AT").noticeId("NOTICE_ID").build());
        // 指标明细：审核通过时由审核所在的一端生成（先按机构、年度、指标前缀删除再插入，没有原地修改），正常在证联网。
        // 监管角色会登录互联网查看，所以同步过去，互联网落库加密（12-16 确认）。ID 自增，两边都可能生成，检查撞号
        all.add(stream("TSGZ_INDICATOR_DATA", "ID", "UPDATED_AT").created("CREATED_AT").idCollisionCheck().build());
        all.add(stream("TSGZ_DATA_REPORT_IMPORT_LOG", "IMPORT_ID", "CONFIRMED_AT").created("CONFIRMED_AT").build());
        all.add(stream("TSGZ_DATA_REPORT_IMPORT_BATCH", "IMPORT_ID", "UPDATED_AT").created("CREATED_AT").build());

        // 预警通报（新版）。定时任务表 TSGZ_WARN_SCHEDULE 只在证联网使用，不同步
        all.add(stream("TSGZ_WARN_ATTACHMENT", "ATTACHMENT_ID", "CREATED_AT").created("CREATED_AT").fileRef("FILE_ID").build());
        all.add(stream("TSGZ_WARN_CC", "CC_ID", "UPDATED_AT").created("CREATED_AT").build());
        all.add(stream("TSGZ_WARN_REMIND", "REMIND_ID", "UPDATED_AT").created("CREATED_AT").build());
        all.add(stream("TSGZ_WARN_OPINION", "OPINION_ID", "UPDATED_AT").created("CREATED_AT").build());
        all.add(stream("TSGZ_WARN_AUDIT", "AUDIT_ID", "AUDIT_TIME").created("AUDIT_TIME").build());
        all.add(stream("TSGZ_WARN_FORM_EVENT", "EVENT_ID", "EVENT_TIME").created("EVENT_TIME").build());
        all.add(stream("TSGZ_WARN_RECEIPT", "RECEIPT_ID", "UPDATED_AT").created("CREATED_AT").build());
        all.add(stream("TSGZ_WARN_NOTICE", "NOTICE_ID", "UPDATED_AT").created("CREATED_AT").build());

        // 预警通报（旧版，前端已不用它的通报流程，表仍同步，保持两边一致）
        all.add(stream("TB_IT_AUDIT_WN_ATTACH", "ATTACHMENT_ID", "CREATE_TIME").created("CREATE_TIME").fileRef("FILE_ID").build());
        all.add(stream("TB_IT_AUDIT_WN_AUDIT", "AUDIT_ID", "AUDIT_TIME").created("AUDIT_TIME").build());
        all.add(stream("TB_IT_AUDIT_WN_FEEDBACK", "FEEDBACK_ID", "UPDATE_TIME").created("CREATE_TIME").build());
        all.add(stream("TB_IT_AUDIT_WN_RECEIPT", "RECEIPT_ID", "UPDATE_TIME").created("CREATE_TIME").build());
        all.add(stream("TB_IT_AUDIT_WN_NOTICE", "NOTICE_ID", "UPDATE_TIME").created("CREATE_TIME").build());

        // 漏洞
        all.add(stream("TSGZ_VULN_ATTACHMENT", "ATTACHMENT_ID", "UPDATED_AT").created("CREATED_AT").fileRef("FILE_CODE").build());
        all.add(stream("TSGZ_VULN_AUDIT", "AUDIT_ID", "CREATED_AT").created("CREATED_AT").build());
        all.add(stream("TSGZ_VULN_REPORT_VERSION", "VERSION_ID", "CREATED_AT").created("CREATED_AT").build());
        all.add(stream("TSGZ_VULN_FEEDBACK", "FEEDBACK_ID", "UPDATED_AT").created("CREATED_AT").build());
        all.add(stream("TSGZ_VULN_REPORT", "ID", "UPDATED_AT").created("CREATED_AT").build());
        all.add(stream("TSGZ_VULN_LIBRARY", "ID", "UPDATED_AT").created("CREATED_AT").build());
        all.add(stream("TSGZ_VULN_USER_VENDOR", "USER_NO", "UPDATED_AT").created("CREATED_AT").build());

        // 安全资讯、网络安全事件
        all.add(stream("TSGZ_APP_NEWS_ATTACHMENT", "ATTACHMENT_ID", "UPDATED_AT").fileRef("FILE_ID").build());
        all.add(stream("TSGZ_APP_NEWS", "ID", "UPDATED_AT").created("CREATED_AT").build());
        all.add(stream("TSGZ_LEDGER_SECURITY_EVENT", "ID", "UPDATED_AT").created("CREATED_AT").build());

        // ===== 用户：两边都能建、都能改密码，每次全表比对 =====
        all.add(scan("KOCA_USER_INFO_BASE", "USER_NO").build());
        all.add(scan("KOCA_USER_INFO_EXT", "USER_NO", "USER_KEY").build());
        all.add(scan("KOCA_USER_ORG_INFO", "USER_NO").build());
        // 登录失败次数各环境自己计
        all.add(scan("KOCA_USER_PWD", "USER_NO").time("UPDATE_TIME").exclude("WRONG_TIME").build());
        all.add(scan("KOCA_USER_ROLE_INFO", "USER_NO", "ROLE_NO", "TENANT_ID").build());

        // ===== 镜像：只在证联网维护，互联网以证联网为准 =====
        // 菜单、接口、权限、角色
        all.add(mirror("KOCA_SYS_MENU", "MENU_ID").build());
        all.add(mirror("KOCA_SYS_MENU_I18N", "MENU_ID", "LANGUAGE_TYPE").build());
        all.add(mirror("KOCA_MENU_API", "API_CODE").build());
        all.add(mirror("KOCA_MENU_GROUP", "GROUP_CODE").build());
        all.add(mirror("KOCA_ROLE_INFO", "ROLE_NO", "TENANT_ID").build());
        all.add(mirror("KOCA_ROLE_MENU_GROUP", "ROLE_NO", "GROUP_CODE", "TENANT_ID").build());
        all.add(mirror("KOCA_ROLE_COLUMN_INFO", "ID").build());
        all.add(mirror("KOCA_PERM_MENU_ROLE", "ID").build());
        all.add(mirror("KOCA_PERM_MENU_GROUP", "MENU_ID", "GROUP_CODE").build());
        all.add(mirror("KOCA_PERM_MENU_USER", "ID").build());
        // 机构、部门、机构标签
        all.add(mirror("KOCA_ORG_INFO_BASE", "ORG_CODE").build());
        all.add(mirror("KOCA_ORG_INFO_EXT", "ORG_CODE").build());
        all.add(mirror("TSGZ_USER_DEPARTMENT", "USER_NO").build());
        all.add(mirror("TSGZ_ORG_TAG_REL", "ID").build());
        // 字典
        all.add(mirror("KOCA_SYS_DICTIONARY", "DICT_CODE").build());
        all.add(mirror("KOCA_SYS_DICTIONARY_I18N", "DICT_CODE", "LANGUAGE_TYPE").build());
        all.add(mirror("KOCA_SYS_DICTIONARY_ITEM", "DICT_CODE", "ORG_CODE", "DICT_ITEM").build());
        all.add(mirror("KOCA_SYS_DICTIONARY_ITEM_I18N", "DICT_CODE", "ORG_CODE", "DICT_ITEM", "LANGUAGE_TYPE").build());
        // 监管端维护的基础数据：APP 备案认证、漏洞厂商产品、通报分组
        all.add(mirror("TSGZ_APP_FILING", "ID").build());
        all.add(mirror("TSGZ_APP_CERTIFICATION", "ID").build());
        all.add(mirror("TSGZ_APP_DATASET", "DATASET_TYPE").build());
        all.add(mirror("TSGZ_VULN_VENDOR", "VENDOR_ID").build());
        all.add(mirror("TSGZ_VULN_PRODUCT", "PRODUCT_ID").build());
        all.add(mirror("TSGZ_VULN_PRODUCT_VERSION", "VERSION_ID").build());
        all.add(mirror("TB_IT_AUDIT_WN_GROUP", "GROUP_ID").build());
        all.add(mirror("TB_IT_AUDIT_WN_GROUP_ORG", "GROUP_ID", "ORG_CODE").build());
        // 科技风险模型配置：在证联网维护。快照按登记顺序插入和修改、倒序删除，
        // 所以外键的父表（模型版本、汇总策略）排在“版本汇总策略”前面
        all.add(mirror("TB_M_TR_DOMAIN", "ID").build());
        all.add(mirror("TB_M_TR_METRIC_TYPE", "ID").build());
        all.add(mirror("TB_M_TR_METRIC", "ID").build());
        all.add(mirror("TB_M_TR_METRIC_PARAM", "ID").build());
        all.add(mirror("TB_M_TR_MODEL", "ID").build());
        all.add(mirror("TB_M_TR_MODEL_VER", "ID").build());
        all.add(mirror("TB_M_TR_MODEL_METRIC", "ID").build());
        all.add(mirror("TB_M_TR_MODEL_METRIC_PARAM", "ID").build());
        all.add(mirror("TB_M_TR_SCORE_RULE", "ID").build());
        all.add(mirror("TB_M_TR_RATING_STANDARD", "ID").build());
        all.add(mirror("TB_M_TR_RATING_SEGMENT", "ID").build());
        all.add(mirror("TB_M_TR_TIME_STRATEGY", "ID").build());
        all.add(mirror("TB_M_TR_OBJECT_CATEGORY", "ID").build());
        all.add(mirror("TB_M_TR_OBJECT", "ID").build());
        all.add(mirror("TB_M_TR_SCENE", "ID").build());
        all.add(mirror("TB_M_TR_SCENE_OBJECT", "ID").build());
        all.add(mirror("TB_M_TR_SCOPE", "ID").build());
        all.add(mirror("TB_M_TR_SCOPE_ITEM", "ID").build());
        all.add(mirror("TB_M_TR_SCHEDULE", "ID").build());
        all.add(mirror("TB_M_TR_SUM_STRATEGY", "ID").build());
        all.add(mirror("TB_M_TR_VER_SUM_STRATEGY", "VERSION_ID", "STRATEGY_ID").build());
        all.add(mirror("TB_M_TR_CHANGE_LOG", "ID").build());

        // ===== 科技风险跑批结果：只在证联网跑批，跑完的批次整组推到互联网 =====
        // 第一张是批次表（互联网据它判断哪些批次要推）。按外键顺序登记，推送时按这个顺序插入、清除时倒序删除：
        // 汇总策略 → 批次，分组 → 汇总策略，成员 → 分组和对象，统计结果 → 分组和汇总策略
        all.add(batch(RUN_BATCH_TABLE, "ID", "ID = ?").build());
        all.add(batch("TB_M_TR_RUN_SUM_STRATEGY", "ID", "BATCH_ID = ?").build());
        all.add(batch("TB_M_TR_RUN_SUM_GROUP", "ID", "BATCH_ID = ?").build());
        all.add(batch("TB_M_TR_RUN_OBJECT", "ID", "BATCH_ID = ?").build());
        all.add(batch("TB_M_TR_RUN_SUM_MEMBER", "ID", "BATCH_ID = ?").build());
        all.add(batch("TB_M_TR_RUN_SCORE", "ID", "RUN_OBJECT_ID IN (SELECT ID FROM TB_M_TR_RUN_OBJECT WHERE BATCH_ID = ?)").build());
        all.add(batch("TB_M_TR_RUN_STAT", "ID", "BATCH_ID = ?").build());
        all.add(batch("TB_M_TR_RUN_STAT_RESULT", "ID", "BATCH_ID = ?").build());

        Map<String, SyncTable> map = new LinkedHashMap<>();
        for (SyncTable t : all) {
            if (map.put(t.name(), t) != null) {
                throw new IllegalStateException("同步表重复登记：" + t.name());
            }
        }
        TABLES = Collections.unmodifiableMap(map);
        STREAM_TABLES = all.stream().filter(t -> t.mode() == SyncMode.STREAM).toList();
        SCAN_TABLES = all.stream().filter(t -> t.mode() == SyncMode.SCAN).toList();
        MIRROR_TABLES = all.stream().filter(t -> t.mode() == SyncMode.MIRROR).toList();
        BATCH_TABLES = all.stream().filter(t -> t.mode() == SyncMode.BATCH).toList();
        if (BATCH_TABLES.isEmpty() || !BATCH_TABLES.get(0).name().equals(RUN_BATCH_TABLE)) {
            throw new IllegalStateException("批次表清单的第一张必须是 " + RUN_BATCH_TABLE);
        }
    }

    private SyncRegistry() {
    }

    /** 按表名找登记信息，大小写不敏感；不在清单里返回 null。 */
    public static SyncTable find(String table) {
        if (table == null) {
            return null;
        }
        return TABLES.get(table.trim().toUpperCase(Locale.ROOT));
    }

    /** 按表名找登记信息，不在清单里抛异常（接口收到的表名必须在清单里）。 */
    public static SyncTable require(String table) {
        SyncTable t = find(table);
        if (t == null) {
            throw new IllegalArgumentException("不在同步清单里的表：" + table);
        }
        return t;
    }

    public static List<SyncTable> all() {
        return List.copyOf(TABLES.values());
    }

    public static List<SyncTable> streamTables() {
        return STREAM_TABLES;
    }

    public static List<SyncTable> scanTables() {
        return SCAN_TABLES;
    }

    public static List<SyncTable> mirrorTables() {
        return MIRROR_TABLES;
    }

    /** 批次表，按插入顺序；第一张是批次表本身。 */
    public static List<SyncTable> batchTables() {
        return BATCH_TABLES;
    }
}
