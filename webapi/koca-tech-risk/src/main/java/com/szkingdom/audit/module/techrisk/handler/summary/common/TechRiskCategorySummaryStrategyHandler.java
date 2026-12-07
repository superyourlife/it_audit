package com.szkingdom.audit.module.techrisk.handler.summary.common;

import com.szkingdom.audit.module.techrisk.handler.summary.TechRiskSummaryStrategyHandler;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryBatchObject;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryGroupDefinition;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryGroupMembers;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryStrategyContext;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

/** 按批次对象类别生成汇总分组的通用策略。 */
@Component("techRiskCategorySummaryStrategyHandler")
public class TechRiskCategorySummaryStrategyHandler implements TechRiskSummaryStrategyHandler {

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "按对象类别";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 20;
    }

    /** {@inheritDoc} */
    @Override
    public List<TechRiskSummaryGroupDefinition> listGroups(TechRiskSummaryStrategyContext context) {
        requireContext(context);
        Map<String, String> names = new LinkedHashMap<>();
        // 以批次对象顺序建立类别索引，避免查询当前类别主档导致历史漂移。
        for (TechRiskSummaryBatchObject object : context.getBatchObjects()) {
            if (hasText(object.getCategoryCode())) {
                names.putIfAbsent(object.getCategoryCode().trim(),
                    hasText(object.getCategoryName()) ? object.getCategoryName().trim()
                        : object.getCategoryCode().trim());
            }
        }
        List<TechRiskSummaryGroupDefinition> groups = new ArrayList<>();
        names.forEach((code, name) -> groups.add(
            new TechRiskSummaryGroupDefinition(code, name, "CATEGORY")));
        return groups;
    }

    /** {@inheritDoc} */
    @Override
    public List<TechRiskSummaryGroupMembers> resolveMembers(TechRiskSummaryStrategyContext context,
        List<TechRiskSummaryGroupDefinition> groups) {
        requireContext(context);
        if (groups == null || groups.isEmpty()) {
            return Collections.emptyList();
        }
        Map<String, LinkedHashSet<String>> membersByGroup = new LinkedHashMap<>();
        for (TechRiskSummaryGroupDefinition group : groups) {
            membersByGroup.put(group.getGroupId(), new LinkedHashSet<>());
        }
        for (TechRiskSummaryBatchObject object : context.getBatchObjects()) {
            String categoryCode = object.getCategoryCode() == null ? null
                : object.getCategoryCode().trim();
            LinkedHashSet<String> members = membersByGroup.get(categoryCode);
            if (members != null) {
                members.add(object.getObjectId());
            }
        }
        List<TechRiskSummaryGroupMembers> result = new ArrayList<>();
        for (TechRiskSummaryGroupDefinition group : groups) {
            result.add(new TechRiskSummaryGroupMembers(group, membersByGroup.get(group.getGroupId())));
        }
        return result;
    }

    /** 校验执行上下文。 */
    private void requireContext(TechRiskSummaryStrategyContext context) {
        if (context == null) {
            throw new IllegalArgumentException("汇总策略执行上下文不能为空");
        }
    }

    /** 判断文本是否有非空内容。 */
    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
