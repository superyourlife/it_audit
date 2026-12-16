package com.szkingdom.module.sync.internet;

import com.szkingdom.module.sync.config.SyncProperties;
import com.szkingdom.module.sync.core.ApplyResult;
import com.szkingdom.module.sync.core.Digests;
import com.szkingdom.module.sync.core.RowApplier;
import com.szkingdom.module.sync.deletelog.DeleteLogReader;
import com.szkingdom.module.sync.file.FileStorage;
import com.szkingdom.module.sync.jdbc.ReconQueries;
import com.szkingdom.module.sync.jdbc.RowStore;
import com.szkingdom.module.sync.jdbc.SyncDb;
import com.szkingdom.module.sync.jdbc.ValueCodec;
import com.szkingdom.module.sync.meta.SyncMode;
import com.szkingdom.module.sync.meta.SyncRegistry;
import com.szkingdom.module.sync.meta.SyncTable;
import com.szkingdom.module.sync.remote.SyncApi;
import com.szkingdom.module.sync.state.SyncStateStore;
import com.szkingdom.module.sync.support.SyncJson;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 互联网侧同步接口的实现。互联网只被动响应证联网的请求，不主动连证联网。
 */
public class InternetSyncService {

    private static final Logger log = LoggerFactory.getLogger(InternetSyncService.class);

    /** 证联网最近一次来拉取的时间（清理前核对用）。 */
    public static final String CURSOR_ZLW_REQUEST = "zlw.request";
    /** 证联网对各表的拉取进度，键为 zlw.pull.表名。 */
    public static final String CURSOR_ZLW_PULL_PREFIX = "zlw.pull.";

    private static final int MAX_ROWS = 2000;

    private final SyncProperties props;
    private final SyncDb db;
    private final RowStore store;
    private final RowApplier applier;
    private final SyncStateStore state;
    private final DeleteLogReader deleteLogReader;
    private final FileStorage files;
    private final SnapshotCacheEvictor cacheEvictor;

    public InternetSyncService(SyncProperties props, SyncDb db, RowStore store, RowApplier applier, SyncStateStore state,
                               DeleteLogReader deleteLogReader, FileStorage files, SnapshotCacheEvictor cacheEvictor) {
        this.props = props;
        this.db = db;
        this.store = store;
        this.applier = applier;
        this.state = state;
        this.deleteLogReader = deleteLogReader;
        this.files = files;
        this.cacheEvictor = cacheEvictor;
    }

    public Object handle(String action, byte[] body) {
        return switch (action) {
            case SyncApi.CHANGES -> changes(SyncJson.read(body, SyncApi.ChangesRequest.class));
            case SyncApi.PULL -> pull(SyncJson.read(body, SyncApi.PullRequest.class));
            case SyncApi.ROWS -> rows(SyncJson.read(body, SyncApi.RowsRequest.class));
            case SyncApi.APPLY -> apply(SyncJson.read(body, SyncApi.ApplyRequest.class));
            case SyncApi.DELETES -> deletes(SyncJson.read(body, SyncApi.DeletesRequest.class));
            case SyncApi.DIGESTS -> digests(SyncJson.read(body, SyncApi.DigestsRequest.class));
            case SyncApi.TABLE_DIGESTS -> tableDigests(SyncJson.read(body, SyncApi.TableDigestsRequest.class));
            case SyncApi.COUNT -> count(SyncJson.read(body, SyncApi.CountRequest.class));
            case SyncApi.BATCH_LIST -> batchList();
            case SyncApi.BATCH_CLEAR -> batchClear(SyncJson.read(body, SyncApi.BatchClearRequest.class));
            case SyncApi.BATCH_INSERT -> batchInsert(SyncJson.read(body, SyncApi.BatchInsertRequest.class));
            case SyncApi.FILE_MISSING -> new SyncApi.FileCodes(files.missing(SyncJson.read(body, SyncApi.FileCodes.class).codes()));
            case SyncApi.FILE_INFO -> fileInfo(SyncJson.read(body, SyncApi.FileInfoRequest.class));
            case SyncApi.FILE_READ -> fileRead(SyncJson.read(body, SyncApi.FileReadRequest.class));
            case SyncApi.FILE_CHUNK -> fileChunk(SyncJson.read(body, SyncApi.FileChunkRequest.class));
            case SyncApi.FILE_COMMIT -> fileCommit(SyncJson.read(body, SyncApi.FileCommitRequest.class));
            default -> throw new IllegalArgumentException("未知接口：" + action);
        };
    }

    SyncApi.ChangesResponse changes(SyncApi.ChangesRequest req) {
        String now = store.dbNow();
        state.putCursor(CURSOR_ZLW_REQUEST, now, null);
        if (req.pullCursors() != null) {
            req.pullCursors().forEach((table, cursor) -> {
                SyncTable t = SyncRegistry.find(table);
                if (t != null && t.mode() == SyncMode.STREAM && cursor != null) {
                    state.putCursor(CURSOR_ZLW_PULL_PREFIX + t.name(), cursor.time(), cursor.pk());
                }
            });
        }
        Map<String, String> maxTimes = new LinkedHashMap<>();
        Map<String, String> signatures = new LinkedHashMap<>();
        Map<String, String> errors = new LinkedHashMap<>();
        for (SyncTable t : SyncRegistry.all()) {
            try {
                signatures.put(t.name(), store.metaCache().columnSignature(t));
                if (t.mode() == SyncMode.STREAM) {
                    store.fixNullTimes(t);
                    maxTimes.put(t.name(), store.maxTime(t));
                }
            } catch (RuntimeException e) {
                errors.put(t.name(), RowApplier.shortMessage(e));
            }
        }
        String deleteMax = db.jdbc().query("SELECT MAX(CREATED_AT) FROM SYNC_DELETE_LOG",
            rs -> rs.next() ? ValueCodec.toText(rs.getTimestamp(1)) : null);
        return new SyncApi.ChangesResponse(now, maxTimes, signatures, deleteMax, errors);
    }

    SyncApi.RowsResponse pull(SyncApi.PullRequest req) {
        SyncTable t = requireMode(req.table(), SyncMode.STREAM);
        int limit = Math.max(1, Math.min(MAX_ROWS, req.limit()));
        long maxBytes = Math.max(64 * 1024, Math.min(props.getPageMaxBytes() * 2L, req.maxBytes()));
        RowStore.Page page = store.pageByTime(t, req.afterTime(), req.afterPk(), limit, maxBytes);
        return new SyncApi.RowsResponse(page.rows(), page.more());
    }

    SyncApi.RowsResponse rows(SyncApi.RowsRequest req) {
        SyncTable t = SyncRegistry.require(req.table());
        if (req.keys() == null || req.keys().isEmpty()) {
            return new SyncApi.RowsResponse(List.of(), false);
        }
        if (req.keys().size() > MAX_ROWS) {
            throw new IllegalArgumentException("一次最多取 " + MAX_ROWS + " 行");
        }
        return new SyncApi.RowsResponse(new ArrayList<>(store.fetch(t, req.keys()).values()), false);
    }

    SyncApi.ApplyResponse apply(SyncApi.ApplyRequest req) {
        SyncTable t = SyncRegistry.require(req.table());
        if (req.ops() == null || req.ops().isEmpty()) {
            return new SyncApi.ApplyResponse(List.of());
        }
        if (req.ops().size() > MAX_ROWS) {
            throw new IllegalArgumentException("一次最多写 " + MAX_ROWS + " 行");
        }
        List<ApplyResult> results = applier.applyBatch(t, req.ops());
        if (t.mode() == SyncMode.MIRROR && results.stream().anyMatch(r -> r.status() == ApplyResult.Status.OK)) {
            cacheEvictor.evictLater();
        }
        return new SyncApi.ApplyResponse(results);
    }

    SyncApi.DeletesResponse deletes(SyncApi.DeletesRequest req) {
        int limit = Math.max(1, Math.min(MAX_ROWS, req.limit()));
        List<SyncApi.DeleteLog> logs = deleteLogReader.read(req.afterTime(), req.afterId(), limit + 1);
        boolean more = logs.size() > limit;
        return new SyncApi.DeletesResponse(more ? logs.subList(0, limit) : logs, more);
    }

    SyncApi.DigestsResponse digests(SyncApi.DigestsRequest req) {
        SyncTable t = SyncRegistry.require(req.table());
        if (t.mode() == SyncMode.STREAM || t.mode() == SyncMode.BATCH) {
            throw new IllegalArgumentException("增量表、批次表不做全表摘要：" + t.name());
        }
        return new SyncApi.DigestsResponse(store.rowDigests(t));
    }

    SyncApi.TableDigestsResponse tableDigests(SyncApi.TableDigestsRequest req) {
        Map<String, String> result = new LinkedHashMap<>();
        Map<String, String> errors = new LinkedHashMap<>();
        for (String table : req.tables()) {
            SyncTable t = SyncRegistry.require(table);
            try {
                result.put(t.name(), Digests.tableDigest(store.rowDigests(t)));
            } catch (RuntimeException e) {
                errors.put(t.name(), RowApplier.shortMessage(e));
            }
        }
        return new SyncApi.TableDigestsResponse(result, errors);
    }

    SyncApi.CountResponse count(SyncApi.CountRequest req) {
        SyncTable t = requireMode(req.table(), SyncMode.STREAM);
        return new SyncApi.CountResponse(ReconQueries.countByDay(db.jdbc(), t, req.fromDate(), req.noticeCutoff()));
    }

    SyncApi.BatchListResponse batchList() {
        return new SyncApi.BatchListResponse(store.rowDigests(SyncRegistry.batchTables().get(0)));
    }

    SyncApi.BatchClearResponse batchClear(SyncApi.BatchClearRequest req) {
        if (req.batchId() == null || req.batchId().isBlank()) {
            throw new IllegalArgumentException("批次 ID 不能为空");
        }
        List<SyncTable> tables = new ArrayList<>(SyncRegistry.batchTables());
        Collections.reverse(tables);
        Map<String, Integer> deleted = db.inTx(() -> {
            Map<String, Integer> counts = new LinkedHashMap<>();
            for (SyncTable t : tables) {
                counts.put(t.name(), store.deleteByBatch(t, req.batchId()));
            }
            return counts;
        });
        log.info("[sync] 清除科技风险批次 {}：{}", req.batchId(), deleted);
        return new SyncApi.BatchClearResponse(deleted);
    }

    SyncApi.BatchInsertResponse batchInsert(SyncApi.BatchInsertRequest req) {
        SyncTable t = requireMode(req.table(), SyncMode.BATCH);
        if (req.rows() == null || req.rows().isEmpty()) {
            return new SyncApi.BatchInsertResponse(0);
        }
        if (req.rows().size() > MAX_ROWS) {
            throw new IllegalArgumentException("一次最多写 " + MAX_ROWS + " 行");
        }
        return new SyncApi.BatchInsertResponse(db.inTx(() -> store.insertRows(t, req.rows())));
    }

    SyncApi.FileInfo fileInfo(SyncApi.FileInfoRequest req) {
        Map<String, String> info = files.info(req.code());
        FileStorage.Located located = info == null ? null : files.locate(info);
        if (located == null) {
            return new SyncApi.FileInfo(null, null, 0, null);
        }
        return new SyncApi.FileInfo(info, located.layout(), FileStorage.size(located.path()), FileStorage.sm3(located.path()));
    }

    SyncApi.FileReadResponse fileRead(SyncApi.FileReadRequest req) {
        Map<String, String> info = files.info(req.code());
        FileStorage.Located located = info == null ? null : files.locate(info);
        if (located == null) {
            throw new IllegalArgumentException("文件不存在：" + req.code());
        }
        int length = Math.max(1, Math.min(files.config().getChunkSize(), req.length()));
        byte[] data = files.read(located.path(), req.offset(), length);
        boolean eof = req.offset() + data.length >= FileStorage.size(located.path());
        return new SyncApi.FileReadResponse(Base64.getEncoder().encodeToString(data), eof);
    }

    SyncApi.Ok fileChunk(SyncApi.FileChunkRequest req) {
        Map<String, String> info = files.localInfo(req.info());
        Path target = files.targetPath(info, req.layout());
        files.writePart(target, req.offset(), Base64.getDecoder().decode(req.data()));
        return new SyncApi.Ok(true);
    }

    SyncApi.Ok fileCommit(SyncApi.FileCommitRequest req) {
        if (req.size() > files.config().getMaxFileSize()) {
            throw new IllegalArgumentException("文件超过大小上限");
        }
        Map<String, String> info = files.localInfo(req.info());
        Path target = files.targetPath(info, req.layout());
        files.commitPart(target, req.size(), req.sm3());
        files.registerInfo(info);
        log.info("[sync] 收到附件 {}，{} 字节", info.get("FILE_CODE"), req.size());
        return new SyncApi.Ok(true);
    }

    private static SyncTable requireMode(String table, SyncMode mode) {
        SyncTable t = SyncRegistry.require(table);
        if (t.mode() != mode) {
            throw new IllegalArgumentException(t.name() + " 不是" + mode + "表");
        }
        return t;
    }
}
