package com.szkingdom.module.sync.remote;

import com.szkingdom.module.sync.core.ApplyResult;
import com.szkingdom.module.sync.core.RowOp;

import java.util.List;
import java.util.Map;

/**
 * 互联网同步接口的报文定义。所有接口都是 {@code POST {sync.path-prefix}/{接口名}}，JSON 请求体，带签名头。
 * 行数据统一是“列名（大写）→ 文本”，加密列是明文（HTTPS 传输）。
 */
public final class SyncApi {

    /** 增量概况：各表最大更新时间、表结构签名；同时记下证联网的拉取进度（清理前核对用）。 */
    public static final String CHANGES = "changes";
    /** 按（更新时间, 主键）分页拉取一张表。 */
    public static final String PULL = "pull";
    /** 按主键取行。 */
    public static final String ROWS = "rows";
    /** 执行写操作。 */
    public static final String APPLY = "apply";
    /** 拉取删除日志。 */
    public static final String DELETES = "deletes";
    /** 一张表每行的摘要（用户表、镜像表比对）。 */
    public static final String DIGESTS = "digests";
    /** 多张表的整表摘要（镜像表先比整表，一样就跳过）。 */
    public static final String TABLE_DIGESTS = "tableDigests";
    /** 对账：按创建日期统计行数。 */
    public static final String COUNT = "count";
    /** 科技风险批次：互联网全部批次行的摘要。 */
    public static final String BATCH_LIST = "batchList";
    /** 科技风险批次：在一个事务里删掉一个批次的全部结果（按登记顺序倒序删）。 */
    public static final String BATCH_CLEAR = "batchClear";
    /** 科技风险批次：在一个事务里批量插入一张批次表的一页。 */
    public static final String BATCH_INSERT = "batchInsert";
    /** 附件：哪些文件互联网没有。 */
    public static final String FILE_MISSING = "fileMissing";
    /** 附件：文件信息、大小、SM3。 */
    public static final String FILE_INFO = "fileInfo";
    /** 附件：分片读取。 */
    public static final String FILE_READ = "fileRead";
    /** 附件：分片写入。 */
    public static final String FILE_CHUNK = "fileChunk";
    /** 附件：写完校验并登记。 */
    public static final String FILE_COMMIT = "fileCommit";

    private SyncApi() {
    }

    public record Cursor(String time, String pk) {
    }

    public record ChangesRequest(Map<String, Cursor> pullCursors) {
    }

    /**
     * @param now              互联网数据库当前时间
     * @param maxTimes         各增量表最大更新时间
     * @param columnSignatures 各同步表的列名签名
     * @param deleteMaxTime    删除日志最大时间
     * @param errors           读取出错的表（例如没执行迁移脚本）→ 原因
     */
    public record ChangesResponse(String now, Map<String, String> maxTimes, Map<String, String> columnSignatures,
                                  String deleteMaxTime, Map<String, String> errors) {
    }

    public record PullRequest(String table, String afterTime, String afterPk, int limit, long maxBytes) {
    }

    public record RowsResponse(List<Map<String, String>> rows, boolean more) {
    }

    public record RowsRequest(String table, List<String> keys) {
    }

    public record ApplyRequest(String table, List<RowOp> ops) {
    }

    public record ApplyResponse(List<ApplyResult> results) {
    }

    public record DeletesRequest(String afterTime, Long afterId, int limit) {
    }

    /** @param stillExists 这行现在又存在（删除后用同一主键重建），对方不要删，只推进游标 */
    public record DeleteLog(long id, String time, String table, String key, boolean stillExists) {
    }

    public record DeletesResponse(List<DeleteLog> logs, boolean more) {
    }

    public record DigestsRequest(String table) {
    }

    public record DigestsResponse(Map<String, String> digests) {
    }

    public record TableDigestsRequest(List<String> tables) {
    }

    public record TableDigestsResponse(Map<String, String> digests, Map<String, String> errors) {
    }

    /** @param noticeCutoff 早于这个时间创建的任务通知及其记录不计（互联网可能已清理） */
    public record CountRequest(String table, String fromDate, String noticeCutoff) {
    }

    public record CountResponse(Map<String, Long> counts) {
    }

    public record BatchListRequest() {
    }

    /** @param digests 批次行主键文本 → 整行摘要 */
    public record BatchListResponse(Map<String, String> digests) {
    }

    public record BatchClearRequest(String batchId) {
    }

    /** @param deleted 表名 → 删除行数 */
    public record BatchClearResponse(Map<String, Integer> deleted) {
    }

    public record BatchInsertRequest(String table, List<Map<String, String>> rows) {
    }

    public record BatchInsertResponse(int inserted) {
    }

    public record FileCodes(List<String> codes) {
    }

    public record FileInfoRequest(String code) {
    }

    /**
     * @param info   koca_file_info 整行；文件不存在时为 null
     * @param layout 文件位置：PATH_NAME（storage_path 目录 + storage_name）或 PATH（storage_path 就是文件）
     */
    public record FileInfo(Map<String, String> info, String layout, long size, String sm3) {
    }

    public record FileReadRequest(String code, long offset, int length) {
    }

    /** @param data Base64 */
    public record FileReadResponse(String data, boolean eof) {
    }

    /** @param data Base64 */
    public record FileChunkRequest(Map<String, String> info, String layout, long offset, String data) {
    }

    public record FileCommitRequest(Map<String, String> info, String layout, long size, String sm3) {
    }

    public record Ok(boolean ok) {
    }
}
