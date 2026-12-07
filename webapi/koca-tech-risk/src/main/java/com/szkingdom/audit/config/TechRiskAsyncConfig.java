/*
 * <p>文件名称: TechRiskAsyncConfig.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * 科技风险异步执行配置。
 *
 * <p>模型批次在提交事务提交后由 {@code @Async} 方法执行。未启用异步时该方法会在提交请求线程内同步跑完整批，
 * KOCA 定时任务回调也会因此等待到超时，所以这里显式启用异步并为跑分提供独立线程池。</p>
 */
@Configuration
@EnableAsync
public class TechRiskAsyncConfig {

    /** 跑分批次执行线程池的 Bean 名称，供 {@code @Async} 精确指定。 */
    public static final String RUN_EXECUTOR = "techRiskRunExecutor";

    /**
     * 跑分批次执行线程池。
     *
     * <p>同一模型同时只允许一个运行中批次，因此并发批次数量不超过模型数量，小线程池即可。
     * 队列满时拒绝而不是在调用线程执行，避免重新退化为同步阻塞提交请求。</p>
     *
     * @param coreSize 核心线程数
     * @param maxSize 最大线程数
     * @param queueCapacity 等待队列长度
     * @return 线程池
     */
    @Bean(RUN_EXECUTOR)
    public ThreadPoolTaskExecutor techRiskRunExecutor(
        @Value("${techrisk.run.executor.core-size:2}") int coreSize,
        @Value("${techrisk.run.executor.max-size:4}") int maxSize,
        @Value("${techrisk.run.executor.queue-capacity:200}") int queueCapacity) {
        ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(coreSize);
        executor.setMaxPoolSize(maxSize);
        executor.setQueueCapacity(queueCapacity);
        executor.setThreadNamePrefix("tech-risk-run-");
        executor.setRejectedExecutionHandler(new ThreadPoolExecutor.AbortPolicy());
        // 停机时等待正在执行的批次收尾，减少批次停留在 RUNNING 的情况。
        executor.setWaitForTasksToCompleteOnShutdown(true);
        executor.setAwaitTerminationSeconds(60);
        // 由 Spring 在 afterPropertiesSet 中初始化，这里不手动调用 initialize。
        return executor;
    }
}
