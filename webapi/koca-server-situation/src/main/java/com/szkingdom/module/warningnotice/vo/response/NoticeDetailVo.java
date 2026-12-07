package com.szkingdom.module.warningnotice.vo.response;

import com.szkingdom.module.warningnotice.model.WarningNotice;
import com.szkingdom.module.warningnotice.model.WarningNoticeAttachment;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class NoticeDetailVo {

    private WarningNotice notice;
    private List<WarningNoticeAttachment> noticeAttachments = new ArrayList<>();
    private List<WarningNoticeAttachment> feedbackAttachments = new ArrayList<>();
    private List<ReceiptListVo> receipts = new ArrayList<>();
    private List<AuditListVo> feedbacks = new ArrayList<>();
}
