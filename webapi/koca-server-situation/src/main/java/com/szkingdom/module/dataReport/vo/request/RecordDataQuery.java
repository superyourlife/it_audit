package com.szkingdom.module.dataReport.vo.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "指定指标数据查询")
public class RecordDataQuery {

    @Schema(description = "通知id")
    private String noticeId;

    @Schema(description = "当前表单代码", requiredMode = Schema.RequiredMode.REQUIRED)
    @NotBlank(message = "当前表单代码不能为空")
    private String categoryCode;


    @NotBlank(message = "查询类型不能为空")
    @Schema(
            description = "查询类型，ZJF-主机房名称、TCZB-同城灾备机房名称、DYZB-异地灾备机房；LEVEL3-等保三级系统名称；CLOUD-云平台名称；CERNO-等级保护备案证书编号",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String queryType;


    @Schema(description = "机构代码，后端处理")
    private String orgCode;
}