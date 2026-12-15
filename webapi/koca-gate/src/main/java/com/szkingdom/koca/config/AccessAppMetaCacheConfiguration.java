package com.szkingdom.koca.config;

import com.szkingdom.koca.auth.bean.AccessApp;
import com.szkingdom.koca.auth.exception.AuthException;
import com.szkingdom.koca.auth.security.accessapp.meta.MemoryAccessAppAuthMetaManager;
import com.szkingdom.koca.auth.service.AccessAppAuthMetaLoader;
import com.szkingdom.koca.auth.service.AccessAppAuthMetaManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import java.util.HashMap;
import java.util.Map;

@Configuration(proxyBeanMethods = false)
@EnableScheduling
@ConditionalOnProperty(name = "koca.security.access-app.enabled", havingValue = "true")
@ConditionalOnProperty(name = "koca.security.access-app.app-auth.source", havingValue = "remote")
@ConditionalOnProperty(name = "koca.security.access-app.app-auth.store-type", havingValue = "local",
    matchIfMissing = true)
public class AccessAppMetaCacheConfiguration {

    @Bean
    @ConditionalOnMissingBean(AccessAppAuthMetaManager.class)
    RemoteAccessAppMetaCache remoteAccessAppMetaCache(
        @Qualifier("remoteAppAuthMetaLoader") AccessAppAuthMetaLoader loader) {
        return new RemoteAccessAppMetaCache(loader);
    }

    static final class RemoteAccessAppMetaCache extends MemoryAccessAppAuthMetaManager {

        private static final Logger LOGGER = LoggerFactory.getLogger(RemoteAccessAppMetaCache.class);
        private static final String REFRESH_DELAY = "${koca.security.access-app.app-auth.refresh-delay:30s}";

        private final AccessAppAuthMetaLoader loader;

        RemoteAccessAppMetaCache(AccessAppAuthMetaLoader loader) {
            this.loader = loader;
        }

        @Scheduled(initialDelayString = REFRESH_DELAY, fixedDelayString = REFRESH_DELAY)
        void refreshAccessAppMetadata() {
            Map<String, AccessApp> previousMetadata;
            synchronized (this) {
                previousMetadata = super.queryAllAccessApp();
            }

            try {
                Map<String, AccessApp> metadata = loader.metaLoad();
                if (metadata == null) {
                    LOGGER.warn("Third-party application metadata refresh returned no snapshot.");
                    return;
                }
                synchronized (this) {
                    // A manual refresh may have updated the cache during the remote call.
                    if (super.queryAllAccessApp() == previousMetadata) {
                        storeAccessAppMeta(metadata);
                        LOGGER.debug("Refreshed third-party application metadata. applicationCount={}", metadata.size());
                    }
                }
            } catch (AuthException | SecurityException exception) {
                LOGGER.warn("Third-party application metadata refresh failed ({}).",
                    exception.getClass().getSimpleName());
            }
        }

        @Override
        public synchronized void storeAccessAppMeta(Map<String, AccessApp> metadata) {
            super.storeAccessAppMeta(new HashMap<>(metadata));
        }

        @Override
        public synchronized void storeAccessAppMeta(AccessApp accessApp) {
            Map<String, AccessApp> metadata = new HashMap<>(super.queryAllAccessApp());
            metadata.put(accessApp.getAppKey(), accessApp);
            super.storeAccessAppMeta(metadata);
        }

        @Override
        public synchronized Map<String, AccessApp> queryAllAccessApp() {
            return new HashMap<>(super.queryAllAccessApp());
        }

        @Override
        public synchronized AccessApp queryAccessApp(String appKey) {
            return super.queryAccessApp(appKey);
        }
    }
}
