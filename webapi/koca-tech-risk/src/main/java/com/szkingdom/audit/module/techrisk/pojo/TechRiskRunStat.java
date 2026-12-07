/*
 * <p>文件名称: TechRiskRunStat.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasure;
import lombok.Data;

import java.math.BigDecimal;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

/** 批次内单机构、单统计指标的原始统计明细。 */
@Data
public class TechRiskRunStat {
    /** 处理器判定的空值或不适用（例如非关基机构）：不计入样本，也不算失败。原因写在 errorMessage。 */
    public static final String STATUS_EMPTY = "EMPTY";
    /** 机构没有最新有效报送：与 EMPTY 一样按空值处理（整体风险情况改造决策 B5）。 */
    public static final String STATUS_NO_REPORT = "NO_REPORT";
    /** 只有这两种聚合方式需要按机构内容重算，DISTINCT_VALUES 只为它们落库，避免明细表膨胀。 */
    private static final Set<String> CONTENT_AGGREGATIONS = Set.of("UNION_DISTINCT", "DISTINCT_COUNT");
    private static final ObjectMapper JSON = new ObjectMapper();

    private String id;
    private String tenantId;
    private String batchId;
    private String runObjectId;
    private String modelMetricId;
    private String metricCode;
    private String metricName;
    private String rawValue;
    private BigDecimal numericValue;
    private BigDecimal numeratorValue;
    private BigDecimal denominatorValue;
    /** 机构内容集合：跑批时供去重聚合使用；查询时由 distinctValuesJson 还原，支持按任意范围重算。 */
    private List<String> distinctValues;
    /** distinctValues 的持久化形式（DISTINCT_VALUES 列，JSON 数组）；仅 UNION_DISTINCT / DISTINCT_COUNT 指标写入。 */
    private String distinctValuesJson;
    private String matchedFlag;
    private String resultStatus;
    private String errorMessage;
    private Timestamp gmtCreated;

    /**
     * 将处理器度量转换为可持久化的机构统计明细。
     *
     * @param tenantId 租户编号
     * @param batchId 批次编号
     * @param runObjectId 运行对象编号
     * @param metric 模型统计指标快照
     * @param measure 处理器返回度量
     * @return 统计明细
     */
    public static TechRiskRunStat from(String tenantId, String batchId, String runObjectId,
        TechRiskModelMetric metric, TechRiskStatMeasure measure) {
        // 第一步：固化批次、机构和模型指标身份。
        TechRiskRunStat detail = new TechRiskRunStat();
        detail.tenantId = tenantId; detail.batchId = batchId; detail.runObjectId = runObjectId;
        detail.modelMetricId = metric.getId(); detail.metricCode = metric.getMetricCode();
        detail.metricName = metric.getMetricName();
        // 第二步：完整保留强类型度量和失败原因，供汇总及下钻复核。
        detail.rawValue = measure.getRawValue(); detail.numericValue = measure.getNumericValue();
        detail.numeratorValue = measure.getNumeratorValue();
        detail.denominatorValue = measure.getDenominatorValue();
        detail.distinctValues = measure.getDistinctValues();
        detail.distinctValuesJson = metric.getStatAggType() != null
            && CONTENT_AGGREGATIONS.contains(metric.getStatAggType())
            ? toJson(measure.getDistinctValues()) : null;
        detail.matchedFlag = measure.getMatchedFlag() == null ? null
            : Boolean.TRUE.equals(measure.getMatchedFlag()) ? "1" : "0";
        detail.resultStatus = measure.getResultStatus(); detail.errorMessage = measure.getErrorMessage();
        return detail;
    }

    /** 判断当前机构度量是否可参与汇总。 */
    public boolean isSuccess() {
        // 只有明确成功的处理器结果才参与聚合，NO_REPORT、EMPTY 和 FAILED 均保留但不伪造零值。
        return "SUCCESS".equals(resultStatus);
    }

    /** 空值或未报送：不参与汇总，也不算失败。 */
    public boolean isEmptyValue() {
        return STATUS_EMPTY.equals(resultStatus) || STATUS_NO_REPORT.equals(resultStatus);
    }

    /** 真正的取数失败（既不是成功，也不是空值）。 */
    public boolean isFailed() {
        return !isSuccess() && !isEmptyValue();
    }

    /** 从落库的 JSON 还原内容集合；查询侧按范围重算去重指标时使用。 */
    public void restoreDistinctValues() {
        if (distinctValuesJson == null || distinctValuesJson.trim().isEmpty()) {
            return;
        }
        try {
            distinctValues = JSON.readValue(distinctValuesJson, new TypeReference<List<String>>() { });
        } catch (JsonProcessingException exception) {
            distinctValues = null;
        }
    }

    private static String toJson(List<String> values) {
        if (values == null) {
            return null;
        }
        try {
            return JSON.writeValueAsString(new ArrayList<>(values));
        } catch (JsonProcessingException exception) {
            return null;
        }
    }

    //ManualAddContentB
    //ManualAddContentE
}
