package com.szkingdom.module.sync.file;

import com.szkingdom.module.sync.config.SyncProperties;
import com.szkingdom.module.sync.core.RowApplier;
import com.szkingdom.module.sync.remote.InternetSyncClient;
import com.szkingdom.module.sync.remote.SyncApi;
import com.szkingdom.module.sync.state.SyncStateStore;
import com.szkingdom.module.sync.state.SyncStateStore.FileTask;
import com.szkingdom.module.sync.support.SyncAlert;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 证联网侧的附件同步，按引用驱动：同步到一行带附件引用（file_code）的数据时，保证对方也有这个文件。
 *
 * <ul>
 *   <li>证联网 → 互联网：写互联网之前同步上传（分片 + SM3 校验），上传失败这行本次不写，进失败表重试</li>
 *   <li>互联网 → 证联网：数据先落库，文件建下载任务异步拉取（分片 + SM3 校验），失败按退避重试，
 *       超过次数置为 FAILED 并告警</li>
 * </ul>
 */
public class ZlwFileSync {

    private static final Logger log = LoggerFactory.getLogger(ZlwFileSync.class);

    private final FileStorage files;
    private final InternetSyncClient client;
    private final SyncStateStore state;
    private final SyncProperties.File cfg;

    public ZlwFileSync(FileStorage files, InternetSyncClient client, SyncStateStore state, SyncProperties.File cfg) {
        this.files = files;
        this.client = client;
        this.state = state;
        this.cfg = cfg;
    }

    /** 互联网来的数据引用了本地没有的文件：建下载任务。 */
    public void ensureLocal(Collection<String> codes) {
        Set<String> wanted = new LinkedHashSet<>(codes);
        wanted.removeIf(c -> c == null || c.isBlank());
        if (wanted.isEmpty()) {
            return;
        }
        Set<String> known = files.knownCodes(wanted);
        for (String code : wanted) {
            if (!known.contains(code)) {
                state.addFileTask(code);
            }
        }
    }

    /**
     * 要写到互联网的数据引用的文件：互联网没有就上传。
     *
     * @return 上传失败的 file_code → 原因
     */
    public Map<String, String> ensureRemote(Collection<String> codes) {
        Map<String, String> failures = new LinkedHashMap<>();
        List<String> wanted = new ArrayList<>(new LinkedHashSet<>(codes));
        wanted.removeIf(c -> c == null || c.isBlank());
        if (wanted.isEmpty()) {
            return failures;
        }
        List<String> missing;
        try {
            missing = client.call(SyncApi.FILE_MISSING, new SyncApi.FileCodes(wanted), SyncApi.FileCodes.class).codes();
        } catch (RuntimeException e) {
            wanted.forEach(c -> failures.put(c, "查询互联网附件失败：" + e.getMessage()));
            return failures;
        }
        for (String code : missing) {
            try {
                upload(code);
            } catch (RuntimeException e) {
                failures.put(code, "上传附件失败：" + RowApplier.shortMessage(e));
                SyncAlert.raise("FILE", "附件 {} 上传到互联网失败：{}", code, e.getMessage());
            }
        }
        return failures;
    }

    void upload(String code) {
        Map<String, String> info = files.info(code);
        if (info == null) {
            throw new IllegalStateException("证联网没有这个附件的信息");
        }
        FileStorage.Located located = files.locate(info);
        if (located == null) {
            throw new IllegalStateException("证联网找不到附件文件");
        }
        long size = FileStorage.size(located.path());
        if (size > cfg.getMaxFileSize()) {
            throw new IllegalStateException("附件超过大小上限：" + size);
        }
        String sm3 = FileStorage.sm3(located.path());
        long offset = 0;
        do {
            byte[] data = files.read(located.path(), offset, cfg.getChunkSize());
            client.call(SyncApi.FILE_CHUNK, new SyncApi.FileChunkRequest(info, located.layout(), offset,
                Base64.getEncoder().encodeToString(data)), SyncApi.Ok.class);
            offset += data.length;
            if (data.length == 0) {
                break;
            }
        } while (offset < size);
        client.call(SyncApi.FILE_COMMIT, new SyncApi.FileCommitRequest(info, located.layout(), size, sm3), SyncApi.Ok.class);
        log.info("[sync] 附件 {} 已上传到互联网，{} 字节", code, size);
    }

    /** 执行到期的下载任务。 */
    public void runDownloads() {
        for (FileTask task : state.dueFileTasks(cfg.getBatchSize())) {
            try {
                download(task.fileCode());
                state.finishFileTask(task.fileCode());
            } catch (RuntimeException e) {
                int attempts = task.attempts() + 1;
                long minutes = Math.min(60, 1L << Math.min(attempts, 6));
                state.failFileTask(task.fileCode(), RowApplier.shortMessage(e), attempts, cfg.getMaxAttempts(),
                    LocalDateTime.now().plusMinutes(minutes));
                if (attempts >= cfg.getMaxAttempts()) {
                    SyncAlert.raise("FILE", "附件 {} 下载失败 {} 次，已停止重试，请人工处理：{}", task.fileCode(), attempts, e.getMessage());
                } else {
                    log.warn("[sync] 附件 {} 第 {} 次下载失败，{} 分钟后重试：{}", task.fileCode(), attempts, minutes, e.getMessage());
                }
            }
        }
    }

    void download(String code) {
        Map<String, String> existing = files.info(code);
        if (existing != null && files.locate(existing) != null) {
            return;
        }
        SyncApi.FileInfo fi = client.call(SyncApi.FILE_INFO, new SyncApi.FileInfoRequest(code), SyncApi.FileInfo.class);
        if (fi.info() == null) {
            throw new IllegalStateException("互联网暂时没有这个文件");
        }
        if (fi.size() > cfg.getMaxFileSize()) {
            throw new IllegalStateException("附件超过大小上限：" + fi.size());
        }
        Map<String, String> localInfo = files.localInfo(fi.info());
        Path target = files.targetPath(localInfo, fi.layout());
        long offset = 0;
        if (fi.size() == 0) {
            files.writePart(target, 0, new byte[0]);
        }
        while (offset < fi.size()) {
            SyncApi.FileReadResponse r = client.call(SyncApi.FILE_READ,
                new SyncApi.FileReadRequest(code, offset, cfg.getChunkSize()), SyncApi.FileReadResponse.class);
            byte[] data = Base64.getDecoder().decode(r.data());
            if (data.length == 0) {
                break;
            }
            files.writePart(target, offset, data);
            offset += data.length;
        }
        files.commitPart(target, fi.size(), fi.sm3());
        files.registerInfo(localInfo);
        log.info("[sync] 附件 {} 已从互联网下载，{} 字节", code, fi.size());
    }
}
