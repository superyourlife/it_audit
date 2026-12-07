/*
 * <p>文件名称: WorkbenchController.java</p>
 * <p>项目描述: KOCA 金证云原生平台 1.0</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.module.workbench.controller;

import com.szkingdom.koca.core.protocol.ListResult;
import com.szkingdom.koca.core.protocol.Result;
import com.szkingdom.module.workbench.constant.WorkbenchConstants;
import com.szkingdom.module.workbench.service.WorkbenchService;
import com.szkingdom.module.workbench.vo.response.WorkbenchModuleStatusVo;
import com.szkingdom.module.workbench.vo.response.WorkbenchTechnologyAssetSummaryVo;
import com.szkingdom.module.workbench.vo.response.WorkbenchVulnerabilitySummaryVo;
import com.szkingdom.module.workbench.vo.response.WorkbenchWarningNoticeTypeSummaryVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * 工作台接口。
 */
@RestController
@RequiredArgsConstructor
@RequestMapping(WorkbenchConstants.API_PREFIX)
@Tag(name = "工作台", description = "监管端与机构端工作台聚合接口")
public class WorkbenchController {

    private final WorkbenchService workbenchService;

    /**
     * 查询工作台模块初始化状态。
     *
     * @return 工作台模块状态
     */
    @GetMapping("/status")
    @Operation(summary = "查询工作台模块初始化状态")
    public Result<WorkbenchModuleStatusVo> queryModuleStatus() {
        // 模块状态由 Service 统一组装，Controller 只负责协议转换。
        return new Result<>(workbenchService.queryModuleStatus());
    }

    /**
     * 查询行业专用软件漏洞库汇总数据。
     *
     * @return 漏洞库汇总数据
     */
    @PostMapping("/vulnerability/summary")
    @Operation(summary = "查询行业专用软件漏洞库汇总")
    public Result<WorkbenchVulnerabilitySummaryVo> queryVulnerabilitySummary() {
        // 权限校验与聚合口径统一由 Service 处理，Controller 只负责协议转换。
        return new Result<>(workbenchService.queryVulnerabilitySummary());
    }

    /**
     * 查询工作台通报预警类型统计。
     *
     * @return 固定顺序的通报类型统计列表
     */
    @PostMapping("/warning-notice/type-summary")
    @Operation(summary = "查询工作台通报预警类型统计")
    public ListResult<WorkbenchWarningNoticeTypeSummaryVo> queryWarningNoticeTypeSummary() {
        // 权限校验、数据范围与固定类型补零统一由 Service 处理。
        return new ListResult<>(workbenchService.queryWarningNoticeTypeSummary());
    }

    /**
     * 查询行业科技资产底数概览。
     *
     * @return 行业科技资产底数汇总数据
     */
    @PostMapping("/technology-asset/summary")
    @Operation(summary = "查询行业科技资产底数概览")
    public Result<WorkbenchTechnologyAssetSummaryVo> queryTechnologyAssetSummary() {
        // 权限校验与多数据源汇总口径统一由 Service 处理。
        return new Result<>(workbenchService.queryTechnologyAssetSummary());
    }
}
