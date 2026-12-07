package com.szkingdom.module.workbench.controller;

import com.szkingdom.koca.core.protocol.Result;
import com.szkingdom.koca.core.protocol.ListResult;
import com.szkingdom.module.workbench.constant.WorkbenchConstants;
import com.szkingdom.module.workbench.service.WorkbenchOverviewService;
import com.szkingdom.module.workbench.vo.response.WorkbenchOverviewVo.*;
import com.szkingdom.module.workNotice.vo.response.WorkNoticeListVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping(WorkbenchConstants.API_PREFIX)
@Tag(name = "中证工作台概览")
public class WorkbenchOverviewController {
    private final WorkbenchOverviewService service;

    @PostMapping("/warning-notice/overview")
    @Operation(summary = "全系统通报分类累计统计及最新四条通报")
    public Result<WarningOverview> warnings() { return new Result<>(service.warnings()); }

    @PostMapping("/analytics/overview")
    @Operation(summary = "全部机构近30天、前30天、每日趋势及今日埋点统计")
    public Result<AnalyticsOverview> analytics() { return new Result<>(service.analytics()); }

    @PostMapping("/fill-notice/overview")
    @Operation(summary = "全系统最新六条填报通知")
    public ListResult<WorkNoticeListVo> fillNotices() { return new ListResult<>(service.fillNotices()); }
}
