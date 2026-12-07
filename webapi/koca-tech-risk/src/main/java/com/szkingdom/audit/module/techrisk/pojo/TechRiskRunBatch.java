/*
 * <p>文件名称: TechRiskRunBatch.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import lombok.Data;
import org.springframework.util.Assert;

import java.sql.Timestamp;

/** 科技风险模型运行批次领域对象。 */
@Data
public class TechRiskRunBatch {
    private String id;
    private String tenantId;
    private String modelId;
    private String versionId;
    private String scheduleId;
    private String triggerType;
    private String timeStrategyId;
    private String scopeId;
    private String batchStatus;
    private Integer objectCount;
    private Integer completedCount;
    private Integer successCount;
    private Integer failureCount;
    private String terminateFlag;
    private String errorSummary;
    private String statisticsStatus;
    private String statisticsErrorSummary;
    private String executorNo;
    private Timestamp gmtStarted;
    private Timestamp gmtFinished;
    private Timestamp gmtCreated;
    private Integer revision;

    /** 创建待运行批次并初始化计数器。 */
    public static TechRiskRunBatch pending(String id, String tenantId, String modelId,
        String versionId, int objectCount) {
        // 第一步：校验运行批次的稳定标识与对象数量。
        Assert.hasText(id, "批次主键不能为空");
        Assert.isTrue(objectCount >= 0, "运行对象数量不能小于0");
        // 第二步：初始化等待状态及全部计数器。
        TechRiskRunBatch batch = new TechRiskRunBatch();
        batch.id = id; batch.tenantId = tenantId; batch.modelId = modelId;
        batch.versionId = versionId; batch.batchStatus = "PENDING";
        batch.objectCount = objectCount; batch.completedCount = 0;
        batch.successCount = 0; batch.failureCount = 0; batch.terminateFlag = "0";
        batch.statisticsStatus = "NONE";
        return batch;
    }

    /** 登记终止请求并推进乐观锁版本。 */
    public void requestTermination() {
        // 第一步：仅等待或运行中的批次允许请求终止。
        boolean terminable = "PENDING".equals(batchStatus) || "RUNNING".equals(batchStatus);
        Assert.isTrue(terminable, "当前批次状态不允许终止");
        // 第二步：设置终止信号并保留更新前版本供数据库乐观锁判断。
        terminateFlag = "1";
    }

}
