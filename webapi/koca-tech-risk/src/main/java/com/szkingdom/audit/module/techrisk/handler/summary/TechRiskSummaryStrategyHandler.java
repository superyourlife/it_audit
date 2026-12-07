package com.szkingdom.audit.module.techrisk.handler.summary;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryGroupDefinition;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryGroupMembers;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryStrategyContext;

import java.util.List;

/** 汇总策略处理器契约，仅负责发现分组及解析批次对象成员，不执行统计聚合或数据库写入。 */
public interface TechRiskSummaryStrategyHandler {
    /** 返回展示名称。 */
    String getDisplayName();
    /** 返回展示排序号，数字越小越靠前。 */
    int getSortNo();
    /** 批量发现当前领域有效的汇总分组。 */
    List<TechRiskSummaryGroupDefinition> listGroups(TechRiskSummaryStrategyContext context);
    /** 批量解析分组成员；实现应保持批量访问，禁止按分组循环查库。 */
    List<TechRiskSummaryGroupMembers> resolveMembers(TechRiskSummaryStrategyContext context,
        List<TechRiskSummaryGroupDefinition> groups);
}
