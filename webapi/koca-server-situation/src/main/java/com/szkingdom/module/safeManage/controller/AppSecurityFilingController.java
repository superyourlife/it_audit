package com.szkingdom.module.safeManage.controller;

import com.szkingdom.koca.core.protocol.MapResult;
import com.szkingdom.koca.core.protocol.PageListResult;
import com.szkingdom.koca.core.protocol.Result;
import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.safeManage.model.AppSecurityFiling;
import com.szkingdom.module.safeManage.service.AppSecurityService;
import com.szkingdom.module.safeManage.vo.request.*;
import com.szkingdom.module.safeManage.vo.response.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/safe-manage/filing")
@Tag(name = "APP安全-备案数据")
public class AppSecurityFilingController {
    private final AppSecurityService service;

    @PostMapping("/page")
    @Operation(summary = "备案数据分页查询")
    public PageListResult<AppSecurityFiling> page(@RequestBody(required = false) AppSecurityFilingPageRequest request) {
        return new PageListResult<>(service.queryFiling(request));
    }

    @PostMapping("/detail")
    @Operation(summary = "备案数据详情")
    public Result<AppSecurityFiling> detail(@RequestBody AppSecurityIdRequest request) {
        return new Result<>(service.filingDetail(request.getId()));
    }

    @PostMapping("/update")
    @Operation(summary = "编辑备案数据")
    public Result<String> update(@RequestBody AppSecurityFilingSaveRequest request) {
        return new Result<>(service.updateFiling(request));
    }

    @PostMapping("/delete")
    @Operation(summary = "删除备案数据")
    public Result<String> delete(@RequestBody AppSecurityIdRequest request) {
        service.deleteFiling(request.getId());
        return new Result<>("success");
    }

    @PostMapping(value = "/import", consumes = "multipart/form-data")
    @Operation(summary = "全量覆盖导入备案数据", description = "同名App公共业务字段须一致，校验通过后合并去重平台并替换旧名单；返回合并后条数")
    public Result<AppSecurityImportResult> importData(@RequestParam("file") MultipartFile file) {
        return new Result<>(service.importFiling(file));
    }

    @PostMapping("/import-template")
    @Operation(summary = "下载备案数据导入模板")
    public ResponseEntity<byte[]> template() {
        return DocUtil.buildDownloadResponse(service.filingTemplate());
    }

    @PostMapping("/export")
    @Operation(summary = "导出筛选条件下的全部备案数据", description = "不受分页影响；多平台记录按平台拆行，便于重新导入")
    public ResponseEntity<byte[]> export(@RequestBody(required = false) AppSecurityFilingPageRequest request) {
        return DocUtil.buildDownloadResponse(service.exportFiling(request));
    }

    @PostMapping("/summary")
    @Operation(summary = "备案数据总量及最后成功导入时间")
    public Result<AppSecurityDatasetSummary> summary() {
        return new Result<>(service.filingSummary());
    }

    @PostMapping("/bureaus")
    @Operation(summary = "查询备案数据中的所属证监局下拉选项")
    public Result<List<String>> bureaus() {
        return new Result<>(service.filingBureaus());
    }

    @PostMapping("/suggestions")
    @Operation(summary = "机构名称及所属证监局输入联想")
    public MapResult<String, List<String>> suggestions(@RequestBody(required = false) AppSecuritySuggestionRequest request) {
        return new MapResult<>(service.filingSuggestions(request == null ? null : request.getKeyword()));
    }
}
