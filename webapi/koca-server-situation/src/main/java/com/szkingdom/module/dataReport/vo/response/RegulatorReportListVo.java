package com.szkingdom.module.dataReport.vo.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.databind.ser.std.NullSerializer;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@Schema(description = "监管端列表查询返回对象")
public class RegulatorReportListVo {

    @Schema(description = "任务名称")
    private String title;

    @Schema(description = "任务ID：通知任务ID或自主任务ID；自主ID不关联通知")
    private String noticeId;

    @Schema(description = "任务类型：NOTICE-通知任务，REALTIME-自主任务")
    private String versionType;

    @Schema(description = "版本记录主键")
    private Long recordId;

    @Schema(description = "报送年度")
    private String reportYear;
    private String startMonth;
    private String endMonth;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "任务开始时间，自主任务为空")
    private LocalDateTime startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "任务截止时间，自主任务为空")
    private LocalDateTime deadlineTime;

    @Schema(description = "任务表单编码，英文分号分隔；通知按所选范围，自主按全部变更有效目录")
    private String selectedForm;

    @Schema(description = "任务表单名称，与selectedForm同序，英文分号分隔")
    private String selectedFormNames;

    @Schema(description = "当前返回版本对应的审批意见")
    private String auditOption;

    @Schema(description = "版本号")
    private String reportVersion;

    @Schema(description = "机构名称")
    private String orgName;

    @Schema(description = "机构代码")
    private String orgCode;

    @Schema(description = "机构类型")
    private String orgType;

    @Schema(description = "所属证监局")
    private String csrcRegionName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonSerialize(nullsUsing = NullSerializer.class)
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @Schema(description = "报送状态：NON_SUBMITTED-未提交，SUBMITTED-已提交，REJECT-已退回，PASS-已通过，SEALED-已封版，OVERDUE-已延期")
    private String status;
}
