/*
 * <p>文件名称: TechRiskScopeItem.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import lombok.Getter;
import org.springframework.util.Assert;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

/** 不可变运行范围的分类或场景引用项。 */
@Getter
public class TechRiskScopeItem {
    /** 仅允许通过范围项工厂创建明细。 */
    private TechRiskScopeItem() {
    }

    private String id;
    private String scopeId;
    private String referenceId;
    private Timestamp gmtCreated;

    /**
     * 使用预分配主键为范围中的每个归一化引用创建持久化项。
     *
     * @param scope 已创建的不可变范围
     * @param itemIds 按引用顺序预分配的范围项主键
     * @return 与范围引用一一对应的范围项集合
     * @throws IllegalArgumentException 范围或预分配主键不完整时抛出
     */
    public static List<TechRiskScopeItem> createAll(TechRiskScope scope, List<String> itemIds) {
        // 第一步：确认预分配主键数量与范围的归一化引用数量严格一致。
        Assert.notNull(scope, "范围不能为空");
        Assert.notNull(itemIds, "范围项主键不能为空");
        Assert.isTrue(itemIds.size() == scope.getReferenceIds().size(), "范围项主键数量与引用数量不一致");

        // 第二步：去除主键首尾空白并在创建前拒绝重复主键，避免批量入库才暴露冲突。
        LinkedHashSet<String> uniqueItemIds = new LinkedHashSet<>();
        List<String> normalizedItemIds = new ArrayList<>(itemIds.size());
        for (String rawItemId : itemIds) {
            Assert.hasText(rawItemId, "范围项主键不能为空");
            String itemId = rawItemId.trim();
            Assert.isTrue(uniqueItemIds.add(itemId), "范围项主键不能重复");
            normalizedItemIds.add(itemId);
        }

        // 第三步：按范围中已固化的引用构建四列明细，类型和归属只由主表维护。
        List<TechRiskScopeItem> items = new ArrayList<>();
        for (int index = 0; index < scope.getReferenceIds().size(); index++) {
            String itemId = normalizedItemIds.get(index);
            TechRiskScopeItem item = new TechRiskScopeItem();
            item.id = itemId;
            item.scopeId = scope.getId();
            item.referenceId = scope.getReferenceIds().get(index);
            item.gmtCreated = new Timestamp(scope.getGmtCreated().getTime());
            items.add(item);
        }
        // 第四步：返回新集合，调用方无法改变范围实体中的原始引用规则。
        return items;
    }

    /**
     * 返回创建时间的防御性副本。
     *
     * @return 不会改变范围项内部审计时间的时间副本
     */
    public Timestamp getGmtCreated() {
        // 第一步：复制可变时间对象，保持范围项审计快照不可被外部篡改。
        return new Timestamp(gmtCreated.getTime());
    }

    //ManualAddContentB
    //ManualAddContentE
}
