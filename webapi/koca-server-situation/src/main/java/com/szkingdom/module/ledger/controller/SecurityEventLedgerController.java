package com.szkingdom.module.ledger.controller;

import com.szkingdom.koca.core.protocol.MapResult;
import com.szkingdom.koca.core.protocol.PageListResult;
import com.szkingdom.koca.core.protocol.Result;
import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.dataReport.vo.response.DictItemInfo;
import com.szkingdom.module.ledger.service.SecurityEventLedgerService;
import com.szkingdom.module.ledger.vo.request.SecurityEventIdRequest;
import com.szkingdom.module.ledger.vo.request.SecurityEventPageRequest;
import com.szkingdom.module.ledger.vo.request.SecurityEventSaveRequest;
import com.szkingdom.module.ledger.vo.response.SecurityEventVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ledger/security-event")
@Tag(name = "信息安全事件台账", description = "信息安全事件台账查询、新增、编辑、删除与导出接口")
public class SecurityEventLedgerController {

    private final SecurityEventLedgerService securityEventLedgerService;

    @PostMapping("/page")
    @Operation(summary = "信息安全事件分页查询")
    public PageListResult<SecurityEventVo> page(@RequestBody SecurityEventPageRequest request) {
        return new PageListResult<>(securityEventLedgerService.queryPage(request));
    }

    @PostMapping("/save")
    @Operation(summary = "新建信息安全事件")
    public Result<String> save(@RequestBody SecurityEventSaveRequest request) {
        return new Result<>(securityEventLedgerService.save(request));
    }

    @PostMapping("/update")
    @Operation(summary = "编辑信息安全事件")
    public Result<String> update(@RequestBody SecurityEventSaveRequest request) {
        return new Result<>(securityEventLedgerService.update(request));
    }

    @PostMapping("/delete")
    @Operation(summary = "删除信息安全事件")
    public Result<String> delete(@RequestBody SecurityEventIdRequest request) {
        securityEventLedgerService.delete(request);
        return new Result<>("success");
    }

    @PostMapping("/batch-delete")
    @Operation(summary = "批量删除信息安全事件")
    public Result<String> batchDelete(@RequestBody SecurityEventIdRequest request) {
        securityEventLedgerService.batchDelete(request);
        return new Result<>("success");
    }

    @PostMapping("/dict")
    @Operation(summary = "信息安全事件字典项")
    public MapResult<String, List<DictItemInfo>> dict() {
        return new MapResult<>(securityEventLedgerService.dict());
    }

    @PostMapping("/export")
    @Operation(summary = "导出信息安全事件")
    public ResponseEntity<byte[]> export(@RequestBody SecurityEventPageRequest request) {
        return DocUtil.buildDownloadResponse(securityEventLedgerService.export(request));
    }
}
