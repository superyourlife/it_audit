package com.szkingdom.module.ledger.vo.request;

import com.szkingdom.koca.core.protocol.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "信息安全事件分页查询")
public class SecurityEventPageRequest extends PageParam {

    @Schema(description = "机构代码")
    private String orgCode;

    @Schema(description = "机构名称或机构代码")
    private String orgNameOrCode;

    @Schema(description = "机构类型")
    private String orgType;

    @Schema(description = "所属证监局")
    private String csrcRegionName;

    @Schema(description = "事件类型")
    private String eventType;

    @Schema(description = "事件级别")
    private String eventLevel;

    @Schema(description = "是否涉及人工智能大模型相关系统，Y/N/是/否")
    private String aiModelRelated;

    @Schema(description = "是否因变更引起，Y/N/是/否")
    private String changeRelated;

    @Schema(description = "事件发生开始时间")
    private String occurredStart;

    @Schema(description = "事件发生结束时间")
    private String occurredEnd;

    @Schema(description = "关键词")
    private String keyword;

    @Schema(hidden = true)
    private LocalDateTime occurredStartTime;

    @Schema(hidden = true)
    private LocalDateTime occurredEndTime;
}
