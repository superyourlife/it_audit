package com.szkingdom.module.fileSync.pojo;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 文件同步配置参数
 * 存储单次同步任务的源目录、目标目录及同步选项
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "文件同步任务配置参数")
public class FileSyncConfig {

    @Schema(description = "服务器通信协议", defaultValue = "http", allowableValues = {"http", "https"})
    private String protocol = "http";

    @Schema(description = "源服务器IP地址（不填则同步本地文件）",
            example = "192.168.0.138")
    private String sourceServerIp;

    @Schema(description = "源服务器端口号",
            example = "8098",
            defaultValue = "8098")
    private Integer sourceServerPort = 8098;

    @NotBlank(message = "源文件夹路径不能为空")
    @Schema(description = "源文件夹绝对路径",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String sourceDir;

    @NotBlank(message = "目标文件夹路径不能为空")
    @Schema(description = "目标文件夹绝对路径",
            requiredMode = Schema.RequiredMode.REQUIRED)
    private String targetDir;

    @Schema(description = "是否同步删除目标端不存在的文件",
            example = "false",
            defaultValue = "false")
    private boolean syncDelete = false;

    @Schema(description = "是否校验同步后文件完整性",
            example = "true",
            defaultValue = "true")
    private boolean verifyIntegrity = true;
}