package com.szkingdom.module.dataReport.vo.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "指标表单数据查询参数")
public class FormDataQuery {

    @Schema(description = "可选报送年度，用于台账查看所选年度已审核数据")
    private String year;

    @NotBlank(message = "请选择要查询的表单")
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED,description = "表单代码")
    private String categoryCode;

    @Schema(description = "通知id，有就传")
    private String noticeId;


    @Schema(description = "版本号，有就传")
    private String version;

    @NotBlank(message = "查询类型不能为空")
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED,
    description = "save-填报时候的回显数据查询，select-直接查询数据"
    )
    private String queryType;


    @Schema(description = "机构代码，监管端查看的时候需要传")
    private String orgCode;
}
