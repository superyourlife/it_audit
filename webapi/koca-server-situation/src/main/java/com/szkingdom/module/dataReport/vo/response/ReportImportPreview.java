package com.szkingdom.module.dataReport.vo.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.Data;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Excel 预检响应，包含确认凭据、校验问题、最终记录数和草稿覆盖影响。 */
@Data
public class ReportImportPreview {
    private String importId;
    private String noticeId;
    private String reportVersion;
    private String message;
    private final List<Problem> errors = new ArrayList<>();
    private final List<Problem> warnings = new ArrayList<>();
    private final Map<String, Integer> recordCounts = new LinkedHashMap<>();
    private final List<Impact> impacts = new ArrayList<>();
    private final List<Problem> incompleteForms = new ArrayList<>();

    /** 预检问题或提交前补填项，上传内容可定位到工作表原行列和指标编码。 */
    public record Problem(String sheetName, Integer row, String column, String indicatorCode,
                          String type, String message) {}

    /** 导入影响。预检接口按表单汇总时，sheetName 使用表单名称。 */
    public record Impact(String categoryCode, String sheetName, String type,
                         @JsonInclude(JsonInclude.Include.NON_NULL) String record) {}

    /** 目标草稿的实际任务 ID 和版本号。 */
    public record Draft(String noticeId, String reportVersion) {}
}

