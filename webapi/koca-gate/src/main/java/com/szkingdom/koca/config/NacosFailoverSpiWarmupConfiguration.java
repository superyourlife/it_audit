/*
 * <p>文件名称: NacosFailoverSpiWarmupConfiguration.java</p>
 * <p>项目描述: KOCA 金证云原生平台 v1.3.0</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */

package com.szkingdom.koca.config;

import com.alibaba.nacos.client.naming.backups.FailoverDataSource;
import com.alibaba.nacos.common.spi.NacosServiceLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Warms up the Nacos naming failover SPI before KOCA starts service discovery
 * asynchronously.
 *
 * <p>Nacos caches SPI provider classes in {@link NacosServiceLoader}. The KOCA
 * discovery initialization can run on a {@code ForkJoinPool.commonPool} worker
 * whose context class loader is the JDK application class loader. That loader
 * cannot see service descriptors inside a Spring Boot executable JAR. Loading
 * the provider here, on the Spring application thread, makes the cached class
 * available when Nacos creates its failover reactor later.</p>
 *
 */
@Configuration(proxyBeanMethods = false)
public class NacosFailoverSpiWarmupConfiguration {

    private static final Logger LOG = LoggerFactory.getLogger(NacosFailoverSpiWarmupConfiguration.class);

    private static final String SPI_RESOURCE = "META-INF/services/"
        + FailoverDataSource.class.getName();

    /**
     * Runs before regular singleton beans are created, while KOCA asynchronous
     * discovery initialization has not started.
     *
     * @return Nacos failover SPI warm-up post processor
     */
    @Bean
    static BeanFactoryPostProcessor nacosFailoverDataSourceSpiWarmup() {
        return beanFactory -> warmUp();
    }

    static int warmUp() {
        Thread thread = Thread.currentThread();
        ClassLoader originalClassLoader = thread.getContextClassLoader();
        ClassLoader nacosClassLoader = FailoverDataSource.class.getClassLoader();

        try {
            thread.setContextClassLoader(nacosClassLoader);
            int providerCount = NacosServiceLoader.load(FailoverDataSource.class).size();
            if (providerCount == 0) {
                LOG.warn("Nacos failover SPI warm-up found no provider. resource={}, classLoader={}",
                    SPI_RESOURCE, nacosClassLoader);
            } else {
                LOG.info("Nacos failover SPI warm-up completed. providerCount={}, classLoader={}",
                    providerCount, nacosClassLoader);
            }
            return providerCount;
        } catch (Throwable throwable) {
            LOG.warn("Nacos failover SPI warm-up failed. resource={}, classLoader={}",
                SPI_RESOURCE, nacosClassLoader, throwable);
            return 0;
        } finally {
            thread.setContextClassLoader(originalClassLoader);
        }
    }
}

