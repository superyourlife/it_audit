/*
 * <p>文件名称: TechRiskMetricRunError.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import lombok.Data;

/** 一次模型运行中按指标去重的可隔离错误。 */
@Data
public class TechRiskMetricRunError {
    private String metricCode;
    private String metricName;
    private String message;

    /**
     * 从模型指标和具体原因创建运行错误。
     *
     * @param metric 模型指标
     * @param message 已包含诊断上下文的错误描述
     * @return 指标运行错误
     */
    public static TechRiskMetricRunError of(TechRiskModelMetric metric, String message) {
        // 固化指标身份和完整诊断描述，供批次按模型顺序汇总。
        TechRiskMetricRunError error = new TechRiskMetricRunError();
        error.metricCode = metric.getMetricCode(); error.metricName = metric.getMetricName();
        error.message = message;
        return error;
    }

    /** 从来源指标快照创建运行错误，供取数阶段使用。 */
    public static TechRiskMetricRunError of(TechRiskMetric metric, String message) {
        TechRiskMetricRunError error = new TechRiskMetricRunError();
        error.metricCode = metric.getMetricCode();
        error.metricName = metric.getMetricName();
        error.message = message;
        return error;
    }
}
