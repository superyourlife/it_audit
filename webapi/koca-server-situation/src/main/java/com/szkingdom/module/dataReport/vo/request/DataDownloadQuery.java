package com.szkingdom.module.dataReport.vo.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "指标数据下载参数")
public class DataDownloadQuery {

    @NotBlank(message = "报送年度不能为空")
    @Schema(
            description = "报送年度",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String year;

    @NotBlank(message = "请选择要下载的一级分类")
    @Schema(
            description = "一级分类代码",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String categoryCode;
}
