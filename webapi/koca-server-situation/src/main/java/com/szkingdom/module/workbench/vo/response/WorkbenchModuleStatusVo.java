/*
 * <p>文件名称: WorkbenchModuleStatusVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台 1.0</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.module.workbench.vo.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 工作台模块状态响应。
 */
@Data
@Schema(description = "工作台模块状态")
public class WorkbenchModuleStatusVo {

    /**
     * 模块名称。
     */
    @Schema(description = "模块名称", example = "工作台")
    private String moduleName;

    /**
     * 模块初始化状态。
     */
    @Schema(description = "模块初始化状态", example = "READY")
    private String status;
}
