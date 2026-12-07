package com.szkingdom.audit.module.techrisk.handler.summary.common;

import com.szkingdom.audit.module.techrisk.handler.summary.TechRiskSummaryStrategyHandler;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryBatchObject;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryGroupDefinition;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryGroupMembers;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryStrategyContext;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

/** 按全部批次对象生成单一汇总分组的通用策略。 */
@Component("techRiskAllSummaryStrategyHandler")
public class TechRiskAllSummaryStrategyHandler implements TechRiskSummaryStrategyHandler {

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "全部对象";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 10;
    }

    /** {@inheritDoc} */
    @Override
    public List<TechRiskSummaryGroupDefinition> listGroups(TechRiskSummaryStrategyContext context) {
        requireContext(context);
        return Collections.singletonList(new TechRiskSummaryGroupDefinition("ALL", "全部对象", "ALL"));
    }

    /** {@inheritDoc} */
    @Override
    public List<TechRiskSummaryGroupMembers> resolveMembers(TechRiskSummaryStrategyContext context,
        List<TechRiskSummaryGroupDefinition> groups) {
        requireContext(context);
        if (groups == null || groups.isEmpty()) {
            return Collections.emptyList();
        }
        if (groups.size() != 1 || !"ALL".equals(groups.get(0).getGroupId())
            || !"ALL".equals(groups.get(0).getGroupType())) {
            throw new IllegalArgumentException("全部机构策略只能解析ALL分组");
        }
        // 批次对象已经是不可变快照，直接在内存提取对象主键，不访问数据库。
        List<String> objectIds = context.getBatchObjects().stream()
            .map(TechRiskSummaryBatchObject::getObjectId).collect(Collectors.toList());
        return groups.stream().map(group -> new TechRiskSummaryGroupMembers(group, objectIds))
            .collect(Collectors.toList());
    }

    /** 校验执行上下文。 */
    private void requireContext(TechRiskSummaryStrategyContext context) {
        if (context == null) {
            throw new IllegalArgumentException("汇总策略执行上下文不能为空");
        }
    }
}
