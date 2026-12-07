package com.szkingdom.module.ledger.controller;

import com.szkingdom.koca.core.protocol.PageListResult;
import com.szkingdom.koca.core.protocol.Result;
import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.ledger.service.InternetAssetLedgerService;
import com.szkingdom.module.ledger.vo.request.InternetAssetLedgerPageRequest;
import com.szkingdom.module.ledger.vo.request.InternetAssetLedgerQueryRequest;
import com.szkingdom.module.ledger.vo.response.InternetAssetLedgerVo;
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
@RequestMapping("/api/ledger/internet-asset")
@Tag(name = "机构互联网资产台账", description = "机构互联网出口地址、主域名查询与导出接口")
public class InternetAssetLedgerController {

    private final InternetAssetLedgerService internetAssetLedgerService;

    @PostMapping("/page")
    @Operation(summary = "机构互联网资产台账分页查询")
    public PageListResult<InternetAssetLedgerVo> page(@RequestBody InternetAssetLedgerPageRequest request) {
        return new PageListResult<>(internetAssetLedgerService.queryPage(request));
    }

    @PostMapping("/export")
    @Operation(summary = "导出机构互联网资产台账")
    public ResponseEntity<byte[]> export(@RequestBody InternetAssetLedgerQueryRequest request) {
        return DocUtil.buildDownloadResponse(internetAssetLedgerService.export(request));
    }

    @PostMapping("/detail")
    @Operation(summary = "按年度、机构和资源记录标识查询单条互联网资产详情")
    public Result<InternetAssetLedgerVo> detail(@RequestBody InternetAssetLedgerQueryRequest request) {
        return new Result<>(internetAssetLedgerService.detail(request));
    }
}
