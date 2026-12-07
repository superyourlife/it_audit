package com.szkingdom.module.warnNotice.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class WarnNoticeFeedbackDetailVo {

    private WarnNoticeReceiptVo receipt;
    private WarnNoticeFeedbackVo feedback;
    private List<WarnNoticeAttachmentVo> feedbackAttachments = new ArrayList<>();
}
