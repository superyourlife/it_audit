package com.szkingdom.module.dataReport.vo.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
@Schema(description = "指标表单数据下载参数")
public class DownloadFormDataQuery {



    @Schema(description = "通知id：为空下载实时表单，LAST 下载全部可导出表单的最新数据，其他值下载通知选中的表单")
    private String noticeId;


    @Schema(description = "版本号，有就传")
    private String version;

    @NotBlank(message = "查询类型不能为空")
    @Schema(requiredMode = Schema.RequiredMode.REQUIRED,
    description = "save-编辑填报页面，select-查询详情页面"
    )
    private String queryType;


    @Schema(description = "机构代码，监管端查看的时候需要传")
    private String orgCode;

    @Schema(description = "报送年份，格式 yyyy，非必填")
    private String year;
}
