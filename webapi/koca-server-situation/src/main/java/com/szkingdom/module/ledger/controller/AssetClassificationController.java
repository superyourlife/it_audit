package com.szkingdom.module.ledger.controller;

import com.szkingdom.koca.core.protocol.Result;
import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.ledger.asset.AssetClassificationModels.*;
import com.szkingdom.module.ledger.asset.AssetClassificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/ledger/asset-classification")
@Tag(name = "资产分类统计")
public class AssetClassificationController {
    private final AssetClassificationService service;
    @PostMapping("/catalog") @Operation(summary = "展示分类、页签、授权范围可用年度")
    public Result<Catalog> catalog() { return new Result<>(service.catalog()); }
    @PostMapping("/metadata") @Operation(summary = "当前后台指标列、筛选项和统计图定义")
    public Result<Metadata> metadata(@RequestBody Query query) { return new Result<>(service.metadata(query)); }
    @PostMapping("/filters") @Operation(summary = "批量获取标准筛选字典及基础资料，不扫描业务KV")
    public Result<FilterDefinitions> filters(@RequestBody Query query) { return new Result<>(service.filterDefinitions(query)); }
    @PostMapping("/page") @Operation(summary = "按真实业务记录分页")
    public Result<Page> page(@RequestBody Query query) { return new Result<>(service.page(query)); }
    @PostMapping("/statistics") @Operation(summary = "独立查询完整筛选范围的图表统计")
    public Result<Statistics> statistics(@RequestBody Query query) { return new Result<>(service.statistics(query)); }
    @PostMapping("/options") @Operation(summary = "标准筛选候选名称，兼容旧入口")
    public Result<List<String>> options(@RequestBody Query query, @RequestParam String code) { return new Result<>(service.options(query, code)); }
    @PostMapping("/detail") @Operation(summary = "同年度同版本业务记录及复杂嵌套明细")
    public Result<Row> detail(@RequestBody Query query) { return new Result<>(service.detail(query)); }
    @PostMapping("/export") @Operation(summary = "按可见列与当前排序导出全部筛选结果Excel")
    public ResponseEntity<byte[]> export(@RequestBody Query query) { return DocUtil.buildDownloadResponse(service.export(query)); }
}
