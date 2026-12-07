package com.szkingdom.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * 指标数据同步线程池配置。
 */
@Configuration
public class IndicatorDataThreadPoolConfig {

    public static final String INDICATOR_DATA_SYNC_EXECUTOR = "indicatorDataSyncExecutor";

    /**
     * 监管端审核通过后，同步报送记录到指标明细表的线程池。
     */
    @Bean(INDICATOR_DATA_SYNC_EXECUTOR)
    public ThreadPoolTaskExecutor indicatorDataSyncExecutor(
            @Value("${data-report.sync.core-pool-size:2}") int corePoolSize,
            @Value("${data-report.sync.max-pool-size:4}") int maxPoolSize,
            @Value("${data-report.sync.queue-capacity:200}") int queueCapacity
    ) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(corePoolSize);
        executor.setMaxPoolSize(maxPoolSize);
        executor.setQueueCapacity(queueCapacity);
        executor.setThreadNamePrefix("indicator-sync-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }
}
