package com.szkingdom.module.warnNotice.controller;

import com.szkingdom.koca.core.protocol.ListResult;
import com.szkingdom.koca.core.protocol.PageListResult;
import com.szkingdom.koca.core.protocol.Result;
import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.warnNotice.dto.*;
import com.szkingdom.module.warnNotice.service.WarnNoticeService;
import com.szkingdom.module.warnNotice.model.NoticeForm;
import com.szkingdom.module.warnNotice.util.NoticeFormTemplate;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import com.szkingdom.module.warnNotice.vo.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/warn-notice")
@Tag(name = "新版预警通报", description = "新版预警通报下发、审核、反馈与跟踪接口")
public class WarnNoticeController {

    private final WarnNoticeService warnNoticeService;

    @PostMapping("/regulator/form/default")
    public Result<NoticeForm> defaultForm() {
        warnNoticeService.requireFormDesigner();
        return new Result<>(NoticeFormTemplate.defaults());
    }

    @PostMapping("/regulator/form/download")
    public ResponseEntity<byte[]> downloadForm() {
        warnNoticeService.requireFormDesigner();
        return DocUtil.buildDownloadResponse(new DocUtil.DownloadFile(NoticeFormTemplate.NAME, NoticeFormTemplate.bytes()));
    }

    @PostMapping("/regulator/form/parse")
    public Result<NoticeForm> parseForm(@RequestParam("file") MultipartFile file) throws IOException {
        warnNoticeService.requireFormDesigner();
        return new Result<>(NoticeFormTemplate.upload(file));
    }

    @PostMapping("/institution/form/draft")
    public Result<String> formDraft(@RequestBody NoticeFormAction request) {
        warnNoticeService.applyFormAction(request, "DRAFT"); return new Result<>("success");
    }
    @PostMapping("/institution/form/submit")
    public Result<String> formSubmit(@RequestBody NoticeFormAction request) {
        warnNoticeService.applyFormAction(request, "SUBMIT"); return new Result<>("success");
    }
    @PostMapping("/regulator/form/review")
    public Result<String> formReview(@RequestBody NoticeFormAction request) {
        warnNoticeService.applyFormAction(request, "REVIEW"); return new Result<>("success");
    }

    @PostMapping("/regulator/page")
    @Operation(summary = "监管端通报列表分页")
    public PageListResult<WarnNoticeListVo> queryRegulatorPage(@RequestBody WarnNoticePageDto request) {
        return new PageListResult<>(warnNoticeService.queryRegulatorPage(request));
    }

    @PostMapping("/regulator/send")
    @Operation(summary = "发送通报")
    public Result<WarnNoticeSubmitResultVo> send(@RequestBody WarnNoticeSendDto request) {
        return new Result<>(warnNoticeService.send(request));
    }

    @PostMapping("/regulator/detail")
    @Operation(summary = "监管端通报详情")
    public Result<WarnNoticeDetailVo> regulatorDetail(@RequestBody WarnNoticeIdDto request) {
        return new Result<>(warnNoticeService.regulatorDetail(request.getNoticeId()));
    }

    @PostMapping("/regulator/ccDetail")
    @Operation(summary = "监管端抄送通报详情并记录已读")
    public Result<WarnNoticeDetailVo> regulatorccDetail(@RequestBody WarnNoticeIdDto request) {
        return new Result<>(warnNoticeService.regulatorccDetail(request.getNoticeId()));
    }

    @PostMapping("/regulator/detail/export")
    @Operation(summary = "导出通报详情")
    public ResponseEntity<byte[]> exportRegulatorDetail(@RequestBody WarnNoticeIdDto request) {
        return DocUtil.buildDownloadResponse(warnNoticeService.exportRegulatorDetail(request));
    }

    @PostMapping("/regulator/feedback-detail")
    @Operation(summary = "监管端-反馈情况")
    public Result<WarnNoticeFeedbackDetailVo> regulatorFeedbackDetail(@RequestBody WarnNoticeIdDto request) {
        return new Result<>(warnNoticeService.regulatorFeedbackDetail(request.getReceiptId()));
    }

    @PostMapping("/regulator/receipt/list")
    @Operation(summary = "监管端机构反馈情况查询")
    public PageListResult<WarnNoticeReceiptVo> queryRegulatorReceipts(@RequestBody WarnNoticeReceiptQueryDto request) {
        return new PageListResult<>(warnNoticeService.queryRegulatorReceipts(request));
    }

    @PostMapping("/regulator/cc/list")
    @Operation(summary = "监管端抄送列表查询")
    public PageListResult<WarnNoticeListVo> queryCCPage(@RequestBody WarnNoticePageDto request) {
        return new PageListResult<>(warnNoticeService.queryCCPage(request));
    }

    @PostMapping("/regulator/audit")
    @Operation(summary = "科技司审核通报")
    public Result<String> audit(@RequestBody WarnNoticeAuditDto request) {
        warnNoticeService.audit(request);
        return new Result<>("success");
    }

    @PostMapping("/regulator/urge")
    @Operation(summary = "催办未反馈机构")
    public Result<String> urge(@RequestBody WarnNoticeUrgeDto request) {
        warnNoticeService.urge(request);
        return new Result<>("success");
    }

    @PostMapping("/institution/page")
    @Operation(summary = "机构端我的通报分页")
    public PageListResult<WarnNoticeReceiptVo> queryInstitutionPage(@RequestBody WarnNoticePageDto request) {
        return new PageListResult<>(warnNoticeService.queryInstitutionPage(request));
    }

    @PostMapping("/institution/type-summary")
    @Operation(summary = "机构端通报类型卡片统计")
    public ListResult<WarnNoticeTypeSummaryVo> queryInstitutionTypeSummary(@RequestBody WarnNoticePageDto request) {
        return new ListResult<>(warnNoticeService.queryInstitutionTypeSummary(request));
    }

    @PostMapping("/institution/detail")
    @Operation(summary = "机构端通报详情并记录已读")
    public Result<WarnNoticeInstitutionDetailVo> institutionDetail(@RequestBody WarnNoticeIdDto request) {
        return new Result<>(warnNoticeService.institutionDetail(request));
    }

    @PostMapping("/institution/submit-feedback")
    @Operation(summary = "机构端提交反馈")
    public Result<String> submitFeedback(@RequestBody WarnNoticeFeedbackSubmitDto request) {
        return new Result<>(warnNoticeService.submitFeedback(request));
    }

    @GetMapping("/institution/searchCCInfo")
    @Operation(summary = "获取抄送对象范围")
    public ListResult<String> searchCCInfo() {
        return new ListResult<>(warnNoticeService.searchCCInfo());
    }

    @PostMapping("/institution/forward")
    @Operation(summary = "核心机构人员转发操作")
    public Result<String> forward(@RequestBody WarnNoticeSendDto request) {
        return new Result<>(warnNoticeService.forward(request));
    }

    @PostMapping("/institution/audit")
    @Operation(summary = "核心机构人员审核操作")
    public Result<String> orgAudit(@RequestBody WarnNoticeAuditDto request) {
        return new Result<>(warnNoticeService.orgAudit(request));
    }

}
