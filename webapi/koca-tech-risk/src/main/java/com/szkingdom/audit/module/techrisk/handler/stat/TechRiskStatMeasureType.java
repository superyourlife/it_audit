/*
 * <p>文件名称: TechRiskStatMeasureType.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.handler.stat;

/** 统计处理器返回的机构级度量类型。 */
public enum TechRiskStatMeasureType {
    /** 可累加数值。 */
    NUMBER,
    /** 是否满足统计条件。 */
    MATCH,
    /** 需要分别汇总分子和分母的比例。 */
    RATIO,
    /** 同时提供机构平均值、底层总和和有效数量的平均度量。 */
    AVERAGE,
    /**
     * 机构内已去重的内容集合（distinctValues），numericValue 为机构内去重数量。
     *
     * <p>只能用 UNION_DISTINCT 聚合：汇总范围内各机构的集合先合并再去重，
     * 同一内容出现在多家机构只算一次（如“行业重要信息系统开发商数量”）。</p>
     */
    DISTINCT_SET
}
