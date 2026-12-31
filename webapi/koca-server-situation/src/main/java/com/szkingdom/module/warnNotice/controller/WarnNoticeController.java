package com.szkingdom.module.warnNotice.controller;

import com.szkingdom.koca.core.protocol.ListResult;
import com.szkingdom.koca.core.protocol.PageListResult;
import com.szkingdom.koca.core.protocol.Result;
import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.warnNotice.dto.*;
import com.szkingdom.module.warnNotice.model.NoticeForm;
import com.szkingdom.module.warnNotice.model.WarnSchedule;
import com.szkingdom.module.warnNotice.service.WarnNoticeService;
import com.szkingdom.module.warnNotice.service.impl.WarnNoticeFeedbackFlow;
import com.szkingdom.module.warnNotice.service.impl.WarnNoticeFlow;
import com.szkingdom.module.warnNotice.service.impl.WarnNoticeReminder;
import com.szkingdom.module.warnNotice.service.impl.WarnNoticeScheduler;
import com.szkingdom.module.warnNotice.util.NoticeFormTemplate;
import com.szkingdom.module.warnNotice.vo.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

/** regulator 为监管端接口；institution 为接收方接口，机构和收到通报的证监局、科技司共用。 */
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/warn-notice")
@Tag(name = "预警通报", description = "预警通报下发、审核、反馈与跟踪接口")
public class WarnNoticeController {

    private final WarnNoticeService service;
    private final WarnNoticeFlow flow;
    private final WarnNoticeFeedbackFlow feedbackFlow;
    private final WarnNoticeScheduler scheduler;
    private final WarnNoticeReminder reminder;

    @PostMapping("/profile")
    @Operation(summary = "当前账号在预警通报里的身份")
    public Result<WarnNoticeProfileVo> profile() {
        return new Result<>(service.profile());
    }

    // ===== 在线表单 =====

    @PostMapping("/regulator/form/default")
    public Result<NoticeForm> defaultForm() {
        service.requireRegulator();
        return new Result<>(NoticeFormTemplate.defaults());
    }

    @PostMapping("/regulator/form/download")
    public ResponseEntity<byte[]> downloadForm() {
        service.requireRegulator();
        return DocUtil.buildDownloadResponse(new DocUtil.DownloadFile(NoticeFormTemplate.NAME, NoticeFormTemplate.bytes()));
    }

    @PostMapping("/regulator/form/parse")
    public Result<NoticeForm> parseForm(@RequestParam("file") MultipartFile file) throws IOException {
        service.requireRegulator();
        return new Result<>(NoticeFormTemplate.upload(file));
    }

    // ===== 监管端：编辑、下发 =====

    @PostMapping("/regulator/page")
    @Operation(summary = "通报列表分页")
    public PageListResult<WarnNoticeListVo> regulatorPage(@RequestBody WarnNoticePageDto request) {
        return new PageListResult<>(service.queryRegulatorPage(request));
    }

    @PostMapping("/regulator/save-draft")
    @Operation(summary = "保存草稿")
    public Result<WarnNoticeSubmitResultVo> saveDraft(@RequestBody WarnNoticeSendDto request) {
        return new Result<>(flow.saveDraft(request));
    }

    @PostMapping("/regulator/delete-draft")
    @Operation(summary = "删除草稿或已驳回的通报")
    public Result<String> deleteDraft(@RequestBody WarnNoticeIdDto request) {
        flow.deleteDraft(request.getNoticeId());
        return new Result<>("success");
    }

    @PostMapping("/regulator/send")
    @Operation(summary = "发送通报；带定时设置的转为定时任务")
    public Result<WarnNoticeSubmitResultVo> send(@RequestBody WarnNoticeSendDto request) {
        return new Result<>(service.send(request));
    }

    @PostMapping("/regulator/orgs-without-account")
    @Operation(summary = "没有运维人员或交易监测运维账号的机构")
    public ListResult<String> orgsWithoutAccount(@RequestBody WarnNoticeSendDto request) {
        return new ListResult<>(service.orgsWithoutAccount(request));
    }

    @PostMapping("/regulator/recognize-orgs")
    @Operation(summary = "按名单（粘贴、导入）或正文“涉及机构”后列出的名称匹配机构")
    public Result<WarnNoticeRecognizeVo> recognizeOrgs(@RequestBody WarnNoticeTextDto request) {
        return new Result<>(request.getNames() == null ? service.recognizeOrgs(request.getContent()) : service.matchOrgs(request.getNames()));
    }

    @PostMapping("/regulator/default-groups")
    @Operation(summary = "默认的常见机构分组，按机构表实时计算")
    public ListResult<WarnNoticeGroupVo> defaultGroups() {
        return new ListResult<>(service.defaultGroups());
    }

    @PostMapping("/regulator/audit")
    @Operation(summary = "科技司审核通报")
    public Result<String> audit(@RequestBody WarnNoticeAuditDto request) {
        flow.audit(request);
        return new Result<>("success");
    }

    // ===== 监管端：跟踪 =====

    @PostMapping("/regulator/detail")
    @Operation(summary = "通报详情")
    public Result<WarnNoticeDetailVo> regulatorDetail(@RequestBody WarnNoticeIdDto request) {
        return new Result<>(service.regulatorDetail(request.getNoticeId()));
    }

    @PostMapping("/regulator/detail/export")
    @Operation(summary = "导出通报详情和机构反馈记录")
    public ResponseEntity<byte[]> export(@RequestBody WarnNoticeIdDto request) {
        return DocUtil.buildDownloadResponse(service.export(request.getNoticeId()));
    }

    @PostMapping("/regulator/receipt/list")
    @Operation(summary = "机构反馈记录分页")
    public PageListResult<WarnNoticeReceiptVo> regulatorReceipts(@RequestBody WarnNoticeReceiptQueryDto request) {
        return new PageListResult<>(service.queryRegulatorReceipts(request));
    }

    @PostMapping("/regulator/feedback-detail")
    @Operation(summary = "一家机构的反馈详情")
    public Result<WarnNoticeInstitutionDetailVo> regulatorFeedbackDetail(@RequestBody WarnNoticeIdDto request) {
        return new Result<>(service.regulatorFeedbackDetail(request.getReceiptId()));
    }

    @PostMapping("/regulator/review")
    @Operation(summary = "审核机构反馈，可批量")
    public Result<String> review(@RequestBody WarnNoticeReviewDto request) {
        feedbackFlow.review(request);
        return new Result<>("success");
    }

    @PostMapping("/regulator/urge")
    @Operation(summary = "催办未反馈机构，返回催办的机构数")
    public Result<Integer> urge(@RequestBody WarnNoticeUrgeDto request) {
        return new Result<>(reminder.urge(request));
    }

    @PostMapping("/regulator/withdraw-preview")
    @Operation(summary = "撤回的影响范围")
    public Result<WarnNoticeWithdrawVo> withdrawPreview(@RequestBody WarnNoticeIdDto request) {
        return new Result<>(flow.withdrawPreview(request.getNoticeId()));
    }

    @PostMapping("/regulator/withdraw")
    @Operation(summary = "撤回通报，机构反馈不保留")
    public Result<String> withdraw(@RequestBody WarnNoticeIdDto request) {
        flow.withdraw(request.getNoticeId());
        return new Result<>("success");
    }

    @PostMapping("/regulator/archive")
    @Operation(summary = "关闭流程（人工归档）")
    public Result<String> archive(@RequestBody WarnNoticeIdDto request) {
        flow.archive(request.getNoticeId());
        return new Result<>("success");
    }

    // ===== 定时任务 =====

    @PostMapping("/regulator/schedule/page")
    @Operation(summary = "定时任务分页")
    public PageListResult<WarnSchedule> schedulePage(@RequestBody WarnNoticePageDto request) {
        return new PageListResult<>(service.querySchedulePage(request));
    }

    @PostMapping("/regulator/schedule/detail")
    @Operation(summary = "定时任务详情")
    public Result<WarnScheduleDetailVo> scheduleDetail(@RequestBody WarnNoticeIdDto request) {
        return new Result<>(service.scheduleDetail(request.getScheduleId()));
    }

    @PostMapping("/regulator/schedule/update")
    @Operation(summary = "修改定时任务")
    public Result<String> scheduleUpdate(@RequestBody WarnScheduleSaveDto request) {
        scheduler.update(request);
        return new Result<>("success");
    }

    @PostMapping("/regulator/schedule/terminate")
    @Operation(summary = "终止定时任务")
    public Result<String> scheduleTerminate(@RequestBody WarnNoticeIdDto request) {
        scheduler.terminate(request.getScheduleId());
        return new Result<>("success");
    }

    // ===== 接收方 =====

    @PostMapping("/institution/page")
    @Operation(summary = "我的通报分页")
    public PageListResult<WarnNoticeReceiptVo> institutionPage(@RequestBody WarnNoticePageDto request) {
        return new PageListResult<>(service.queryInstitutionPage(request));
    }

    @PostMapping("/institution/summary")
    @Operation(summary = "我的通报统计卡片")
    public Result<WarnNoticeSummaryVo> institutionSummary() {
        return new Result<>(service.institutionSummary());
    }

    @PostMapping("/institution/type-summary")
    @Operation(summary = "我的通报按类型统计")
    public ListResult<WarnNoticeTypeSummaryVo> institutionTypeSummary() {
        return new ListResult<>(service.institutionTypeSummary());
    }

    @PostMapping("/institution/reminds")
    @Operation(summary = "未读提醒")
    public ListResult<WarnNoticeRemindVo> reminds() {
        return new ListResult<>(service.reminds());
    }

    @PostMapping("/institution/detail")
    @Operation(summary = "通报详情并记录已读")
    public Result<WarnNoticeInstitutionDetailVo> institutionDetail(@RequestBody WarnNoticeIdDto request) {
        return new Result<>(service.institutionDetail(request));
    }

    @PostMapping("/institution/feedback/draft")
    @Operation(summary = "暂存反馈")
    public Result<String> feedbackDraft(@RequestBody WarnNoticeFeedbackSubmitDto request) {
        feedbackFlow.saveDraft(request);
        return new Result<>("success");
    }

    @PostMapping("/institution/feedback/submit")
    @Operation(summary = "提交反馈")
    public Result<String> feedbackSubmit(@RequestBody WarnNoticeFeedbackSubmitDto request) {
        feedbackFlow.submit(request);
        return new Result<>("success");
    }

    @PostMapping("/institution/forward")
    @Operation(summary = "证监局转发给本辖区机构")
    public Result<WarnNoticeSubmitResultVo> forward(@RequestBody WarnNoticeForwardDto request) {
        return new Result<>(flow.forward(request));
    }

    @PostMapping("/institution/cc/page")
    @Operation(summary = "抄送查收分页")
    public PageListResult<WarnNoticeListVo> ccPage(@RequestBody WarnNoticePageDto request) {
        return new PageListResult<>(service.queryCcPage(request));
    }

    @PostMapping("/institution/cc/detail")
    @Operation(summary = "抄送通报详情并记录已读")
    public Result<WarnNoticeInstitutionDetailVo> ccDetail(@RequestBody WarnNoticeIdDto request) {
        return new Result<>(service.ccDetail(request.getNoticeId()));
    }

    @PostMapping("/institution/opinion/page")
    @Operation(summary = "审核意见查收分页")
    public PageListResult<WarnNoticeOpinionVo> opinionPage(@RequestBody WarnNoticePageDto request) {
        return new PageListResult<>(service.queryOpinionPage(request));
    }

    @PostMapping("/institution/opinion/detail")
    @Operation(summary = "审核意见详情并记录已读")
    public Result<WarnNoticeInstitutionDetailVo> opinionDetail(@RequestBody WarnNoticeIdDto request) {
        return new Result<>(service.opinionDetail(request.getOpinionId()));
    }
}
