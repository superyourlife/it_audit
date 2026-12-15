package com.szkingdom.module.sync.support;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 同步告警。12-15 确认先只写日志：统一用 logger {@code SYNC_ALERT}、前缀 {@code [SYNC-ALERT]}，
 * 运维可以单独配 appender 或按前缀采集。
 */
public final class SyncAlert {

    private static final Logger ALERT = LoggerFactory.getLogger("SYNC_ALERT");

    private SyncAlert() {
    }

    /** @param code 告警类别，便于检索，例如 STUCK、HTTP、APPLY、FILE、RECON、SCHEMA、CLEANUP */
    public static void raise(String code, String message, Object... args) {
        ALERT.error("[SYNC-ALERT][" + code + "] " + message, args);
    }
}
