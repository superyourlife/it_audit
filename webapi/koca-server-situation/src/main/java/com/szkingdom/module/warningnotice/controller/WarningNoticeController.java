package com.szkingdom.module.warningnotice.controller;

import com.szkingdom.koca.core.protocol.PageListResult;
import com.szkingdom.koca.core.protocol.Result;
import com.szkingdom.module.warningnotice.model.WarningNoticeOrg;
import com.szkingdom.module.warningnotice.service.WarningNoticeService;
import com.szkingdom.module.warningnotice.vo.request.*;
import com.szkingdom.module.warningnotice.vo.response.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/warning-notice")
@Tag(name = "预警通报管理", description = "监管端发布跟踪审核与机构端反馈闭环接口")
public class WarningNoticeController {

    private final WarningNoticeService warningNoticeService;

    /**
     * 监管端分页查询通报列表，展示下发、反馈和审核整体进度。
     */
    @PostMapping("/regulator/page")
    @Operation(summary = "监管端通报列表分页")
    public PageListResult<NoticeListVo> queryRegulatorPage(@RequestBody NoticePageRequest request) {
        return new PageListResult<>(warningNoticeService.queryRegulatorPage(request));
    }

    /**
     * 监管端查询通报列表顶部统计，统计口径与列表筛选一致且不受分页影响。
     */
    @PostMapping("/regulator/summary")
    @Operation(summary = "监管端通报列表统计")
    public Result<NoticeSummaryVo> queryRegulatorSummary(@RequestBody NoticePageRequest request) {
        return new Result<>(warningNoticeService.queryRegulatorSummary(request));
    }

    /**
     * 监管端保存通报草稿，草稿不下发机构且不启动流程。
     */
    @PostMapping("/regulator/save-draft")
    @Operation(summary = "保存通报草稿")
    public Result<String> saveDraft(@RequestBody NoticeSaveRequest request) {
        return new Result<>(warningNoticeService.saveDraft(request));
    }

    /**
     * 监管端发布通报，按机构生成接收明细并启动独立流程实例。
     */
    @PostMapping("/regulator/publish")
    @Operation(summary = "发布通报")
    public Result<NoticePublishResultVo> publish(@RequestBody NoticeSaveRequest request) {
        return new Result<>(warningNoticeService.publish(request));
    }

    /**
     * 监管端查询通报详情，包括机构接收、反馈和附件信息。
     */
    @PostMapping("/regulator/detail")
    @Operation(summary = "监管端通报详情")
    public Result<NoticeDetailVo> regulatorDetail(@RequestBody IdRequest request) {
        return new Result<>(warningNoticeService.detail(request.getNoticeId()));
    }

    /**
     * 监管端删除未发布草稿及其关联附件。
     */
    @PostMapping("/regulator/delete-draft")
    @Operation(summary = "删除草稿")
    public Result<String> deleteDraft(@RequestBody IdRequest request) {
        warningNoticeService.deleteDraft(request.getNoticeId());
        return new Result<>("success");
    }

    /**
     * 监管端记录催办信息，当前仅存储催办次数和时间。
     */
    @PostMapping("/regulator/urge")
    @Operation(summary = "催办未反馈机构")
    public Result<String> urge(@RequestBody UrgeRequest request) {
        warningNoticeService.urge(request);
        return new Result<>("success");
    }

    /**
     * 监管端一键转发通报，复用发布逻辑重新生成机构接收明细。
     */
    @PostMapping("/regulator/forward")
    @Operation(summary = "一键转发")
    public Result<NoticePublishResultVo> forward(@RequestBody NoticeSaveRequest request) {
        return new Result<>(warningNoticeService.publish(request));
    }

    /**
     * 监管端分页查询机构提交的反馈审核列表。
     */
    @PostMapping("/regulator/audit/page")
    @Operation(summary = "预警报送审核分页")
    public PageListResult<AuditListVo> queryAuditPage(@RequestBody AuditPageRequest request) {
        return new PageListResult<>(warningNoticeService.queryAuditPage(request));
    }

    /**
     * 监管端提交审核结论，通过时完成流程，退回时回到机构处理节点。
     */
    @PostMapping("/regulator/audit/submit")
    @Operation(summary = "审核通过或退回")
    public Result<String> submitAudit(@RequestBody AuditSubmitRequest request) {
        warningNoticeService.submitAudit(request);
        return new Result<>("success");
    }

    /**
     * 监管端分页查询当前用户维护的机构分组。
     */
    @PostMapping("/regulator/group/page")
    @Operation(summary = "机构分组分页")
    public PageListResult<GroupListVo> queryGroupPage(@RequestBody GroupPageRequest request) {
        return warningNoticeService.queryGroupPage(request);
    }

    /**
     * 监管端保存机构分组和分组机构明细。
     */
    @PostMapping("/regulator/group/save")
    @Operation(summary = "保存机构分组")
    public Result<String> saveGroup(@RequestBody GroupSaveRequest request) {
        return new Result<>(warningNoticeService.saveGroup(request));
    }

    /**
     * 监管端查询机构分组详情。
     */
    @PostMapping("/regulator/group/detail")
    @Operation(summary = "机构分组详情")
    public Result<GroupDetailVo> groupDetail(@RequestBody IdRequest request) {
        return new Result<>(warningNoticeService.groupDetail(request.getGroupId()));
    }

    /**
     * 监管端删除当前用户拥有的机构分组。
     */
    @PostMapping("/regulator/group/delete")
    @Operation(summary = "删除机构分组")
    public Result<String> deleteGroup(@RequestBody IdRequest request) {
        warningNoticeService.deleteGroup(request.getGroupId());
        return new Result<>("success");
    }

    /**
     * 下载机构分组导入模板。
     * <p>模板文件放在 classpath:/template 下，前端导入 Excel 时按机构编码、机构名称、机构类型三列解析。</p>
     */
    @GetMapping("/regulator/group/import-template")
    @Operation(summary = "下载机构分组导入模板")
    public ResponseEntity<Resource> downloadGroupImportTemplate() {
        Resource resource = new ClassPathResource("template/warning_notice_org_group_template.xlsx");
        String fileName = URLEncoder.encode("机构分组导入模板.xlsx", StandardCharsets.UTF_8).replace("+", "%20");
        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"))
            // 前端下载适配器按 filename= 提取并 decodeURIComponent，因此这里直接返回编码后的中文文件名。
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + fileName)
            .body(resource);
    }

    /**
     * 机构端分页查询当前机构收到的通报。
     */
    @PostMapping("/institution/page")
    @Operation(summary = "机构端我的通报分页")
    public PageListResult<ReceiptListVo> queryInstitutionPage(@RequestBody FeedbackPageRequest request) {
        return new PageListResult<>(warningNoticeService.queryInstitutionPage(request));
    }

    /**
     * 机构端查询通报详情并标记已读。
     */
    @PostMapping("/institution/detail")
    @Operation(summary = "机构端通报详情")
    public Result<NoticeDetailVo> institutionDetail(@RequestBody IdRequest request) {
        return new Result<>(warningNoticeService.institutionDetail(request.getReceiptId(), request.getOrgCode()));
    }

    /**
     * 机构端保存处置反馈草稿，不推进流程。
     */
    @PostMapping("/institution/save-feedback-draft")
    @Operation(summary = "机构端保存反馈草稿")
    public Result<String> saveFeedbackDraft(@RequestBody FeedbackSaveRequest request) {
        return new Result<>(warningNoticeService.saveFeedbackDraft(request));
    }

    /**
     * 机构端提交处置反馈，并推进流程至监管审核。
     */
    @PostMapping("/institution/submit-feedback")
    @Operation(summary = "机构端提交反馈")
    public Result<String> submitFeedback(@RequestBody FeedbackSaveRequest request) {
        return new Result<>(warningNoticeService.submitFeedback(request));
    }

    /**
     * 机构端分页查询当前机构的反馈历史。
     */
    @PostMapping("/institution/history/page")
    @Operation(summary = "机构端反馈记录分页")
    public PageListResult<AuditListVo> queryFeedbackHistory(@RequestBody AuditPageRequest request) {
        return new PageListResult<>(warningNoticeService.queryFeedbackHistory(request));
    }

    /**
     * 搜索机构基础数据，供下发对象选择和机构分组维护使用。
     */
    @PostMapping("/org/search")
    @Operation(summary = "搜索机构")
    public PageListResult<WarningNoticeOrg> searchOrg(@RequestBody OrgSearchRequest request) {
        return new PageListResult<>(warningNoticeService.searchOrg(request));
    }
}
