package com.szkingdom.audit.module.techrisk.handler.summary.securityorg;

import com.szkingdom.audit.module.techrisk.dao.TechRiskRunDao;
import com.szkingdom.audit.module.techrisk.handler.summary.TechRiskSummaryStrategyHandler;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryBatchObject;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryGroupDefinition;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryGroupMembers;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskSummaryStrategyContext;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskRegionOrganizationVo;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;

/** 证券机构领域按证监局组织主档生成汇总分组的策略。 */
@Component("techRiskCsrcRegionSummaryStrategyHandler")
public class TechRiskCsrcRegionSummaryStrategyHandler implements TechRiskSummaryStrategyHandler {
    private final TechRiskRunDao runDao;

    /** 创建证监局汇总处理器。 */
    public TechRiskCsrcRegionSummaryStrategyHandler(TechRiskRunDao runDao) {
        this.runDao = runDao;
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        return "按证监局";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        return 40;
    }

    /** {@inheritDoc} */
    @Override
    public List<TechRiskSummaryGroupDefinition> listGroups(TechRiskSummaryStrategyContext context) {
        requireContext(context);
        LinkedHashSet<String> regionNames = new LinkedHashSet<>();
        for (TechRiskSummaryBatchObject object : context.getBatchObjects()) {
            if (hasText(object.getRegionName())) {
                regionNames.add(object.getRegionName().trim());
            }
        }
        if (regionNames.isEmpty()) {
            return Collections.emptyList();
        }
        // 一次查询证监局组织主档，并按组织编码排序后的 DAO 结果稳定消除重名。
        List<TechRiskRegionOrganizationVo> organizations = runDao.selectRegionOrganizations(
            new ArrayList<>(regionNames));
        Map<String, TechRiskRegionOrganizationVo> byName = new LinkedHashMap<>();
        if (organizations != null) {
            for (TechRiskRegionOrganizationVo organization : organizations) {
                if (organization != null && hasText(organization.getOrgCode())
                    && hasText(organization.getOrgName())) {
                    String organizationName = organization.getOrgName().trim();
                    if (byName.containsKey(organizationName)) {
                        throw new IllegalArgumentException("证监局名称对应多个组织编码: " + organizationName);
                    }
                    byName.put(organizationName, organization);
                }
            }
        }
        List<TechRiskSummaryGroupDefinition> groups = new ArrayList<>();
        for (String regionName : regionNames) {
            TechRiskRegionOrganizationVo organization = byName.get(regionName);
            if (organization != null) {
                groups.add(new TechRiskSummaryGroupDefinition(organization.getOrgCode().trim(),
                    organization.getOrgName().trim(), "CSRC_REGION"));
            } else {
                groups.add(new TechRiskSummaryGroupDefinition(regionName, regionName, "CSRC_REGION"));
            }
        }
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
        // 证监局编码和名称均来自批次对象快照，解析成员阶段不再访问机构主档。
        for (TechRiskSummaryBatchObject object : context.getBatchObjects()) {
            for (TechRiskSummaryGroupDefinition group : groups) {
                if (group.getGroupId().equals(object.getRegionCode())
                    || group.getGroupName().equals(object.getRegionName())) {
                    membersByGroup.get(group.getGroupId()).add(object.getObjectId());
                }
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
        if (runDao == null) {
            throw new IllegalStateException("运行数据访问器不能为空");
        }
    }

    /** 判断文本是否有非空内容。 */
    private boolean hasText(String value) {
        return value != null && !value.trim().isEmpty();
    }
}
