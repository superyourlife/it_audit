package com.szkingdom.module.fileSync.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * 线程池配置类
 */
@Configuration
public class ThreadPoolConfig {
    /**
     * 文件同步线程池
     */
    @Bean("fileSyncExecutor")
    public ThreadPoolTaskExecutor fileSyncExecutor(
            @Value("${file-sync.max-parallel-uploads:5}") int maxParallelUploads) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(maxParallelUploads);
        executor.setMaxPoolSize(maxParallelUploads * 2);
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("file-sync-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }
    
    /**
     * 分片上传线程池
     */
    @Bean("chunkUploadExecutor")
    public ThreadPoolTaskExecutor chunkUploadExecutor() {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(Runtime.getRuntime().availableProcessors());
        executor.setMaxPoolSize(Runtime.getRuntime().availableProcessors() * 2);
        executor.setQueueCapacity(200);
        executor.setThreadNamePrefix("chunk-upload-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }
    
    /**
     * 文件合并线程池
     */
    @Bean("mergeExecutor")
    public ThreadPoolTaskExecutor mergeExecutor(
            @Value("${file-sync.merge-thread-pool-size:2}") int mergeThreadPoolSize) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(mergeThreadPoolSize);
        executor.setMaxPoolSize(mergeThreadPoolSize);
        executor.setQueueCapacity(50);
        executor.setThreadNamePrefix("file-merge-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.CallerRunsPolicy());
        executor.initialize();
        return executor;
    }
}