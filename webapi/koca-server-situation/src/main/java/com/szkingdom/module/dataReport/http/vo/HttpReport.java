package com.szkingdom.module.dataReport.http.vo;

import com.fasterxml.jackson.databind.JsonNode;

import java.util.List;

/** HTTP 报送协议。机构、审核状态和任务归属均由服务端解析。 */
public final class HttpReport {
    private HttpReport() {}

    public record Mobile(String mobileTel) {}
    public record DictionaryQuery(String mobileTel, String categoryCode) {}
    public record Download(String mobileTel, String noticeId, String version) {}
    public record Save(String mobileTel, String noticeId, String versionType,
                       String title, String reportYear, List<Form> forms) {}
    public record Form(String categoryCode, JsonNode data) {}

    public record Option(String categoryCode, String categoryName, String indicatorName, String itemName,
                         String fieldPath, String indicatorCode, String dictCode, String parentItemName) {}
    public record Reportable(String noticeId, String versionType, String title, String selectedForm,
                             String selectedFormName, List<String> reportableFormCodes) {}
    public record Downloadable(String noticeId, String versionType, String title, String version) {}
    public record Draft(String noticeId, String versionType, String version, String auditStatus, boolean changed) {}
    public record Problem(String categoryCode, String categoryName, String fieldPath, String indicatorCode,
                          String type, String message) {}
    public record Problems(List<Problem> errors) {}
}
