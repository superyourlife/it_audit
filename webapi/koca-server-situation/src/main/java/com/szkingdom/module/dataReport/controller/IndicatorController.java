package com.szkingdom.module.dataReport.controller;

import com.szkingdom.koca.core.protocol.ListResult;
import com.szkingdom.module.dataReport.dto.IndicatorQueryDTO;
import com.szkingdom.module.dataReport.service.IndicatorService;
import com.szkingdom.module.dataReport.vo.response.IndicatorQueryVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/data-report")
@Tag(name = "指标码值数据接口", description = "查询、保存指标数据接口")
public class IndicatorController {

    @Autowired
    private IndicatorService indicatorService;

    @PostMapping("/query")
    @Operation(summary = "获取指标信息")
    public ListResult<IndicatorQueryVo> orgAudit(@RequestBody IndicatorQueryDTO request) {
        return new ListResult<>(indicatorService.query(request));
    }
}