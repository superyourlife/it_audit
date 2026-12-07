package com.szkingdom.module.safeManage.controller;

import com.szkingdom.koca.core.protocol.PageListResult;
import com.szkingdom.koca.core.protocol.Result;
import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.safeManage.model.AppSecurityNews;
import com.szkingdom.module.safeManage.service.AppSecurityService;
import com.szkingdom.module.safeManage.vo.request.AppSecurityIdRequest;
import com.szkingdom.module.safeManage.vo.request.AppSecurityNewsPageRequest;
import com.szkingdom.module.safeManage.vo.request.AppSecurityNewsSaveRequest;
import com.szkingdom.module.safeManage.vo.response.AppSecurityImportResult;
import com.szkingdom.module.safeManage.vo.response.AppSecurityNewsDetail;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/safe-manage/news")
@Tag(name = "APP安全-信息资讯")
public class AppSecurityNewsController {
    private final AppSecurityService service;

    @PostMapping("/page")
    @Operation(summary = "信息资讯分页查询")
    public PageListResult<AppSecurityNews> page(@RequestBody(required = false) AppSecurityNewsPageRequest request) {
        return new PageListResult<>(service.queryNews(request));
    }

    @PostMapping("/detail")
    @Operation(summary = "信息资讯详情")
    public Result<AppSecurityNewsDetail> detail(@RequestBody AppSecurityIdRequest request) {
        return new Result<>(service.newsDetail(request.getId()));
    }

    @PostMapping("/update")
    @Operation(summary = "编辑信息资讯")
    public Result<String> update(@RequestBody AppSecurityNewsSaveRequest request) {
        return new Result<>(service.updateNews(request));
    }

    @PostMapping("/delete")
    @Operation(summary = "删除信息资讯")
    public Result<String> delete(@RequestBody AppSecurityIdRequest request) {
        service.deleteNews(request.getId());
        return new Result<>("success");
    }

    @PostMapping("/save")
    @Operation(summary = "新增资讯并直接发布，无审批流程")
    public Result<String> save(@RequestBody AppSecurityNewsSaveRequest request) {
        return new Result<>(service.saveNews(request));
    }

    @PostMapping(value = "/导入", consumes = "multipart/form-data")
    public Result<AppSecurityImportResult> importData(@RequestParam("file") MultipartFile file) {
        return new Result<>(service.importNews(file));
    }

    @PostMapping("/下载导入模板")
    public ResponseEntity<byte[]> template() {
        return DocUtil.buildDownloadResponse(service.newsTemplate());
    }

    @PostMapping("/导出")
    public ResponseEntity<byte[]> export(@RequestBody(required = false) AppSecurityNewsPageRequest request) {
        return DocUtil.buildDownloadResponse(service.exportNews(request));
    }
}
