package com.szkingdom.module.dataReport.vo.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "科技资产底数填报模板下载参数")
public class DownloadReportTemplateQuery {

    @Schema(description = "通知 ID，直接从资产底数更新菜单进入时为空")
    private String noticeId;

    @Schema(description = "报送任务类型，直接从资产底数更新菜单进入时为空")
    private String versionType;
}
