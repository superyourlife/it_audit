package com.szkingdom.module.safeManage.controller;

import com.szkingdom.koca.core.protocol.MapResult;
import com.szkingdom.koca.core.protocol.PageListResult;
import com.szkingdom.koca.core.protocol.Result;
import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.safeManage.model.AppSecurityCertification;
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
@RequestMapping("/api/safe-manage/certification")
@Tag(name = "APP安全-认证数据")
public class AppSecurityCertificationController {
    private final AppSecurityService service;

    @PostMapping("/page")
    @Operation(summary = "认证数据分页查询")
    public PageListResult<AppSecurityCertification> page(@RequestBody(required = false) AppSecurityCertificationPageRequest request) {
        return new PageListResult<>(service.queryCertification(request));
    }

    @PostMapping("/detail")
    @Operation(summary = "认证数据详情")
    public Result<AppSecurityCertification> detail(@RequestBody AppSecurityIdRequest request) {
        return new Result<>(service.certificationDetail(request.getId()));
    }

    @PostMapping("/update")
    @Operation(summary = "编辑认证数据")
    public Result<String> update(@RequestBody AppSecurityCertificationSaveRequest request) {
        return new Result<>(service.updateCertification(request));
    }

    @PostMapping("/delete")
    @Operation(summary = "删除认证数据")
    public Result<String> delete(@RequestBody AppSecurityIdRequest request) {
        service.deleteCertification(request.getId());
        return new Result<>("success");
    }

    @PostMapping(value = "/import", consumes = "multipart/form-data")
    @Operation(summary = "全量覆盖导入认证数据", description = "先校验整份文件，成功后事务替换旧名单；不去重")
    public Result<AppSecurityImportResult> importData(@RequestParam("file") MultipartFile file) {
        return new Result<>(service.importCertification(file));
    }

    @PostMapping("/import-template")
    @Operation(summary = "下载认证数据导入模板")
    public ResponseEntity<byte[]> template() {
        return DocUtil.buildDownloadResponse(service.certificationTemplate());
    }

    @PostMapping("/export")
    @Operation(summary = "导出筛选条件下的全部认证数据", description = "导出表头以原型页面为准，不受分页影响")
    public ResponseEntity<byte[]> export(@RequestBody(required = false) AppSecurityCertificationPageRequest request) {
        return DocUtil.buildDownloadResponse(service.exportCertification(request));
    }

    @PostMapping("/summary")
    @Operation(summary = "认证数据总量及最后成功导入时间")
    public Result<AppSecurityDatasetSummary> summary() {
        return new Result<>(service.certificationSummary());
    }

    @PostMapping("/bureaus")
    @Operation(summary = "查询认证数据中的所属证监局下拉选项")
    public Result<List<String>> bureaus() {
        return new Result<>(service.certificationBureaus());
    }
}
