/*
 * <p>文件名称: TechRiskMetricResultType.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import java.util.Set;

/** 机构风险详情页的指标结果类型，决定详情页使用哪一种结果条展示。 */
public final class TechRiskMetricResultType {
    /** 数值型：单机构显示百分位，多机构显示五数分布。 */
    public static final String NUMBER = "NUMBER";
    /** 是否型：单机构显示本机构值，多机构显示是/否占比。 */
    public static final String BOOLEAN = "BOOLEAN";
    /** 枚举型：原始值为按字典顺序的计数JSON，多机构按字典值累加。 */
    public static final String ENUM = "ENUM";
    /** 数值分档型：单机构显示百分位，多机构按当前范围四分位分档（日志留存类）。 */
    public static final String NUMBER_BINNED = "NUMBER_BINNED";

    private static final Set<String> ALL = Set.of(NUMBER, BOOLEAN, ENUM, NUMBER_BINNED);

    private TechRiskMetricResultType() {
    }

    /** 判断结果类型是否合法；null表示未配置，视为合法。 */
    public static boolean isValid(String resultType) {
        return resultType == null || ALL.contains(resultType);
    }

    /**
     * 解析有效结果类型。
     *
     * @param resultType 已配置的结果类型
     * @param dataType 指标数据类型
     * @return 已配置值；未配置时NUMBER、BOOLEAN按数据类型推断，STRING返回null（需显式配置）
     */
    public static String resolve(String resultType, String dataType) {
        if (resultType != null && !resultType.trim().isEmpty()) {
            return resultType;
        }
        if ("BOOLEAN".equals(dataType)) {
            return BOOLEAN;
        }
        return "NUMBER".equals(dataType) ? NUMBER : null;
    }
}
