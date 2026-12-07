package com.szkingdom.module.warnNotice.vo;

import com.szkingdom.module.warnNotice.model.WarnNotice;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class WarnNoticeDetailVo {

    private boolean formReviewAllowed;
    private WarnNotice notice;
    private List<WarnNoticeAttachmentVo> noticeAttachments = new ArrayList<>();
    private List<WarnNoticeReceiptVo> receipts = new ArrayList<>();
    private List<WarnNoticeFeedbackVo> feedbacks = new ArrayList<>();
    private List<WarnNoticeAuditVo> audits = new ArrayList<>();
}
