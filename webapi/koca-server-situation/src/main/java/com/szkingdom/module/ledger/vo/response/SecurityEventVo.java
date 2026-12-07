package com.szkingdom.module.ledger.vo.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Schema(description = "信息安全事件台账响应")
public class SecurityEventVo {

    @Schema(description = "主键")
    private String id;

    @Schema(description = "事件记录编号")
    private String eventNo;

    @Schema(description = "机构代码")
    private String orgCode;

    @Schema(description = "机构名称")
    private String orgName;

    @Schema(description = "机构类型")
    private String orgType;

    @Schema(description = "机构类型名称")
    private String orgTypeName;

    @Schema(description = "所属证监局")
    private String csrcRegionName;

    @Schema(description = "事件类型字典项")
    private String eventType;

    @Schema(description = "事件类型名称")
    private String eventTypeName;

    @Schema(description = "是否涉及人工智能大模型相关系统，Y/N")
    private String aiModelRelated;

    @Schema(description = "是否涉及人工智能大模型相关系统文本")
    private String aiModelRelatedName;

    @Schema(description = "是否因变更引起，Y/N")
    private String changeRelated;

    @Schema(description = "是否因变更引起文本")
    private String changeRelatedName;

    @Schema(description = "事件简要描述")
    private String eventDesc;

    @Schema(description = "事件原因")
    private String eventReason;

    @Schema(description = "事件处置")
    private String eventHandling;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "事件发生时间")
    private LocalDateTime occurredAt;

    @Schema(description = "故障持续时间")
    private String durationText;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "事件报告时间")
    private LocalDateTime reportAt;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "总结报告时间")
    private LocalDateTime summaryReportAt;

    @Schema(description = "事件级别字典项")
    private String eventLevel;

    @Schema(description = "事件级别名称")
    private String eventLevelName;

    @Schema(description = "事件影响系统")
    private String affectedSystems;

    @Schema(description = "投诉情况")
    private String complaints;

    @Schema(description = "赔偿金额，万元")
    private BigDecimal compensationAmount;

    @Schema(description = "舆情情况")
    private String publicOpinion;

    @Schema(description = "监管措施形式")
    private String regulatoryMeasureForm;

    @Schema(description = "监管措施对象")
    private String regulatoryMeasureTarget;

    @Schema(description = "具体处罚情况")
    private String penaltyDetail;

    @Schema(description = "创建人")
    private String createdBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private LocalDateTime createdAt;

    @Schema(description = "更新人")
    private String updatedBy;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间")
    private LocalDateTime updatedAt;
}
