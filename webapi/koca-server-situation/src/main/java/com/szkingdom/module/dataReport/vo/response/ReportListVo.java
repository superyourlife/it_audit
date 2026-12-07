package com.szkingdom.module.dataReport.vo.response;

import com.fasterxml.jackson.annotation.JsonFormat;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "历史版本VO")
public class ReportListVo {

    @Schema(description = "报送年度")
    private String reportYear;
    private String startMonth;
    private String endMonth;

    @Schema(description = "机构名称")
    private String orgName;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "更新时间")
    private LocalDateTime updateTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "审核状态")
    private String status;

    @Schema(description = "父版本分组键：NOTICE:通知ID 或 REALTIME:自主任务ID")
    private String versionKey;

    @Schema(description = "历史入口：NOTICE-通知任务（可含定期和变更），REALTIME-无通知的自主变更；沿用原技术标识")
    private String versionType;

    @Schema(description = "任务ID：通知任务ID或自主任务ID；自主ID不关联通知")
    private String noticeId;

    @Schema(description = "父版本名称：通知标题或自主任务标题")
    private String versionName;

    @Schema(description = "有效表单编码，英文分号分隔；普通表单为二级，101/103/106/108/109/110为一级整表，3010000为附件入口；通知记录按通知所选范围，自主变更按变更有效目录，并非本次实际修改清单")
    private String selectedForm;

    @Schema(description = "表单名称，英文分号分隔，与selectedForm同序；目录缺项时回退编码，仅供展示")
    private String selectedFormNames;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "开始时间")
    private LocalDateTime startTime;

    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @Schema(description = "截止时间")
    private LocalDateTime deadlineTime;

    @Schema(description = "实际保存子版本主键：有年度快照时为年度ID，否则为实时ID；跨表不能仅用该值判定身份，须结合versionKey和两侧ID；未保存不构造虚拟记录")
    private Long recordId;

    @Schema(description = "保存子版本的年度快照真实主键，无年度快照时为空")
    private Long annualRecordId;

    @Schema(description = "保存子版本的实时快照真实主键，无实时快照时为空；同通知同年度同版本的两侧记录合并展示")
    private Long realtimeRecordId;

    @Schema(description = "子版本展示序号，不是实际recordId或reportVersion")
    private String subVersionName;

    @Schema(description = "版本号")
    private String reportVersion;

    @Schema(description = "定期记录关联的变更报送快照版本号")
    private String realTimeVersion;

    @Schema(description = "变更记录关联的定期版本快照JSON，按原值透传，不代表业务对象关联")
    private String annualVersion;

    @Schema(description = "审批意见")
    private String auditOption;

    @Schema(description = "子版本信息")
    private List<ReportListVo> children;
}
