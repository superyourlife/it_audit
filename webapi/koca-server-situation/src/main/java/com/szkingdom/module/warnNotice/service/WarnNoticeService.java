package com.szkingdom.module.warnNotice.service;

import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.warnNotice.dto.*;
import com.szkingdom.module.warnNotice.vo.*;

import java.time.LocalDateTime;
import java.util.List;

public interface WarnNoticeService {
    void requireFormDesigner();
    void applyFormAction(NoticeFormAction request, String action);

    List<WarnNoticeListVo> queryRegulatorPage(WarnNoticePageDto request);

    WarnNoticeSubmitResultVo send(WarnNoticeSendDto request);

    WarnNoticeDetailVo regulatorDetail(String noticeId);

    DocUtil.DownloadFile exportRegulatorDetail(WarnNoticeIdDto dto);

    WarnNoticeFeedbackDetailVo regulatorFeedbackDetail(String receiptId);

    List<WarnNoticeReceiptVo> queryRegulatorReceipts(WarnNoticeReceiptQueryDto request);

    void audit(WarnNoticeAuditDto request);

    void urge(WarnNoticeUrgeDto request);

    List<WarnNoticeReceiptVo> queryInstitutionPage(WarnNoticePageDto request);

    List<WarnNoticeTypeSummaryVo> queryInstitutionTypeSummary(WarnNoticePageDto request);

    WarnNoticeInstitutionDetailVo institutionDetail(WarnNoticeIdDto request);

    String submitFeedback(WarnNoticeFeedbackSubmitDto request);

    int refreshOverdue();

    List<WarnNoticeListVo> queryCCPage(WarnNoticePageDto request);

    List<String> searchCCInfo();

    WarnNoticeDetailVo regulatorccDetail(String noticeId);

    String forward(WarnNoticeSendDto request);

    String orgAudit(WarnNoticeAuditDto request);

    public void saveAttachments(String bizId, String bizType,
                                List<WarnNoticeAttachmentDto> newAttachments,
                                LocalDateTime now);
}
