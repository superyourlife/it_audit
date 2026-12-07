/*
 * <p>文件名称: TechRiskRunBatchState.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.constant;

/** 科技风险模型运行批次状态。 */
public enum TechRiskRunBatchState {
    PENDING,
    RUNNING,
    SUCCESS,
    PARTIAL_SUCCESS,
    FAILED,
    TERMINATING,
    TERMINATED
}
