/*
 * <p>文件名称: TechRiskScope.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import com.szkingdom.audit.module.techrisk.pojo.constant.TechRiskRunScopeType;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRunScopeVo;
import lombok.Getter;
import org.springframework.util.Assert;

import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;

/** 不可变的科技风险统一运行范围规则。 */
@Getter
public class TechRiskScope {
    /** 仅允许通过受控工厂创建范围聚合。 */
    private TechRiskScope() {
    }

    private String id;
    private String tenantId;
    private String domainId;
    private String scopeType;
    private List<String> referenceIds = Collections.emptyList();
    private String createdUserNo;
    private Timestamp gmtCreated;

    /**
     * 按可信上下文创建并归一化运行范围规则。
     *
     * @param id 预分配的范围主键
     * @param tenantId 可信租户主键
     * @param domainId 可信领域主键
     * @param input 前端提交的嵌套范围
     * @param userNo 可信创建人
     * @param createdTime 可信创建时间
     * @return 不可修改的范围规则
     * @throws IllegalArgumentException 标识、范围类型或引用违反范围规则时抛出
     */
    public static TechRiskScope create(String id, String tenantId, String domainId,
        TechRiskRunScopeVo input, String userNo, Timestamp createdTime) {
        // 第一步：校验主键、领域和审计信息；跑分范围允许可信租户上下文为空。
        Assert.hasText(id, "范围主键不能为空");
        Assert.hasText(domainId, "所属领域不能为空");
        Assert.notNull(input, "对象范围不能为空");
        Assert.hasText(userNo, "创建人不能为空");
        Assert.notNull(createdTime, "创建时间不能为空");

        // 第二步：解析类型并过滤空白引用，校验范围与引用集合的对应关系。
        ScopeRule rule = resolveRule(input);

        // 第三步：固化归一化规则与可信审计快照，避免后续调用方修改输入集合。
        TechRiskScope scope = new TechRiskScope();
        scope.id = id;
        scope.tenantId = tenantId;
        scope.domainId = domainId;
        scope.scopeType = rule.type().name();
        scope.referenceIds = Collections.unmodifiableList(new ArrayList<>(rule.referenceIds()));
        scope.createdUserNo = userNo;
        scope.gmtCreated = new Timestamp(createdTime.getTime());
        return scope;
    }

    /**
     * 从持久化投影严格重建不可变范围，供MyBatis查询边界使用。
     *
     * @param id 范围主键
     * @param tenantId 可信租户主键
     * @param domainId 所属领域主键
     * @param scopeType 持久化范围类型
     * @param referenceIds 按稳定查询顺序加载的持久化引用集合
     * @param createdUserNo 创建人
     * @param gmtCreated 创建时间
     * @return 完成领域规则校验的不可变范围
     * @throws IllegalArgumentException 持久化规则不完整或尚未归一化时抛出
     */
    public static TechRiskScope rehydrate(String id, String tenantId, String domainId,
        String scopeType, List<String> referenceIds, String createdUserNo, Timestamp gmtCreated) {
        // 第一步：按持久化类型构造工厂协议，使重建和新建共享全部领域校验。
        Assert.hasText(scopeType, "对象范围类型不能为空");
        Assert.notNull(referenceIds, "持久化范围引用不能为空");
        TechRiskRunScopeVo input = new TechRiskRunScopeVo();
        input.setType(scopeType);
        if (TechRiskRunScopeType.CATEGORY.name().equals(scopeType)) {
            input.setCategoryIds(referenceIds);
        } else if (TechRiskRunScopeType.SCENE.name().equals(scopeType)) {
            input.setSceneIds(referenceIds);
        }

        // 第二步：通过受控创建工厂重建，并拒绝重复、空白等未归一化持久化内容。
        TechRiskScope scope = create(id, tenantId, domainId, input, createdUserNo, gmtCreated);
        Assert.isTrue(scope.referenceIds().equals(referenceIds), "持久化范围引用未归一化");
        return scope;
    }

    /**
     * 判断输入范围是否与当前不可变规则完全相同。
     *
     * @param input 待比较的嵌套范围
     * @return 类型和归一化引用集合一致时返回true
     * @throws IllegalArgumentException 输入范围不符合领域规则时抛出
     */
    public boolean sameRule(TechRiskRunScopeVo input) {
        // 第一步：复用创建时的归一化规则，防止比较逻辑与创建逻辑产生分叉。
        ScopeRule rule = resolveRule(input);
        // 第二步：范围身份由稳定类型和引用集合决定，前端选择顺序不产生新规则。
        return scopeType.equals(rule.type().name())
            && new LinkedHashSet<>(referenceIds).equals(new LinkedHashSet<>(rule.referenceIds()));
    }

    /**
     * 返回已归一化且保序的范围引用。
     *
     * @return 不可修改的引用集合
     */
    public List<String> referenceIds() {
        // 第一步：返回创建时已冻结的集合，避免调用方改变范围语义。
        return referenceIds;
    }

    /**
     * 返回创建时间的防御性副本。
     *
     * @return 不会改变范围内部审计时间的时间副本
     */
    public Timestamp getGmtCreated() {
        // 第一步：复制可变时间对象，保持范围审计快照不可被外部篡改。
        return new Timestamp(gmtCreated.getTime());
    }

    /**
     * 解析并校验前端范围规则。
     *
     * @param input 待归一化的嵌套范围
     * @return 已校验的类型及引用集合
     */
    private static ScopeRule resolveRule(TechRiskRunScopeVo input) {
        // 第一步：按稳定枚举解析范围类型，拒绝未定义的协议值。
        Assert.notNull(input, "对象范围不能为空");
        Assert.hasText(input.getType(), "对象范围类型不能为空");
        TechRiskRunScopeType type;
        try {
            type = TechRiskRunScopeType.valueOf(input.getType());
        } catch (IllegalArgumentException error) {
            throw new IllegalArgumentException("对象范围类型不正确", error);
        }

        // 第二步：先过滤空白值并按首次出现顺序去重，再判断是否误用了另一类引用。
        List<String> categoryIds = normalizeReferences(input.referencesFor(TechRiskRunScopeType.CATEGORY));
        List<String> sceneIds = normalizeReferences(input.referencesFor(TechRiskRunScopeType.SCENE));
        if (type == TechRiskRunScopeType.ALL) {
            Assert.isTrue(categoryIds.isEmpty() && sceneIds.isEmpty(), "全量范围不能包含分类或场景");
            return new ScopeRule(type, Collections.emptyList());
        }
        if (type == TechRiskRunScopeType.CATEGORY) {
            Assert.isTrue(sceneIds.isEmpty(), "分类范围不能包含场景");
            Assert.notEmpty(categoryIds, "分类范围不能为空");
            return new ScopeRule(type, categoryIds);
        }
        Assert.isTrue(categoryIds.isEmpty(), "场景范围不能包含分类");
        Assert.notEmpty(sceneIds, "场景范围不能为空");
        return new ScopeRule(type, sceneIds);
    }

    /**
     * 过滤空白主键并保留引用首次出现的顺序。
     *
     * @param source 待归一化的引用集合
     * @return 不含空白且已去重的引用集合
     */
    private static List<String> normalizeReferences(List<String> source) {
        // 第一步：逐项过滤空白主键，并去除输入中无意义的首尾空格。
        LinkedHashSet<String> result = new LinkedHashSet<>();
        for (String referenceId : source) {
            if (referenceId != null && !referenceId.trim().isEmpty()) {
                result.add(referenceId.trim());
            }
        }
        // 第二步：按首次出现顺序返回不可被外部修改的归一化集合。
        return Collections.unmodifiableList(new ArrayList<>(result));
    }

    /** 已归一化的范围类型与引用集合。 */
    private record ScopeRule(TechRiskRunScopeType type, List<String> referenceIds) {
    }

    //ManualAddContentB
    //ManualAddContentE
}
