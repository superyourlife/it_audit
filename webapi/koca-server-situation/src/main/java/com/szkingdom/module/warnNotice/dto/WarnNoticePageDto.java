package com.szkingdom.module.warnNotice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.szkingdom.koca.core.protocol.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

@Data
@EqualsAndHashCode(callSuper = true)
@Schema(description = "预警通知分页查询对象")
public class WarnNoticePageDto extends PageParam {

    @Schema(description = "模糊关键词")
    private String keyword;
    @Schema(description = "通知状态")
    private String noticeStatus;
    private List<String> noticeStatuses;
    @Schema(description = "通知类型")
    private String noticeType;
    @Schema(description = "级别")
    private String urgencyLevel;
    @Schema(description = "反馈状态")
    private List<String> feedbackStatus;
    @Schema(description = "是否阅读：READ-已读、UNREAD-未读")
    private String readStatus;
    @Schema(description = "机构代码")
    private String orgCode;
    @com.fasterxml.jackson.annotation.JsonIgnore
    private String formOwnerOrg;
    @com.fasterxml.jackson.annotation.JsonIgnore
    private boolean dataQualityAllowed;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime submitStartTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime submitEndTime;
    private String createdUserId;
    private List<String> cc;
    @Schema(description = "检索类型，workBench-工作台、other-其他", requiredMode = Schema.RequiredMode.REQUIRED)
    private String searchType;
    @Schema(description = "所属辖区")
    private String agencyName;
}
