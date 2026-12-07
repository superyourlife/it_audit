/*
 * <p>文件名称: TechRiskSchedule.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskScheduleSaveVo;
import lombok.Data;
import org.springframework.util.Assert;

import java.sql.Timestamp;

/** 科技风险模型定时任务。 */
@Data
public class TechRiskSchedule {
    private String id;
    private String tenantId;
    private String modelId;
    private String scheduleName;
    private String timeStrategyId;
    private String periodType;
    private Timestamp firstRunTime;
    private Timestamp nextRunTime;
    private String scopeId;
    private String enabledFlag;
    private String createdUserNo;
    private Timestamp gmtCreated;
    private String modifiedUserNo;
    private Timestamp gmtModified;
    private Integer revision;

    /** 从强类型入参创建立即启用的定时任务。 */
    public static TechRiskSchedule create(String id, String tenantId, TechRiskScheduleSaveVo vo,
        String scopeId, String userNo) {
        // 第一步：校验任务主键和可信审计信息。
        Assert.hasText(id, "任务主键不能为空");
        //Assert.hasText(tenantId, "租户不能为空");
        Assert.hasText(scopeId, "范围主键不能为空");
        Assert.hasText(userNo, "创建人不能为空");
        // 第二步：固化任务配置；首次执行时间是生成 KOCA Cron 的锚点，NEXT_RUN_TIME 仅保留兼容，不再驱动调度。
        TechRiskSchedule schedule = new TechRiskSchedule();
        schedule.id = id; schedule.tenantId = tenantId; schedule.modelId = vo.getModelId();
        schedule.scheduleName = vo.getScheduleName(); schedule.timeStrategyId = vo.getTimeStrategyId();
        schedule.periodType = vo.getPeriodType(); schedule.firstRunTime = vo.getFirstRunTime();
        schedule.nextRunTime = vo.getFirstRunTime(); schedule.scopeId = scopeId;
        schedule.enabledFlag = "1";
        schedule.createdUserNo = userNo; schedule.gmtCreated = new Timestamp(System.currentTimeMillis());
        schedule.revision = 0;
        return schedule;
    }

    /** 应用任务编辑内容并重算执行基准。 */
    public void update(TechRiskScheduleSaveVo vo, String scopeId, String userNo) {
        // 第一步：只接受同一模型内的任务编辑，避免任务意外迁移。
        Assert.isTrue(modelId.equals(vo.getModelId()), "定时任务不允许更换模型");
        Assert.hasText(scopeId, "范围主键不能为空");
        // 第二步：更新可编辑字段并以新的首次时间重置调度。
        scheduleName = vo.getScheduleName(); timeStrategyId = vo.getTimeStrategyId();
        periodType = vo.getPeriodType(); firstRunTime = vo.getFirstRunTime();
        nextRunTime = vo.getFirstRunTime(); this.scopeId = scopeId;
        modifiedUserNo = userNo; gmtModified = new Timestamp(System.currentTimeMillis());
    }

    /** 切换任务启停状态。 */
    public void toggle(boolean enabled, String userNo) {
        // 只记录启停状态；实际触发由 KOCA 任务调度按 Cron 决定，启停时同步暂停或恢复 KOCA 任务。
        enabledFlag = enabled ? "1" : "0";
        modifiedUserNo = userNo;
        gmtModified = new Timestamp(System.currentTimeMillis());
    }
}
