package com.szkingdom.module.warnNotice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.szkingdom.module.warnNotice.model.NoticeForm;
import com.szkingdom.module.warnNotice.model.WarnScheduleSetting;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "预警通报保存、发送参数")
public class WarnNoticeSendDto {

    private String noticeId;
    private String title;
    private String noticeType;
    @Schema(description = "预警等级，仅网络安全应急指挥填写：BLUE/YELLOW/ORANGE/RED")
    private String urgencyLevel;
    @Schema(description = "是否要求机构反馈：REQUIRED/OPTIONAL")
    private String feedbackRequired;
    @Schema(description = "是否审核机构反馈：1/0")
    private String feedbackAuditRequired;
    private String longTermFlag;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deadlineTime;
    @Schema(description = "是否需要科技司审核：1/0")
    private String techAuditRequired;
    private String importantFlag;
    @Schema(description = "截止前提醒：BEFORE_24H,BEFORE_1H")
    private String remindNodes;
    @Schema(description = "通报正文，富文本")
    private String content;
    private String targetScopeDesc;
    private NoticeForm customForm;
    @Schema(description = "下发对象，证监局的编码为 ZJJ_辖区")
    private List<WarnNoticeOrgDto> targetOrgs = new ArrayList<>();
    @Schema(description = "抄送对象，科技司的编码为 KJS")
    private List<WarnNoticeOrgDto> ccOrgs = new ArrayList<>();
    private List<WarnNoticeAttachmentDto> attachments = new ArrayList<>();
    @Schema(description = "再次下发时，首次下发的通报ID")
    private String sourceNoticeId;
    @Schema(description = "定时设置，为空表示立即下发")
    private WarnScheduleSetting schedule;
}
