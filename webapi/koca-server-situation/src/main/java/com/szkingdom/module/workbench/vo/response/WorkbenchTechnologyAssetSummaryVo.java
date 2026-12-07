/*
 * <p>文件名称: WorkbenchTechnologyAssetSummaryVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台 1.0</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.module.workbench.vo.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

/**
 * 行业科技资产底数概览响应。
 */
@Data
@Schema(description = "行业科技资产底数概览")
public class WorkbenchTechnologyAssetSummaryVo {

    /**
     * 机构档案总数。
     */
    @Schema(description = "机构档案总数", example = "1586")
    private Long orgArchiveCount;

    /**
     * 关基机构总数。
     */
    @Schema(description = "关基机构总数", example = "258")
    private Long criticalOrgCount;

    /**
     * 信息科技人员总数，单位为人数。
     */
    @Schema(description = "信息科技人员总数，单位为人数", example = "32000")
    private Long itPersonnelCount;

    /**
     * 年度信息技术投入，单位为万元。
     */
    @Schema(description = "年度信息技术投入，单位为万元", example = "3268000")
    private BigDecimal annualItInvestmentAmount;

    /**
     * 重要信息系统数量。
     */
    @Schema(description = "重要信息系统数量", example = "3215")
    private Long importantSystemCount;

    /**
     * 机房数量。
     */
    @Schema(description = "机房数量", example = "258")
    private Long dataCenterCount;

    /**
     * 人工智能模型数量。
     */
    @Schema(description = "人工智能模型数量", example = "258")
    private Long aiModelCount;

    /**
     * APP数量，iOS、Android等平台按应用合并。
     */
    @Schema(description = "APP数量，iOS、Android等平台按应用合并", example = "258")
    private Long appCount;
}
