package com.szkingdom.module.warnNotice.vo;

import com.szkingdom.module.warnNotice.model.WarnNotice;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class WarnNoticeInstitutionDetailVo {

    private String draftJson;
    private java.util.List<java.util.Map<String,Object>> formEvents;
    private WarnNotice notice;
    private WarnNoticeReceiptVo receipt;
    private WarnNoticeFeedbackVo feedback;
    private List<WarnNoticeAttachmentVo> noticeAttachments = new ArrayList<>();
    private List<WarnNoticeAttachmentVo> feedbackAttachments = new ArrayList<>();
    private WarnNoticeAuditVo warnNoticeAuditVo;
}
