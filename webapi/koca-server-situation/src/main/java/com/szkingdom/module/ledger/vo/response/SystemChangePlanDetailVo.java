package com.szkingdom.module.ledger.vo.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "重大变更计划详情")
public class SystemChangePlanDetailVo {

    @Schema(description = "父级数据ID")
    private String parentId;

    @Schema(description = "系统名称")
    private String name;

    @Schema(description = "是否为关键信息基础设施")
    private String critical;

    @Schema(description = "变更类型")
    private String type;

    @Schema(description = "变更内容")
    private String content;

    @Schema(description = "计划变更时间")
    private String period;
}
