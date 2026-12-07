/*
 * <p>文件名称: TechRiskRunBatchDetailVo.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.List;
/** 批次结果详情。 */
@Data @EqualsAndHashCode(callSuper=true) public class TechRiskRunBatchDetailVo extends TechRiskRunBatchVo {
    private BigDecimal averageScore; private BigDecimal maxScore; private BigDecimal minScore; private Integer vetoCount;
    private String timeStrategyId;
    private String ratingStandardId;
    private Timestamp gmtStarted;
    private Timestamp gmtFinished;
    private String scopeId;
    private TechRiskScopeVo scope;
    private Long durationSeconds;
    private List<TechRiskRatingDistributionVo> ratingDistribution;
    private List<com.szkingdom.audit.module.techrisk.pojo.TechRiskRatingSegment> ratingSegments;
    private List<TechRiskRunObjectVo> objects;

    /**
     * 按数据库时间快照计算运行时长，避免依赖具体数据库的时间差函数。
     *
     * @param now 当前时间，用于仍在运行批次
     */
    public void resolveDuration(Timestamp now) {
        if (gmtStarted == null) {
            durationSeconds = null;
            return;
        }
        Timestamp end = gmtFinished == null ? now : gmtFinished;
        durationSeconds = end == null ? null : Math.max(0L, (end.getTime() - gmtStarted.getTime()) / 1000L);
    }
}
