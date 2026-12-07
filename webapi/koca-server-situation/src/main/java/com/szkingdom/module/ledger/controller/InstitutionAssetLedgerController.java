package com.szkingdom.module.ledger.controller;

import com.szkingdom.koca.core.protocol.PageListResult;
import com.szkingdom.koca.core.protocol.Result;
import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.ledger.service.InstitutionAssetLedgerService;
import com.szkingdom.module.ledger.vo.request.InstitutionAssetLedgerPageRequest;
import com.szkingdom.module.ledger.vo.request.InstitutionAssetLedgerQueryRequest;
import com.szkingdom.module.ledger.vo.response.InstitutionAssetLedgerVo;
import com.szkingdom.module.ledger.vo.response.LedgerFilterOptionsVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ledger/institution-asset")
@Tag(name = "机构资产台账", description = "机构资产台账查询与导出接口")
public class InstitutionAssetLedgerController {

    private final InstitutionAssetLedgerService institutionAssetLedgerService;

    @PostMapping("/page")
    @Operation(summary = "机构资产台账分页查询")
    public PageListResult<InstitutionAssetLedgerVo> page(@RequestBody InstitutionAssetLedgerPageRequest request) {
        return new PageListResult<>(institutionAssetLedgerService.queryPage(request));
    }

    @PostMapping("/export")
    @Operation(summary = "导出机构资产台账")
    public ResponseEntity<byte[]> export(@RequestBody InstitutionAssetLedgerQueryRequest request) {
        return DocUtil.buildDownloadResponse(institutionAssetLedgerService.export(request));
    }

    @PostMapping("/filter-options")
    @Operation(summary = "机构台账公共检索下拉选项")
    public Result<LedgerFilterOptionsVo> filterOptions() {
        return new Result<>(institutionAssetLedgerService.filterOptions());
    }
}
