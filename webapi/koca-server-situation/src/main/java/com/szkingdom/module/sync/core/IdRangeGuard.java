package com.szkingdom.module.sync.core;

import com.szkingdom.module.sync.meta.SyncTable;

import java.util.List;
import java.util.Map;

/**
 * 填报记录自增 ID 的号段检查。纯计算，不访问数据库。
 *
 * <p>填报记录沿用互联网的自增 ID，证联网的自增值调到 {@link SyncTable#zlwIdFloor()} 以上，两边号段不重叠。
 * MySQL 和金仓 V8 在显式插入更大的 ID 时都会推高自增值（12-15、12-16 实测），所以证联网一旦新建记录，
 * 互联网的自增值会被推到同一号段，之后两边可能在同一轮同步之前各自新建同一个 ID。机构只在互联网填报
 * （12-16 确认），证联网正常不会新建这两张表的记录，这里只是兜底：若直接合并，两条不同的记录会被当成一条，
 * 一条被另一条覆盖且没有任何报错，所以拦下来：</p>
 * <ul>
 *   <li>{@link Verdict#COLLISION}：两边都有、没有基准、内容不同，且 ID 在证联网号段。判定撞号，不合并，
 *       记失败表并告警，人工处理</li>
 *   <li>{@link Verdict#INTERNET_ID_IN_ZLW_RANGE}：证联网没有、没有基准的互联网新行，ID 落在证联网号段。
 *       说明证联网新建过记录、互联网自增已被推高，照常同步，但要告警</li>
 * </ul>
 */
public final class IdRangeGuard {

    /** 检查结果。 */
    public enum Verdict { OK, INTERNET_ID_IN_ZLW_RANGE, COLLISION }

    private IdRangeGuard() {
    }

    /**
     * @param local  证联网的行，不存在为 null
     * @param remote 互联网的行，不存在为 null
     * @param base   基准，没有为 null
     */
    public static Verdict check(SyncTable t, String key, Map<String, String> local, Map<String, String> remote,
                                BaseState base) {
        Long floor = t.zlwIdFloor();
        if (floor == null || base != null) {
            return Verdict.OK;
        }
        Long id = numericId(key);
        if (id == null || id < floor) {
            return Verdict.OK;
        }
        if (local != null && remote != null) {
            return MergeEngine.hashes(t, local).equals(MergeEngine.hashes(t, remote)) ? Verdict.OK : Verdict.COLLISION;
        }
        return local == null && remote != null ? Verdict.INTERNET_ID_IN_ZLW_RANGE : Verdict.OK;
    }

    private static Long numericId(String key) {
        List<String> pk = PkKey.parse(key);
        if (pk.size() != 1 || pk.get(0) == null) {
            return null;
        }
        try {
            return Long.parseLong(pk.get(0).trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
