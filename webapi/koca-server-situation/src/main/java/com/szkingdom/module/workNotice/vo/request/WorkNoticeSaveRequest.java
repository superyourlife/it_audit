package com.szkingdom.module.workNotice.vo.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.szkingdom.module.warnNotice.dto.WarnNoticeAttachmentDto;
import com.szkingdom.module.warningnotice.model.WarningNoticeOrg;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class WorkNoticeSaveRequest {

    @Schema(description = "通知ID，新增时为空")
    private String noticeId;
    @Schema(description = "报送年度")
    private String reportYear;
    /** 报告期开始月份，YYYY-MM；年度任务为空。 */
    private String startMonth;
    /** 报告期结束月份，YYYY-MM；年度任务为空。 */
    private String endMonth;
    @Schema(description = "通知类型")
    private String noticeType;
    @Schema(description = "通知标题")
    private String title;
    @Schema(description = "通知正文")
    private String content;
    @Schema(description = "通知状态")
    private String noticeStatus;
    @Schema(description = "开始时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime startTime;
    @Schema(description = "截止时间")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deadlineTime;
    @Schema(description = "通知对象")
    private String targetScopeName;
    @Schema(description = "填报通知可组合定期与变更有效表单：101/103/106/108/109/110一级整表、普通二级、无二级的一级及3010000其他；不接受整表内部章节或值字段；支持英文逗号/分号，去空去重保序后以分号存储")
    private String selectedForm;
    @Schema(description = "创建人ID")
    private String createdUserId;
    @Schema(description = "下发附件信息")
    private List<WarnNoticeAttachmentDto> attachments = new ArrayList<>();
    @Schema(description = "所选下发机构；空数组表示全市场，不能传null")
    private List<WarningNoticeOrg> targetOrgs = new ArrayList<>();
}
