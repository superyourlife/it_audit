/*
 * <p>文件名称: TechRiskRunBatchExecutor.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service;
/** 事务提交后执行模型批次的扩展边界。 */
public interface TechRiskRunBatchExecutor {
    /** 异步启动已持久化批次。 @param batchId 批次主键 */
    void executeAsync(String batchId);
}
