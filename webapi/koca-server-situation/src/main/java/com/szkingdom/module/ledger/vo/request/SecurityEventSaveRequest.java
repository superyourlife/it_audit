package com.szkingdom.module.ledger.vo.request;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "信息安全事件保存请求")
public class SecurityEventSaveRequest {

    @Schema(description = "主键，新增为空")
    private String id;

    @Schema(description = "机构代码；为空时使用当前登录用户机构")
    private String orgCode;

    @Schema(description = "事件类型，支持字典项编码或名称")
    private String eventType;

    @Schema(description = "是否涉及人工智能大模型相关系统，Y/N/是/否")
    private String aiModelRelated;

    @Schema(description = "是否因变更引起，Y/N/是/否")
    private String changeRelated;

    @Schema(description = "事件简要描述")
    private String eventDesc;

    @Schema(description = "事件原因")
    private String eventReason;

    @Schema(description = "事件处置")
    private String eventHandling;

    @Schema(description = "事件发生时间")
    private String occurredAt;

    @Schema(description = "故障持续时间")
    private String durationText;

    @Schema(description = "事件报告时间")
    private String reportAt;

    @Schema(description = "总结报告时间")
    private String summaryReportAt;

    @Schema(description = "事件级别，支持字典项编码或名称")
    private String eventLevel;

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
}
