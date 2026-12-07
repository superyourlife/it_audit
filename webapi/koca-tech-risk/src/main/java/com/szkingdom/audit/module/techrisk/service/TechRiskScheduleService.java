/*
 * <p>文件名称: TechRiskScheduleService.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskScheduleFireVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskScheduleModifyVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskScheduleQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskScheduleSaveVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskScheduleToggleVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskScheduleVo;

import java.util.List;
/** 科技风险定时任务服务；触发时机由 KOCA 任务调度管理。 */
public interface TechRiskScheduleService {
    /** 查询任务。 @param vo 条件 @return 任务列表 */ List<TechRiskScheduleVo> query(TechRiskScheduleQueryVo vo);
    /** 新增任务。 @param vo 参数 @return 主键 */ String add(TechRiskScheduleSaveVo vo);
    /** 修改任务。 @param vo 参数 */ void modify(TechRiskScheduleModifyVo vo);
    /** 启停任务。 @param vo 参数 */ void toggle(TechRiskScheduleToggleVo vo);
    /**
     * KOCA 定时任务到点回调，提交一次跑分批次。
     *
     * @param vo 回调参数（任务主键、租户、签名）
     * @return 写入 KOCA 调度流水的执行说明
     */
    String fire(TechRiskScheduleFireVo vo);
    /**
     * 将当前租户全部定时任务补登记到 KOCA 任务调度。
     *
     * @return 同步结果汇总
     */
    String syncJobs();
}
