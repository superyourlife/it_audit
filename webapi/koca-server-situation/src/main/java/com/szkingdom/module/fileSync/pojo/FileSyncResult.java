package com.szkingdom.module.fileSync.pojo;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 文件同步任务结果
 * 移除所有Atomic类型，单线程同步不需要原子操作
 * 所有字段使用基本类型，解决Redis和Jackson序列化问题
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "文件同步任务执行结果")
public class FileSyncResult {

    @Schema(description = "同步任务ID", example = "sync-task-123456")
    private String taskId;

    @Schema(description = "同步是否成功", example = "true")
    @Builder.Default
    private boolean success = false;

    @Schema(description = "同步任务开始时间", example = "2024-05-20 10:00:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;

    @Schema(description = "同步任务结束时间", example = "2024-05-20 10:30:00")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;

    @Schema(description = "同步任务的总文件数", example = "100")
    @Builder.Default
    private int totalFiles = 0;

    @Schema(description = "成功同步的文件数量", example = "98")
    @Builder.Default
    private int successFilesNum = 0;

    @Schema(description = "同步失败的文件数量", example = "2")
    @Builder.Default
    private int failedFilesNum = 0;

    @Schema(description = "同步任务总传输大小（字节）", example = "10485760")
    @Builder.Default
    private long totalTransferredSize = 0;

    @Schema(description = "失败文件列表及对应的异常信息",
            example = "{\"/data/file1.txt\":\"文件不存在\",\"/data/file2.txt\":\"权限不足\"}")
    @Builder.Default
    private Map<String, String> failedFiles = new HashMap<>();

    @Schema(description = "跳过的文件数量（已存在且未变化）", example = "5")
    @Builder.Default
    private int skippedFilesNum = 0;
}