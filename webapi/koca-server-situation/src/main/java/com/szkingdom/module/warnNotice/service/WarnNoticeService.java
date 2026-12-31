package com.szkingdom.module.warnNotice.service;

import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.warnNotice.dto.*;
import com.szkingdom.module.warnNotice.model.WarnSchedule;
import com.szkingdom.module.warnNotice.vo.*;

import java.time.LocalDateTime;
import java.util.List;

/** 预警通报的查询、导出和对其他模块开放的附件方法；状态流转在 service.impl 下的 *Flow、WarnNoticeScheduler。 */
public interface WarnNoticeService {

    WarnNoticeProfileVo profile();

    void requireRegulator();

    // ===== 监管端 =====
    WarnNoticeSubmitResultVo send(WarnNoticeSendDto request);

    List<WarnNoticeListVo> queryRegulatorPage(WarnNoticePageDto request);

    WarnNoticeDetailVo regulatorDetail(String noticeId);

    List<WarnNoticeReceiptVo> queryRegulatorReceipts(WarnNoticeReceiptQueryDto request);

    WarnNoticeInstitutionDetailVo regulatorFeedbackDetail(String receiptId);

    DocUtil.DownloadFile export(String noticeId);

    /** 没有可接收账号的机构名称，只做提示。 */
    List<String> orgsWithoutAccount(WarnNoticeSendDto request);

    WarnNoticeRecognizeVo recognizeOrgs(String content);

    WarnNoticeRecognizeVo matchOrgs(List<String> names);

    List<WarnNoticeGroupVo> defaultGroups();

    // ===== 定时任务 =====
    List<WarnSchedule> querySchedulePage(WarnNoticePageDto request);

    WarnScheduleDetailVo scheduleDetail(String scheduleId);

    // ===== 接收方 =====
    List<WarnNoticeReceiptVo> queryInstitutionPage(WarnNoticePageDto request);

    WarnNoticeSummaryVo institutionSummary();

    List<WarnNoticeTypeSummaryVo> institutionTypeSummary();

    WarnNoticeInstitutionDetailVo institutionDetail(WarnNoticeIdDto request);

    List<WarnNoticeRemindVo> reminds();

    List<WarnNoticeListVo> queryCcPage(WarnNoticePageDto request);

    WarnNoticeInstitutionDetailVo ccDetail(String noticeId);

    List<WarnNoticeOpinionVo> queryOpinionPage(WarnNoticePageDto request);

    WarnNoticeInstitutionDetailVo opinionDetail(String opinionId);

    // ===== 其他模块使用 =====
    void saveAttachments(String bizId, String bizType, List<WarnNoticeAttachmentDto> newAttachments, LocalDateTime now);

    List<WarnNoticeAttachmentVo> selectAttachments(String id, String bizType);
}
