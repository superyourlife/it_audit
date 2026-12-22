package com.szkingdom.module.dataReport.http;

import com.szkingdom.koca.core.protocol.ListResult;
import com.szkingdom.koca.core.protocol.Result;
import com.szkingdom.module.dataReport.http.vo.HttpReport.*;
import com.szkingdom.module.dataReport.service.impl.HttpReportService;
import com.szkingdom.module.dataReport.util.DocUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/data-report/http")
@RequiredArgsConstructor
@Tag(name = "HTTP 数据报送与下载")
public class HttpReportController {
    private final HttpReportService service;

    @PostMapping("/forms/dictionaries")
    @Operation(summary = "按表单查询本机构适用的字典选项")
    public ListResult<Option> dictionaries(@RequestBody DictionaryQuery request) {
        return new ListResult<>(service.dictionaries(request));
    }

    @PostMapping("/tasks/reportable")
    @Operation(summary = "查询可报送任务")
    public ListResult<Reportable> reportable(@RequestBody Mobile request) {
        return new ListResult<>(service.reportable(request.mobileTel()));
    }

    @PostMapping("/tasks/downloadable")
    @Operation(summary = "查询可下载任务的最新版本")
    public ListResult<Downloadable> downloadable(@RequestBody Mobile request) {
        return new ListResult<>(service.downloadable(request.mobileTel()));
    }

    @PostMapping("/forms/saveDraft")
    @Operation(summary = "批量校验并保存一个草稿版本")
    public Result<Draft> saveDraft(@RequestBody Save request) throws Exception {
        return new Result<>(service.saveDraft(request));
    }

    @ExceptionHandler(InvalidFormsException.class)
    public Result<Problems> invalidForms(InvalidFormsException failure) {
        Result<Problems> result = Result.fail("200001", failure.getMessage());
        result.setBody(new Problems(failure.getErrors()));
        return result;
    }

    @PostMapping("/forms/download")
    @Operation(summary = "下载指定任务的最新版本")
    public ResponseEntity<byte[]> download(@RequestBody Download request) throws Exception {
        return DocUtil.buildDownloadResponse(service.download(request));
    }
}
