package com.szkingdom.module.warnNotice.dto;

import com.szkingdom.koca.core.protocol.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

@Data
@Schema(description = "机构反馈详情对象")
public class WarnNoticeReceiptQueryDto extends PageParam {

    @Schema(description = "通报ID",requiredMode = Schema.RequiredMode.REQUIRED)
    private String noticeId;
    @Schema(description = "机构名称（包含匹配）")
    private String orgName;
    @Schema(description = "阅读状态")
    private String readStatus;
    @Schema(description = "反馈状态")
    private String feedbackStatus;
    @Schema(description = "机构类型")
    private String orgType;
    @Schema(description = "是否为转发机构")
    private String isForWard;
    @com.fasterxml.jackson.annotation.JsonIgnore
    private boolean regulator;
}
