package com.szkingdom.module.operationStatistics.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "操作埋点统计查询，包含起止月份")
public class OperationStatisticsQuery {
    @Schema(description = "开始月份，yyyy-MM", example = "2026-01", requiredMode = Schema.RequiredMode.REQUIRED)
    private String startTime;
    @Schema(description = "结束月份，yyyy-MM", example = "2026-03", requiredMode = Schema.RequiredMode.REQUIRED)
    private String endTime;
    @Schema(description = "机构ID，对应机构表org_code；为空时按当前登录用户角色确定范围")
    private String orgId;
}
