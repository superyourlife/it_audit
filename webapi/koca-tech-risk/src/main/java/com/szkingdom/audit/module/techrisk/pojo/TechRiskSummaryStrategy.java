package com.szkingdom.audit.module.techrisk.pojo;

/** 汇总策略主档的不可变领域值对象。 */
public final class TechRiskSummaryStrategy {
    private final String id;
    private final String domainId;
    private final String strategyName;
    private final String handlerCode;
    private final String state;
    private final Integer sortNo;

    /** 创建并校验汇总策略主档快照。 */
    public TechRiskSummaryStrategy(String id, String domainId, String strategyName,
        String handlerCode, String state, Integer sortNo) {
        this.id = id;
        this.domainId = domainId;
        this.strategyName = requireText(strategyName, "汇总策略名称不能为空");
        this.handlerCode = requireText(handlerCode, "汇总策略Handler Bean Code不能为空");
        if (!"0".equals(state) && !"1".equals(state)) {
            throw new IllegalArgumentException("汇总策略状态只能是0或1");
        }
        if (sortNo != null && sortNo < 0) {
            throw new IllegalArgumentException("汇总策略排序号不能为负数");
        }
        this.state = state;
        this.sortNo = sortNo;
    }

    /** 创建不带持久化标识的策略值对象。 */
    public TechRiskSummaryStrategy(String strategyName, String handlerCode, String state) {
        this(null, null, strategyName, handlerCode, state, null);
    }

    /** @return 策略主键 */ public String getId() { return id; }
    /** @return 领域主键 */ public String getDomainId() { return domainId; }
    /** @return 策略名称 */ public String getStrategyName() { return strategyName; }
    /** @return Handler Bean Code */ public String getHandlerCode() { return handlerCode; }
    /** @return 状态编码 */ public String getState() { return state; }
    /** @return 展示排序号 */ public Integer getSortNo() { return sortNo; }
    /** @return 是否启用 */ public boolean isActive() { return "1".equals(state); }

    private static String requireText(String value, String message) {
        if (value == null || value.trim().isEmpty()) throw new IllegalArgumentException(message);
        return value.trim();
    }
}
