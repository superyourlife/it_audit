package com.szkingdom.module.fileSync.controller;

import com.szkingdom.module.fileSync.pojo.FileSyncConfig;
import com.szkingdom.module.fileSync.pojo.FileSyncResult;
import com.szkingdom.module.fileSync.pojo.FileUploadStatus;
import com.szkingdom.module.fileSync.service.FileSyncService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * 文件同步控制器
 * 提供HTTP接口触发文件同步
 */
@Slf4j
@RestController
@RequestMapping("/api/sync")
@Tag(name = "文件同步核心接口", description = "跨服务器文件同步的核心操作接口")
public class FileSyncController {

    @Autowired
    private FileSyncService fileSyncService;

    @PostMapping("/start")
    @Operation(summary = "触发文件同步任务",
            description = "根据指定的源目录和目标目录启动一次完整的文件同步任务，支持并行上传、断点续传和完整性校验")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "任务启动成功"),
            @ApiResponse(responseCode = "400", description = "参数错误"),
            @ApiResponse(responseCode = "500", description = "服务器内部错误")
    })
    public ResponseEntity<FileSyncResult> startSync(
            @RequestBody @Parameter(description = "同步任务配置参数", required = true)
            FileSyncConfig config) {
        try {
            FileSyncResult result = fileSyncService.syncFiles(config);
            return ResponseEntity.ok(result);
        } catch (Exception e) {
            log.error("文件同步失败", e);
            return ResponseEntity.status(500).body(null);
        }
    }

    @GetMapping("/status/{taskId}")
    @Operation(summary = "查询同步任务状态",
            description = "根据任务ID查询文件同步任务的执行状态和统计信息")
    public ResponseEntity<FileSyncResult> getSyncStatus(
            @PathVariable @Parameter(description = "同步任务唯一ID",
                    example = "a1b2c3d4-e5f6-7890-abcd-ef1234567890",
                    required = true)
            String taskId) throws Exception {
        FileSyncResult result = fileSyncService.getSyncStatus(taskId);
        if (result == null) {
            throw new Exception("同步任务不存在");
        }
        return ResponseEntity.ok(result);
    }


}