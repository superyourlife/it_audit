package com.szkingdom.common.crypto;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * 落库加解密的统一入口，供 MyBatis 拦截器、同步服务和业务代码调用。
 *
 * <ul>
 *   <li>{@link #encrypt}：开关打开时加密；开关关闭、值为空或已经是密文时原样返回。</li>
 *   <li>{@link #decrypt}：不论开关，值带密文格式就解密，否则按明文原样返回。
 *       所以开关切换、存量数据还没加密完时都能正常读取。</li>
 * </ul>
 *
 * <p>不经过 Spring 注入的地方（如业务代码里的工具方法）可以用静态实例：
 * Spring 启动时由 {@link StorageCryptoConfiguration} 设置，未设置时是“关闭、无密钥”的实例。</p>
 */
public class StorageCrypto {

    private static volatile StorageCrypto current = new StorageCrypto(false, "v1", Collections.emptyMap());

    private final boolean enabled;
    private final String activeVersion;
    private final Map<String, byte[]> keys;

    public StorageCrypto(boolean enabled, String activeVersion, Map<String, String> hexKeys) {
        this.enabled = enabled;
        this.activeVersion = activeVersion == null || activeVersion.isBlank() ? "v1" : activeVersion.trim();
        Map<String, byte[]> parsed = new HashMap<>();
        if (hexKeys != null) {
            hexKeys.forEach((version, hex) -> {
                if (hex != null && !hex.isBlank()) {
                    parsed.put(version.trim(), Sm4GcmCipher.hexKey(hex));
                }
            });
        }
        this.keys = Collections.unmodifiableMap(parsed);
        if (enabled && !this.keys.containsKey(this.activeVersion)) {
            throw new IllegalStateException("crypto.storage.enabled=true 但没有配置 crypto.storage.keys." + this.activeVersion);
        }
    }

    public static StorageCrypto get() {
        return current;
    }

    static void install(StorageCrypto crypto) {
        current = crypto;
    }

    public boolean isEnabled() {
        return enabled;
    }

    /** 配置了密钥：可能存在密文，读取时需要解密。 */
    public boolean hasKeys() {
        return !keys.isEmpty();
    }

    /** 开关打开时加密明文；空值、已是密文或开关关闭时原样返回。 */
    public String encrypt(String value) {
        if (!enabled || value == null || value.isEmpty() || isCiphertext(value)) {
            return value;
        }
        return Sm4GcmCipher.encrypt(value, activeVersion, keys.get(activeVersion));
    }

    /** 是密文就解密，否则原样返回。密文对应的密钥版本没有配置时抛异常，避免把密文当成内容展示。 */
    public String decrypt(String value) {
        Sm4GcmCipher.ParsedCiphertext parsed = Sm4GcmCipher.parse(value);
        if (parsed == null) {
            return value;
        }
        byte[] key = keys.get(parsed.version());
        if (key == null) {
            throw new IllegalStateException("缺少落库密钥 crypto.storage.keys." + parsed.version() + "，无法解密");
        }
        return Sm4GcmCipher.decrypt(parsed, key);
    }

    public boolean isCiphertext(String value) {
        return Sm4GcmCipher.parse(value) != null;
    }
}
