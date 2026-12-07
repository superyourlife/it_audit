/*
 * <p>文件名称: WorkbenchConstants.java</p>
 * <p>项目描述: KOCA 金证云原生平台 1.0</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.module.workbench.constant;

/**
 * 工作台模块常量。
 */
public final class WorkbenchConstants {

    /**
     * 工作台模块接口统一前缀。
     */
    public static final String API_PREFIX = "/api/workbench";

    /**
     * 工作台模块名称。
     */
    public static final String MODULE_NAME = "工作台";

    /**
     * 模块初始化完成状态。
     */
    public static final String STATUS_READY = "READY";

    /**
     * 禁止实例化常量类。
     */
    private WorkbenchConstants() {
        // 常量类只提供静态定义。
    }
}
