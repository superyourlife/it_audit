/*
 * <p>文件名称: TechRiskTimeStrategyHandler.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.handler.time;

import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;

import java.time.LocalDateTime;

/** 全局动态时间策略处理器，不绑定或校验业务领域。 */
public interface TechRiskTimeStrategyHandler {

    /**
     * 返回客户在下拉框中看到的策略名称。
     *
     * @return 策略名称
     */
    String getDisplayName();

    /**
     * 返回下拉排序号，数字越小越靠前。
     *
     * @return 排序号
     */
    int getSortNo();

    /**
     * 以本次执行时间为基准计算时间范围。
     *
     * @param executionTime 本次执行时间
     * @return 计算后的开始和结束时间
     */
    TechRiskTimeRangeVo calculate(LocalDateTime executionTime);
}
