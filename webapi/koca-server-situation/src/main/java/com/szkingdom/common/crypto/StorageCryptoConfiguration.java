package com.szkingdom.common.crypto;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 注册落库加密组件。始终创建，是否加密由 {@code crypto.storage.enabled} 决定（默认关）。
 */
@Configuration
@EnableConfigurationProperties(StorageCryptoProperties.class)
public class StorageCryptoConfiguration {

    @Bean
    public StorageCrypto storageCrypto(StorageCryptoProperties properties) {
        StorageCrypto crypto = new StorageCrypto(properties.isEnabled(), properties.getActiveVersion(), properties.getKeys());
        StorageCrypto.install(crypto);
        return crypto;
    }
}
