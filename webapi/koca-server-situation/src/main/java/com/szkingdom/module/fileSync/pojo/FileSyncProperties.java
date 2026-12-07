package com.szkingdom.module.fileSync.pojo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.annotation.PostConstruct;
import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * 文件同步配置属性
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "file-sync")
public class FileSyncProperties {
    /**
     * 分片大小 5MB
     */
    private long chunkSize = 5242880;
    
    /**
     * 触发分片的文件大小阈值 20MB
     */
    private long chunkThreshold = 20971520;
    
    /**
     * 最大并行上传数
     */
    private int maxParallelUploads = 5;
    
    /**
     * 带宽限制 (MB/s)
     */
    private double bandwidthLimit = 10.0;
    
    /**
     * 分片上传失败重试次数
     */
    private int maxRetryTimes = 3;
    
    /**
     * 异步合并线程池大小
     */
    private int mergeThreadPoolSize = 2;
    
    /**
     * 目标服务器地址
     */
    private String targetServerUrl;
    
    /**
     * 分片存储路径
     */
    private String chunkStoragePath = "/tmp/file-chunks";


}