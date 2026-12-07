package com.szkingdom.module.workNotice.controller;

import com.szkingdom.koca.core.protocol.PageListResult;
import com.szkingdom.koca.core.protocol.Result;
import com.szkingdom.module.workNotice.service.WorkNoticeService;
import com.szkingdom.module.workNotice.vo.request.*;
import com.szkingdom.module.workNotice.vo.response.WorkNoticeDetailVo;
import com.szkingdom.module.workNotice.vo.response.WorkNoticeListVo;
import com.szkingdom.module.workNotice.vo.response.WorkNoticeOrgVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/work-notice")
@Tag(name = "数据填报通知管理", description = "监管端通知下发催办与机构端通知查收接口")
public class WorkNoticeController {

    private final WorkNoticeService workNoticeService;

    @PostMapping("/regulator/page")
    @Operation(summary = "监管端通知列表分页")
    public PageListResult<WorkNoticeListVo> queryRegulatorPage(@RequestBody WorkNoticePageRequest request) {
        return new PageListResult<>(workNoticeService.queryRegulatorPage(request));
    }

    @PostMapping("/regulator/detail")
    @Operation(summary = "监管端通知详情")
    public Result<WorkNoticeDetailVo> regulatorDetail(@RequestBody WorkNoticeDetailRequest request) {
        return new Result<>(workNoticeService.regulatorDetail(request.getNoticeId()));
    }

    @PostMapping("/regulator/org/page")
    @Operation(summary = "监管端通知下发对象分页")
    public PageListResult<WorkNoticeOrgVo> queryRegulatorOrgPage(@RequestBody WorkNoticeOrgPageRequest request) {
        return new PageListResult<>(workNoticeService.queryRegulatorOrgPage(request));
    }

    @PostMapping("/regulator/save")
    @Operation(summary = "新建或更新通知并生成机构通知明细")
    public Result<String> saveNotice(@RequestBody WorkNoticeSaveRequest request) {
        return new Result<>(workNoticeService.saveNotice(request));
    }

    @PostMapping("/regulator/urge")
    @Operation(summary = "监管端催办通知")
    public Result<String> urge(@RequestBody WorkNoticeUrgeRequest request) {
        workNoticeService.urge(request);
        return new Result<>("success");
    }

    @PostMapping("/regulator/seal")
    @Operation(summary = "监管端封板操作")
    public Result<String> seal(@RequestBody WorkNoticeUrgeRequest request) {
        workNoticeService.seal(request);
        return new Result<>("success");
    }

    @PostMapping("/institution/page")
    @Operation(summary = "机构端通知列表分页")
    public PageListResult<WorkNoticeListVo> queryInstitutionPage(@RequestBody WorkNoticeInstitutionPageRequest request) {
        return new PageListResult<>(workNoticeService.queryInstitutionPage(request));
    }

    @PostMapping("/institution/detail")
    @Operation(summary = "机构端通知详情并写已读时间")
    public Result<WorkNoticeDetailVo> institutionDetail(@RequestBody WorkNoticeDetailRequest request) {
        return new Result<>(workNoticeService.institutionDetail(request));
    }

}
