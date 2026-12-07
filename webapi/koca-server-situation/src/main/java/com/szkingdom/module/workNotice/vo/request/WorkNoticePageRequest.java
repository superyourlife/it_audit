package com.szkingdom.module.workNotice.vo.request;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.szkingdom.koca.core.protocol.page.PageParam;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
public class WorkNoticePageRequest extends PageParam {

    // 报送年度
    private String reportYear;
    // 通知类型
    private String noticeType;
    // 通知状态
    private String noticeStatus;
    // 关键字
    private String keyword;
    // 创建人ID
    private String createdUserId;
    // 截止时间起
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deadlineStart;
    // 截止时间止
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime deadlineEnd;
    @Schema(description = "所选二级填报")
    private String selectedForm;
}
