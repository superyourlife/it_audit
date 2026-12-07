package com.szkingdom.audit.module.techrisk.pojo;

import com.szkingdom.audit.module.techrisk.handler.stat.TechRiskStatMeasure;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** 一次模型运行统一准备的评分值、错误与统计度量。 */
public class TechRiskMetricAcquisition {
    private final Map<String, String> values = new LinkedHashMap<>();
    private final Map<String, String> singleValues = new LinkedHashMap<>();
    private final Map<String, String> descriptions = new LinkedHashMap<>();
    private final Map<String, List<String>> rawValues = new LinkedHashMap<>();
    private final Map<String, TechRiskMetricRunError> metricErrors = new LinkedHashMap<>();
    private final Map<String, TechRiskMetricRunError> objectMetricErrors = new LinkedHashMap<>();
    private final List<TechRiskStatMeasure> statisticMeasures = new ArrayList<>();
    private List<TechRiskModelMetric> statisticMetrics = new ArrayList<>();

    public void putValue(String objectId, String metricCode, String value, String description) {
        putValue(objectId, metricCode, value, description, null);
    }

    public void putValue(String objectId, String metricCode, String value, String description,
        List<String> details) {
        values.put(key(objectId, metricCode), value);
        if (description != null && !description.trim().isEmpty()) {
            descriptions.put(key(objectId, metricCode), description);
        }
        if (details != null && !details.isEmpty()) {
            rawValues.put(key(objectId, metricCode), new ArrayList<>(details));
        }
    }

    public String getValue(String objectId, String metricCode) {
        return values.get(key(objectId, metricCode));
    }

    public void putSingleValue(String objectId, String metricCode, String value) {
        if (value != null) {
            singleValues.put(key(objectId, metricCode), value);
        }
    }

    public String getSingleValue(String objectId, String metricCode) {
        return singleValues.get(key(objectId, metricCode));
    }

    public String getDescription(String objectId, String metricCode) {
        return descriptions.get(key(objectId, metricCode));
    }

    public List<String> getRawValues(String objectId, String metricCode) {
        List<String> details = rawValues.get(key(objectId, metricCode));
        return details == null ? null : new ArrayList<>(details);
    }

    public void addMetricError(TechRiskMetricRunError error) {
        if (error != null) { metricErrors.putIfAbsent(normalize(error.getMetricCode()), error); }
    }

    public TechRiskMetricRunError getMetricError(String metricCode) {
        return metricErrors.get(normalize(metricCode));
    }

    public List<TechRiskMetricRunError> getMetricErrors() {
        return new ArrayList<>(metricErrors.values());
    }

    public void addObjectMetricError(String objectId, String metricCode,
        TechRiskMetricRunError error) {
        if (error != null) { objectMetricErrors.put(key(objectId, metricCode), error); }
    }

    public TechRiskMetricRunError getObjectMetricError(String objectId, String metricCode) {
        return objectMetricErrors.get(key(objectId, metricCode));
    }

    public List<TechRiskStatMeasure> getStatisticMeasures() {
        return new ArrayList<>(statisticMeasures);
    }

    public List<TechRiskModelMetric> getStatisticMetrics() {
        return new ArrayList<>(statisticMetrics);
    }

    public void setStatisticMetrics(List<TechRiskModelMetric> metrics) {
        statisticMetrics = metrics == null ? new ArrayList<>() : new ArrayList<>(metrics);
    }

    public TechRiskStatMeasure getStatisticMeasure(String objectId, String metricCode) {
        for (int index = statisticMeasures.size() - 1; index >= 0; index--) {
            TechRiskStatMeasure measure = statisticMeasures.get(index);
            if (String.valueOf(objectId).equals(String.valueOf(measure.getObjectId()))
                && normalize(metricCode).equals(normalize(measure.getMetricCode()))) {
                return measure;
            }
        }
        return null;
    }

    public void addStatisticMeasures(List<TechRiskStatMeasure> measures) {
        if (measures != null) { statisticMeasures.addAll(measures); }
    }

    private String key(String objectId, String metricCode) {
        return String.valueOf(objectId) + '\u0000' + normalize(metricCode);
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim().toUpperCase(Locale.ROOT);
    }
}
