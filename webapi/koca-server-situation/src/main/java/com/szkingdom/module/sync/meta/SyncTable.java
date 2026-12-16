package com.szkingdom.module.sync.meta;

import com.szkingdom.common.crypto.StorageCryptoColumns;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * 一张同步表的登记信息。表名、列名统一用大写，和数据库大小写无关。
 */
public final class SyncTable {

    private final String name;
    private final SyncMode mode;
    private final List<String> pk;
    private final String timeColumn;
    private final String createdColumn;
    private final Set<String> excludedColumns;
    private final String fileRefColumn;
    private final String noticeIdColumn;
    private final Long zlwIdFloor;
    private final boolean idCollisionCheck;
    private final String batchFilter;

    private SyncTable(Builder b) {
        this.name = b.name.toUpperCase(Locale.ROOT);
        this.mode = b.mode;
        this.pk = b.pk.stream().map(c -> c.toUpperCase(Locale.ROOT)).toList();
        this.timeColumn = upper(b.timeColumn);
        this.createdColumn = upper(b.createdColumn);
        Set<String> ex = new LinkedHashSet<>();
        b.excluded.forEach(c -> ex.add(c.toUpperCase(Locale.ROOT)));
        this.excludedColumns = Collections.unmodifiableSet(ex);
        this.fileRefColumn = upper(b.fileRefColumn);
        this.noticeIdColumn = upper(b.noticeIdColumn);
        this.zlwIdFloor = b.zlwIdFloor;
        this.idCollisionCheck = b.idCollisionCheck || b.zlwIdFloor != null;
        this.batchFilter = b.batchFilter;
    }

    private static String upper(String s) {
        return s == null ? null : s.toUpperCase(Locale.ROOT);
    }

    public static Builder stream(String name, String pk, String timeColumn) {
        return new Builder(name, SyncMode.STREAM, List.of(pk)).time(timeColumn);
    }

    public static Builder scan(String name, String... pk) {
        return new Builder(name, SyncMode.SCAN, List.of(pk));
    }

    public static Builder mirror(String name, String... pk) {
        return new Builder(name, SyncMode.MIRROR, List.of(pk));
    }

    /**
     * @param batchFilter 取一个批次的行的 SQL 条件，只含一个 {@code ?}（批次 ID），例如 {@code BATCH_ID = ?}；
     *                    固定写在代码里，不来自外部输入
     */
    public static Builder batch(String name, String pk, String batchFilter) {
        Builder b = new Builder(name, SyncMode.BATCH, List.of(pk));
        b.batchFilter = batchFilter;
        return b;
    }

    public String name() { return name; }
    public SyncMode mode() { return mode; }
    public List<String> pk() { return pk; }
    /** 增量游标用的时间列（STREAM 必有）。 */
    public String timeColumn() { return timeColumn; }
    /** 创建时间列，用于对账按日期比；没有时不对账。 */
    public String createdColumn() { return createdColumn; }
    /** 各环境自己维护、不参与比对和同步的列，例如登录失败次数。 */
    public Set<String> excludedColumns() { return excludedColumns; }
    /** 引用 koca_file_info.file_code 的列，有值时要保证两边都有这个文件。 */
    public String fileRefColumn() { return fileRefColumn; }
    /** 下发任务清理范围内的表：记录所属通知 ID 的列，互联网已清理的通知不再被同步重建。 */
    public String noticeIdColumn() { return noticeIdColumn; }
    /**
     * 自增主键表的证联网号段起点：证联网自己新建的行 ID 不小于它，互联网新建的小于它。
     * 用于发现两边各自新建了同一 ID（撞号），没有为 null。
     */
    public Long zlwIdFloor() { return zlwIdFloor; }
    /**
     * 是否检查撞号：两边各自新建了同一主键、没有基准且内容不同时不合并，记失败表并告警。
     * 用于两边都可能用自增 ID 新建行的表；设了 {@link #zlwIdFloor()} 的表也检查，但只查号段内的 ID。
     */
    public boolean idCollisionCheck() { return idCollisionCheck; }
    /** 批次表取一个批次的行的条件（只有一个参数：批次 ID），其他表为 null。 */
    public String batchFilter() { return batchFilter; }
    /** 互联网落库加密的列。 */
    public List<String> encryptedColumns() { return StorageCryptoColumns.of(name); }

    public boolean singlePk() {
        return pk.size() == 1;
    }

    @Override
    public String toString() {
        return name;
    }

    /** 构造器。 */
    public static final class Builder {
        private final String name;
        private final SyncMode mode;
        private final List<String> pk;
        private String timeColumn;
        private String createdColumn;
        private final Set<String> excluded = new LinkedHashSet<>();
        private String fileRefColumn;
        private String noticeIdColumn;
        private Long zlwIdFloor;
        private boolean idCollisionCheck;
        private String batchFilter;

        private Builder(String name, SyncMode mode, List<String> pk) {
            this.name = name;
            this.mode = mode;
            this.pk = pk;
        }

        public Builder time(String column) { this.timeColumn = column; return this; }
        public Builder created(String column) { this.createdColumn = column; return this; }
        public Builder exclude(String... columns) { this.excluded.addAll(List.of(columns)); return this; }
        public Builder fileRef(String column) { this.fileRefColumn = column; return this; }
        public Builder noticeId(String column) { this.noticeIdColumn = column; return this; }
        public Builder zlwIdFloor(long floor) { this.zlwIdFloor = floor; return this; }
        public Builder idCollisionCheck() { this.idCollisionCheck = true; return this; }

        public SyncTable build() {
            if (mode == SyncMode.STREAM && (timeColumn == null || pk.size() != 1)) {
                throw new IllegalArgumentException(name + "：增量表必须有时间列且是单列主键");
            }
            if (mode == SyncMode.BATCH && (pk.size() != 1 || batchFilter == null
                || batchFilter.chars().filter(c -> c == '?').count() != 1)) {
                throw new IllegalArgumentException(name + "：批次表必须是单列主键，批次条件只含一个参数");
            }
            return new SyncTable(this);
        }
    }
}
