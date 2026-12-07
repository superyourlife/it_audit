package com.szkingdom.module.workNotice.vo.response;

import com.szkingdom.module.warnNotice.vo.WarnNoticeAttachmentVo;
import com.szkingdom.module.workNotice.model.WorkNoticeInfo;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Data
public class WorkNoticeDetailVo {

    // 通知ID
    private String noticeId;
    // 通知标题
    private String title;
    @Schema(description = "开始时间")
    private LocalDateTime startTime;
    // 截止时间
    private LocalDateTime deadlineTime;
    @Schema(description = "所选表单")
    private String selectedForm;
    // 报送年度
    private String reportYear;
    /** 报告期开始月份，YYYY-MM；年度任务为空。 */
    private String startMonth;
    /** 报告期结束月份，YYYY-MM；年度任务为空。 */
    private String endMonth;
    // 通知类型
    private String noticeType;
    // 通知正文
    private String content;
    // 通知主信息
    private WorkNoticeInfo notice;
    // 机构通知明细列表
    private List<WorkNoticeOrgVo> orgs = new ArrayList<>();
    @Schema(description = "附件信息")
    private List<WarnNoticeAttachmentVo> noticeAttachments = new ArrayList<>();
}
