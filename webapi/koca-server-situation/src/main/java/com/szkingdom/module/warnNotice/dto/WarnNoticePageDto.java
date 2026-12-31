package com.szkingdom.module.warnNotice.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.szkingdom.koca.core.protocol.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;
import java.util.List;

/** 预警通报分页查询 */
@Data
@EqualsAndHashCode(callSuper = true)
public class WarnNoticePageDto extends PageParam {

    @Schema(description = "标题或编号，模糊匹配")
    private String keyword;
    private String noticeStatus;
    private List<String> noticeStatuses;
    private String noticeType;
    @Schema(description = "预警等级")
    private String urgencyLevel;
    @Schema(description = "机构办理状态：PENDING/OVERDUE/REVIEW/REJECT/DONE/ARCHIVED")
    private List<String> feedbackStatus;
    @Schema(description = "READ-已读、UNREAD-未读")
    private String readStatus;
    @Schema(description = "下发单位")
    private String publisherUnit;
    @Schema(description = "只看有待审核反馈的通报")
    private boolean reviewPending;
    @Schema(description = "只看已提交反馈的记录")
    private boolean submitted;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime endTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime submitStartTime;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime submitEndTime;

    // ===== 以下由后端按登录账号填写，不接受前端传入 =====
    @JsonIgnore
    private List<String> noticeTypes;
    @JsonIgnore
    private String viewerUnit;
    @JsonIgnore
    private List<String> ownUnits;
    @JsonIgnore
    private String receiverCode;
    @JsonIgnore
    private List<String> audiences;
}
