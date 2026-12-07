package com.szkingdom.module.operationStatistics.controller;

import com.szkingdom.koca.core.protocol.Result;
import com.szkingdom.module.operationStatistics.service.OperationStatisticsService;
import com.szkingdom.module.operationStatistics.vo.OperationStatisticsQuery;
import com.szkingdom.module.operationStatistics.vo.OperationStatisticsVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/operation-statistics")
@Tag(name = "操作埋点统计")
public class OperationStatisticsController {
    private final OperationStatisticsService service;

    @PostMapping("/summary")
    @Operation(summary = "按月份区间及机构范围汇总操作埋点指标")
    public Result<OperationStatisticsVo> summary(@RequestBody OperationStatisticsQuery query) {
        return new Result<>(service.query(query));
    }
}
