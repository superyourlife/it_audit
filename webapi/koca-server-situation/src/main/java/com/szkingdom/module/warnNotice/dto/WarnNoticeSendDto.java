package com.szkingdom.module.warnNotice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
@Schema(description = "预警通报发送对象")
public class WarnNoticeSendDto {

    private com.szkingdom.module.warnNotice.model.NoticeForm customForm;
    private String noticeId;
    private String title;
    private String noticeType;
    private String urgencyLevel;
    private String feedbackRequired;
    private String longTermFlag;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deadlineTime;
    private String techAuditRequired;
    private String importantFlag;
    private String remindNodes;
    private String customRemindType;
    private Integer customRemindValue;
    private String customRemindUnit;
    private String customRemindContent;
    private String content;
    private String targetScopeDesc;
    private String publisherRoleType;
    private String publisherAgencyCode;
    private String publisherAgencyName;
    @Schema(description = "所选下发机构")
    private List<WarnNoticeOrgDto> targetOrgs = new ArrayList<>();
    private List<WarnNoticeAttachmentDto> attachments = new ArrayList<>();
    @Schema(description = "抄送对象")
    private List<String> ccTargets;
    @Schema(description = "机构code")
    private String orgCode;
}
