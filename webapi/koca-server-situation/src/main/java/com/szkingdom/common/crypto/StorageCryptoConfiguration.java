package com.szkingdom.common.crypto;

import org.mybatis.spring.boot.autoconfigure.ConfigurationCustomizer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 注册落库加密组件。始终创建，是否加密由 {@code crypto.storage.enabled} 决定（默认关）。
 *
 * <p>配置了密钥时给 MyBatis 注册 {@link StorageCryptoInterceptor}：开关打开时写入加密，读取始终解密。
 * 没有密钥（开发环境）时不注册，业务 SQL 完全不受影响。</p>
 */
@Configuration
@EnableConfigurationProperties(StorageCryptoProperties.class)
public class StorageCryptoConfiguration {

    private static final Logger log = LoggerFactory.getLogger(StorageCryptoConfiguration.class);

    @Bean
    public StorageCrypto storageCrypto(StorageCryptoProperties properties) {
        StorageCrypto crypto = new StorageCrypto(properties.isEnabled(), properties.getActiveVersion(), properties.getKeys());
        StorageCrypto.install(crypto);
        return crypto;
    }

    @Bean
    public ConfigurationCustomizer storageCryptoMybatisCustomizer(StorageCrypto crypto) {
        return configuration -> {
            if (!crypto.hasKeys()) {
                return;
            }
            configuration.addInterceptor(new StorageCryptoInterceptor(() -> crypto));
            log.info("[crypto] 已注册填报数据落库加密拦截器，写入加密：{}", crypto.isEnabled() ? "开" : "关（只解密）");
        };
    }
}
