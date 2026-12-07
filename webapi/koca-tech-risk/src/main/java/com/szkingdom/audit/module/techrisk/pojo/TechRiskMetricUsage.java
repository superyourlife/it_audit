/*
 * <p>文件名称: TechRiskMetricUsage.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

/** 科技风险指标用途。评分和统计是互斥的单一用途。 */
public final class TechRiskMetricUsage {

    public static final int SCORE = 1;
    public static final int STAT = 2;

    private TechRiskMetricUsage() {
        // 工具类不允许实例化。
    }

    /** 判断用途是否为唯一合法用途。 */
    public static boolean isSingleUsage(Integer usage) {
        return usage != null && (usage == SCORE || usage == STAT);
    }

    /**
     * 判断指标是否参与评分。
     *
     * @param usage 指标用途
     * @return true表示参与评分
     */
    public static boolean supportsScore(int usage) {
        return usage == SCORE;
    }

    /**
     * 判断指标是否参与统计。
     *
     * @param usage 指标用途
     * @return true表示参与统计
     */
    public static boolean supportsStat(int usage) {
        return usage == STAT;
    }

    /**
     * 获取指标用途展示名称。
     *
     * @param usage 指标用途
     * @return 指标用途展示名称
     */
    public static String displayName(int usage) {
        if (supportsScore(usage)) return "参与评分";
        if (supportsStat(usage)) return "参与统计";
        return "用途不合法";
    }
}
