package com.szkingdom.audit.module.techrisk.pojo;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 汇总策略执行上下文；批次对象列表在构造后不可增删。 */
public final class TechRiskSummaryStrategyContext {
    private final String tenantId;
    private final String domainId;
    private final String batchId;
    private final LocalDateTime executionTime;
    private final List<TechRiskSummaryBatchObject> batchObjects;

    /**
     * 创建汇总策略执行上下文。
     *
     * @param tenantId 租户主键
     * @param domainId 领域主键
     * @param batchId 批次主键
     * @param executionTime 执行时间
     * @param batchObjects 批次对象快照
     */
    public TechRiskSummaryStrategyContext(String tenantId, String domainId, String batchId,
        LocalDateTime executionTime, List<TechRiskSummaryBatchObject> batchObjects) {
        this.tenantId = tenantId == null ? null : tenantId.trim();
        this.domainId = requireText(domainId, "领域主键不能为空");
        this.batchId = requireText(batchId, "批次主键不能为空");
        if (executionTime == null) throw new IllegalArgumentException("执行时间不能为空");
        this.executionTime = executionTime;
        this.batchObjects = Collections.unmodifiableList(new ArrayList<>(
            batchObjects == null ? Collections.emptyList() : batchObjects));
    }
    /** @return 租户主键 */ public String getTenantId() { return tenantId; }
    /** @return 领域主键 */ public String getDomainId() { return domainId; }
    /** @return 批次主键 */ public String getBatchId() { return batchId; }
    /** @return 执行时间 */ public LocalDateTime getExecutionTime() { return executionTime; }
    /** @return 不可变批次对象快照列表 */ public List<TechRiskSummaryBatchObject> getBatchObjects() { return batchObjects; }
    /** @return 不可变批次对象快照列表 */ public List<TechRiskSummaryBatchObject> getObjects() { return batchObjects; }

    private static String requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(message);
        return value.trim();
    }
}
