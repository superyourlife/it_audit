package com.szkingdom.audit.module.techrisk.pojo;

import java.util.Objects;

/** 汇总策略在一次批次中发现的分组定义；身份由分组类型和 ID 决定。 */
public final class TechRiskSummaryGroupDefinition {
    private final String groupId;
    private final String groupName;
    private final String groupType;

    /** 创建并校验汇总分组定义。 */
    public TechRiskSummaryGroupDefinition(String groupId, String groupName, String groupType) {
        this.groupId = requireText(groupId, "汇总分组ID不能为空");
        this.groupName = requireText(groupName, "汇总分组名称不能为空");
        this.groupType = requireText(groupType, "汇总分组类型不能为空");
    }

    /** @return 分组 ID */ public String getGroupId() { return groupId; }
    /** @return 分组名称 */ public String getGroupName() { return groupName; }
    /** @return 分组类型 */ public String getGroupType() { return groupType; }

    /** 仅按类型和 ID 判断分组身份，名称变化不影响身份。 */
    @Override public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof TechRiskSummaryGroupDefinition that)) return false;
        return groupId.equals(that.groupId) && groupType.equals(that.groupType);
    }
    /** @return 与分组身份一致的哈希值 */
    @Override public int hashCode() { return Objects.hash(groupId, groupType); }
    /** @return 分组身份文本 */
    @Override public String toString() { return groupType + ":" + groupId; }

    private static String requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(message);
        return value.trim();
    }
}
