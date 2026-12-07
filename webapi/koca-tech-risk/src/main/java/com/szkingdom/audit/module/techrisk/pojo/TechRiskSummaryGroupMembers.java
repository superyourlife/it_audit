package com.szkingdom.audit.module.techrisk.pojo;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;

/** 分组与批次对象成员的不可变映射，成员 ID 去重且保持输入顺序。 */
public final class TechRiskSummaryGroupMembers {
    private final TechRiskSummaryGroupDefinition group;
    private final List<String> objectIds;

    /** 创建分组成员映射并按输入顺序去重对象 ID。 */
    public TechRiskSummaryGroupMembers(TechRiskSummaryGroupDefinition group,
        Collection<String> objectIds) {
        if (group == null) throw new IllegalArgumentException("汇总分组不能为空");
        this.group = group;
        LinkedHashSet<String> unique = new LinkedHashSet<>();
        if (objectIds != null) {
            for (String objectId : objectIds) {
                if (objectId != null && !objectId.trim().isEmpty()) unique.add(objectId.trim());
            }
        }
        this.objectIds = Collections.unmodifiableList(new ArrayList<>(unique));
    }

    /** @return 分组定义 */ public TechRiskSummaryGroupDefinition getGroup() { return group; }
    /** @return 分组 ID */ public String getGroupId() { return group.getGroupId(); }
    /** @return 去重后的不可变对象 ID 列表 */ public List<String> getObjectIds() { return objectIds; }
}
