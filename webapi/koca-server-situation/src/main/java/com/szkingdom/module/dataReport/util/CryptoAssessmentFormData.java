package com.szkingdom.module.dataReport.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.szkingdom.module.dataReport.dto.form.CryptoAssessmentDTO;

import java.util.List;

/**
 * 统一清理商用密码应用安全评估表单中不适用的明细，供保存、下载和指标转换共用。
 */
public final class CryptoAssessmentFormData {

    private static final List<String> DETAIL_FIELDS = List.of(
            "assessmentOrg", "assessmentResult", "assessmentDate");

    /** 此工具类仅提供静态方法。 */
    private CryptoAssessmentFormData() {
    }

    /**
     * 按每行的评估情况移除不适用的评估机构、结果和时间。
     *
     * @param data 表单 JSON，评估记录以数组形式提供
     * @return 清理后的数组副本；输入为 {@code null} 或其他节点类型时原样返回
     */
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
