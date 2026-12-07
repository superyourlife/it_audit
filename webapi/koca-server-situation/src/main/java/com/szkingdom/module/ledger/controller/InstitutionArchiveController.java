package com.szkingdom.module.ledger.controller;

import com.szkingdom.koca.core.protocol.ListResult;
import com.szkingdom.koca.core.protocol.PageListResult;
import com.szkingdom.koca.core.protocol.Result;
import com.szkingdom.module.ledger.service.InstitutionArchiveService;
import com.szkingdom.module.ledger.vo.request.InstitutionArchivePageRequest;
import com.szkingdom.module.ledger.vo.response.InstitutionArchiveFilterOptionVo;
import com.szkingdom.module.ledger.vo.response.InstitutionArchiveIndicatorResultVo;
import com.szkingdom.module.ledger.vo.response.InstitutionArchivePageVo;
import com.szkingdom.module.ledger.vo.response.InstitutionArchiveRowVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ledger/institution-archive")
@Tag(name = "资产分类统计（原机构档案管理）", description = "机构档案数据统计展示接口")
public class InstitutionArchiveController {

    private final InstitutionArchiveService institutionArchiveService;

    @PostMapping("/pages")
    @Operation(summary = "查询机构档案可展示页面")
    public ListResult<InstitutionArchivePageVo> pages() {
        return new ListResult<>(institutionArchiveService.queryPages());
    }

    @PostMapping("/indicators")
    @Operation(summary = "查询机构档案三级指标元数据")
    public Result<InstitutionArchiveIndicatorResultVo> indicators(
            @RequestBody InstitutionArchivePageRequest request) {
        return new Result<>(institutionArchiveService.queryIndicators(request));
    }

    @PostMapping("/filter-options")
    @Operation(summary = "查询机构档案筛选下拉值")
    public Result<List<InstitutionArchiveFilterOptionVo>> filterOptions(
            @RequestBody InstitutionArchivePageRequest request) {
        return new Result<>(institutionArchiveService.queryFilterOptions(request));
    }

    @PostMapping("/latest-year")
    @Operation(summary = "查询当前页面最新报送年度")
    public Result<String> latestYear(@RequestBody InstitutionArchivePageRequest request) {
        return new Result<>(institutionArchiveService.queryLatestReportYear(request));
    }

    @PostMapping("/page")
    @Operation(summary = "查询机构档案数据统计展示明细")
    public PageListResult<InstitutionArchiveRowVo> page(
            @RequestBody InstitutionArchivePageRequest request) {
        return institutionArchiveService.queryPage(request);
    }
}
