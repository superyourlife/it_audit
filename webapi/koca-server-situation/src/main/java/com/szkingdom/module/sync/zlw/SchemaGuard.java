package com.szkingdom.module.sync.zlw;

import com.szkingdom.module.sync.core.RowApplier;
import com.szkingdom.module.sync.jdbc.TableMetaCache;
import com.szkingdom.module.sync.meta.SyncRegistry;
import com.szkingdom.module.sync.meta.SyncTable;
import com.szkingdom.module.sync.support.SyncAlert;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * 表结构核对：两边参与同步的列名不一致（例如一边没执行迁移脚本）的表暂停同步并告警，
 * 避免两边永远比出差异或写入失败。每轮增量开始时用互联网返回的列名签名刷新一次，用户比对和快照共用结果。
 */
public class SchemaGuard {

    private final TableMetaCache meta;
    private volatile Map<String, String> blocked = Collections.emptyMap();

    public SchemaGuard(TableMetaCache meta) {
        this.meta = meta;
    }

    /**
     * @param remoteSignatures 互联网各表的列名签名
     * @param remoteErrors     互联网读取出错的表
     */
    public void refresh(Map<String, String> remoteSignatures, Map<String, String> remoteErrors) {
        meta.clear();
        Map<String, String> now = new LinkedHashMap<>();
        for (SyncTable t : SyncRegistry.all()) {
            String reason = null;
            if (remoteErrors != null && remoteErrors.containsKey(t.name())) {
                reason = "互联网：" + remoteErrors.get(t.name());
            } else {
                try {
                    String local = meta.columnSignature(t);
                    String remote = remoteSignatures == null ? null : remoteSignatures.get(t.name());
                    if (!Objects.equals(local, remote)) {
                        reason = "两边参与同步的列不一致";
                    }
                } catch (RuntimeException e) {
                    reason = "证联网：" + RowApplier.shortMessage(e);
                }
            }
            if (reason != null) {
                now.put(t.name(), reason);
            }
        }
        if (!now.equals(blocked) && !now.isEmpty()) {
            SyncAlert.raise("SCHEMA", "以下表结构不一致或不可读，暂停同步：{}", now);
        }
        blocked = Collections.unmodifiableMap(now);
    }

    public boolean isBlocked(SyncTable t) {
        return blocked.containsKey(t.name());
    }

    public Set<String> blockedTables() {
        return blocked.keySet();
    }
}
