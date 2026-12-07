package com.szkingdom.module.dataReport.vo.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "指标数据查询参数")
public class DataQuery {

    @NotBlank(message = "报送年度不能为空")
    @Schema(
            description = "报送年度",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String year;

    @NotBlank(message = "请选择要查询的一级分类")
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
    private String categoryCode;

    @NotBlank(message = "查询类型不能为空")
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED,
    description = "save-填报时候的回显数据查询，select-直接查询数据"
    )
    private String queryType;

    @Schema(description = "机构代码，监管端查看的时候需要传")
    private String orgCode;
}