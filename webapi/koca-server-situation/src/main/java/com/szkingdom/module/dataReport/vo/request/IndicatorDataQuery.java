package com.szkingdom.module.dataReport.vo.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "指定指标数据查询参数")
public class IndicatorDataQuery {

    @NotBlank(message = "报送年度不能为空")
    @Schema(
            description = "报送年度",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String year;

    @NotBlank(message = "查询类型不能为空")
    @Schema(
            description = "查询类型，ZJF-主机房名称、TCZB-同城灾备机房名称、DYZB-异地灾备机房；SYSTEM-重要信息系统名称",
            requiredMode = Schema.RequiredMode.REQUIRED
    )
    private String queryType;



    @Schema(description = "机构代码，后端处理")
    private String orgCode;
}