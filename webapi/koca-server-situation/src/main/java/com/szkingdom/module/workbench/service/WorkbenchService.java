/*
 * <p>文件名称: WorkbenchService.java</p>
 * <p>项目描述: KOCA 金证云原生平台 1.0</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.module.workbench.service;

import com.szkingdom.module.workbench.vo.response.WorkbenchModuleStatusVo;
import com.szkingdom.module.workbench.vo.response.WorkbenchTechnologyAssetSummaryVo;
import com.szkingdom.module.workbench.vo.response.WorkbenchWarningNoticeTypeSummaryVo;
import com.szkingdom.module.workbench.vo.response.WorkbenchVulnerabilitySummaryVo;

import java.util.List;

/**
 * 工作台业务服务。
 */
public interface WorkbenchService {

    /**
     * 查询工作台模块初始化状态。
     *
     * @return 工作台模块状态
     */
    WorkbenchModuleStatusVo queryModuleStatus();

    /**
     * 查询行业专用软件漏洞库汇总数据。
     *
     * @return 漏洞库汇总数据
     */
    WorkbenchVulnerabilitySummaryVo queryVulnerabilitySummary();

    /**
     * 查询工作台通报预警类型统计。
     *
     * @return 固定顺序的通报类型统计列表
     */
    List<WorkbenchWarningNoticeTypeSummaryVo> queryWarningNoticeTypeSummary();

    /**
     * 查询行业科技资产底数概览。
     *
     * @return 行业科技资产底数汇总数据
     */
    WorkbenchTechnologyAssetSummaryVo queryTechnologyAssetSummary();
}
