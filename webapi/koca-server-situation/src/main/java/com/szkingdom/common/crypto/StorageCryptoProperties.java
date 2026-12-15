package com.szkingdom.common.crypto;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 落库加密配置，前缀 {@code crypto.storage}。默认关闭，只在互联网生产环境打开。
 *
 * <pre>
 * crypto:
 *   storage:
 *     enabled: true            # 打开后写库加密；读库始终按“有前缀就解密”处理
 *     active-version: v1       # 新数据用哪个版本的密钥加密
 *     keys:
 *       v1: 32 位十六进制密钥    # 放配置中心，不进代码仓库
 *     migrate-existing: false  # 设为 true 并重启一次，把存量明文加密，完成后改回 false
 * </pre>
 */
@ConfigurationProperties(prefix = "crypto.storage")
public class StorageCryptoProperties {

    private boolean enabled = false;
    private String activeVersion = "v1";
    private Map<String, String> keys = new LinkedHashMap<>();
    private boolean migrateExisting = false;
    private int migrateBatchSize = 200;

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }

    public String getActiveVersion() {
        return activeVersion;
    }

    public void setActiveVersion(String activeVersion) {
        this.activeVersion = activeVersion;
    }

    public Map<String, String> getKeys() {
        return keys;
    }

    public void setKeys(Map<String, String> keys) {
        this.keys = keys == null ? new LinkedHashMap<>() : keys;
    }

    public boolean isMigrateExisting() {
        return migrateExisting;
    }

    public void setMigrateExisting(boolean migrateExisting) {
        this.migrateExisting = migrateExisting;
    }

    public int getMigrateBatchSize() {
        return migrateBatchSize;
    }

    public void setMigrateBatchSize(int migrateBatchSize) {
        this.migrateBatchSize = migrateBatchSize;
    }
}
