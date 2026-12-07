package com.szkingdom.module.dataReport.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.szkingdom.module.dataReport.dto.form.CryptoAssessmentDTO;

import java.util.List;

public final class CryptoAssessmentFormData {

    private static final List<String> DETAIL_FIELDS = List.of(
            "assessmentOrg", "assessmentResult", "assessmentDate");

    private CryptoAssessmentFormData() {
    }

    /** 移除当前评估情况不适用的明细，供保存、下载和指标转换共用。 */
    public static JsonNode normalize(JsonNode data) {
        if (data == null || !data.isArray()) {
            return data;
        }
        JsonNode normalized = data.deepCopy();
        for (JsonNode row : normalized) {
            if (row instanceof ObjectNode record
                    && !CryptoAssessmentDTO.requiresAssessmentDetails(record.path("assessmentDone").textValue())) {
                record.remove(DETAIL_FIELDS);
            }
        }
        return normalized;
    }
}
