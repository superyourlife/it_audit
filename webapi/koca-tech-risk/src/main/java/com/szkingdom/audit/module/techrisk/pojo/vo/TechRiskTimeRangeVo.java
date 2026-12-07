/*
 * <p>文件名称: TechRiskTimeRangeVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

/** 科技风险指标取数使用的时间结果。 */
@Data
@ApiModel("科技风险动态时间策略计算结果")
public class TechRiskTimeRangeVo {

    @ApiModelProperty("开始时间，格式为yyyy-MM-dd HH:mm:ss")
    private String startTime;

    @ApiModelProperty("结束时间，格式为yyyy-MM-dd HH:mm:ss")
    private String endTime;

    @ApiModelProperty("固定时间点；固定年份策略直接作为查询条件使用")
    private String timePoint;

    @ApiModelProperty("年报指标取数年度；普通时间范围策略可为空")
    private String annualReportYear;

    @ApiModelProperty("实时指标取数年度；普通时间范围策略可为空")
    private String realtimeReportYear;

    @ApiModelProperty("报送时间模式：LATEST表示按各机构最新 KV 年度取数")
    private String reportTimeMode;

    /** 仅供固定时间点和年报实时策略构造无范围结果。 */
    private TechRiskTimeRangeVo() {
    }

    /**
     * 构建普通开始结束时间范围。
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     */
    public TechRiskTimeRangeVo(String startTime, String endTime) {
        this.startTime = startTime;
        this.endTime = endTime;
    }

    /**
     * 构建固定时间点结果。
     *
     * @param timePoint 固定时间点
     * @return 仅包含固定时间点的结果
     */
    public static TechRiskTimeRangeVo fixedPoint(String timePoint) {
        // 固定值由指标处理器直接作为查询条件使用，不参与年报实时策略的年度分流。
        TechRiskTimeRangeVo result = new TechRiskTimeRangeVo();
        result.setTimePoint(timePoint);
        return result;
    }

    /**
     * 构建年报和实时指标使用不同年份的结果。
     *
     * @param annualReportYear 年报指标取数年度
     * @param realtimeReportYear 实时指标取数年度
     * @return 两类指标分别使用的报送年度结果
     */
    public static TechRiskTimeRangeVo reportYears(String annualReportYear,
        String realtimeReportYear) {
        // 年报和实时年度是独立查询条件，不写入普通时间范围字段。
        TechRiskTimeRangeVo result = new TechRiskTimeRangeVo();
        result.setAnnualReportYear(annualReportYear);
        result.setRealtimeReportYear(realtimeReportYear);
        return result;
    }

    /**
     * 构建按机构最新 KV 年度取数的结果。
     *
     * @return 最新有效报送模式结果
     */
    public static TechRiskTimeRangeVo latestReport() {
        TechRiskTimeRangeVo result = new TechRiskTimeRangeVo();
        result.setReportTimeMode("LATEST");
        return result;
    }

    /**
     * 判断是否按各机构最新 KV 年度取数。
     *
     * @return true表示使用机构级最新报送年度
     */
    public boolean isLatestReport() {
        return "LATEST".equalsIgnoreCase(reportTimeMode);
    }
}
