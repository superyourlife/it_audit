package com.szkingdom.module.sync.support;

/**
 * 同步组件的装配条件。sync.enabled 默认 false，开发环境不配置时同步相关的 Bean 一个都不会创建。
 */
public final class SyncConditions {

    /** 同步打开（两边都要的组件：删除日志拦截器、状态表访问）。 */
    public static final String ENABLED = "${sync.enabled:false}";
    /** 证联网：发起拉取、推送、快照、比对、对账、附件下载。 */
    public static final String ZLW = "${sync.enabled:false} and '${sync.role:}'.trim().equalsIgnoreCase('zlw')";
    /** 互联网：只提供同步接口，另外跑 3 个月清理。 */
    public static final String INTERNET = "${sync.enabled:false} and '${sync.role:}'.trim().equalsIgnoreCase('internet')";

    private SyncConditions() {
    }
}
