package com.szkingdom.module.dataReport.util;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.szkingdom.module.dataReport.dto.form.LevelProtectionDTO;
import com.szkingdom.module.dataReport.dto.form.LevelProtectionSystemInfo;

import java.util.List;

/**
 * 按网络安全等级保护表单的联动条件清理不适用的字段。
 */
public final class LevelProtectionFormData {

    private static final List<String> FILING_FIELDS = List.of(
            "filingCertificateNo", "classificationDate", "assessmentReportDate");

    /** 此工具类仅提供静态方法。 */
    private LevelProtectionFormData() {
    }

    /**
     * 按覆盖情况清理未定级系统名称，并按各系统的定级级别清理不适用的备案证书编号、定级日期和测评报告日期。
     *
     * @param data 网络安全等级保护表单 JSON
     * @return 清理后的对象副本；输入为 {@code null} 或其他非对象节点时原样返回
     */
    public static JsonNode normalize(JsonNode data) {
        if (!(data instanceof ObjectNode form)) {
            return data;
        }
        ObjectNode normalized = form.deepCopy();
        if (!LevelProtectionDTO.requiresUnclassifiedSystemName(normalized.path("coversAllInformationSystems").textValue())) {
            normalized.remove("systemNameLv0");
        }
        JsonNode systems = normalized.path("levelProtectionSystems");
        if (systems.isArray()) {
            for (JsonNode row : systems) {
                if (row instanceof ObjectNode detail
                        && !LevelProtectionSystemInfo.requiresFilingDetails(detail.path("classificationLevel").textValue())) {
                    detail.remove(FILING_FIELDS);
                }
            }
        }
        return normalized;
    }
}
