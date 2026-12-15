/*
 * <p>文件名称: WorkbenchDao.java</p>
 * <p>项目描述: KOCA 金证云原生平台 1.0</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.module.workbench.dao;

import com.szkingdom.module.workbench.vo.response.WorkbenchVulnerabilitySummaryVo;
import com.szkingdom.module.workbench.vo.response.WorkbenchTechnologyAssetSummaryVo;
import com.szkingdom.module.workbench.vo.response.WorkbenchWarningNoticeTypeSummaryVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 工作台数据访问接口。
 */
public interface WorkbenchDao {

    /**
     * 查询行业专用软件漏洞库汇总数据。
     *
     * @return 漏洞库汇总数据
     */
    WorkbenchVulnerabilitySummaryVo selectVulnerabilitySummary();

    /**
     * 按发布范围统计已发布通报类型。
     *
     * @param publisherAgencyName 证监局辖区名称；为空时统计科技司全量数据
     * @return 各通报类型数量
     */
    List<WorkbenchWarningNoticeTypeSummaryVo> selectWarningNoticeTypeSummary(
        @Param("publisherAgencyName") String publisherAgencyName, @Param("statuses") List<String> statuses);

    /**
     * 查询机构档案和关基机构数量。
     *
     * @param csrcRegionName 证监局辖区名称；为空时统计全量
     * @return 机构档案和关基机构数量
     */
    WorkbenchTechnologyAssetSummaryVo selectOrganizationSummary(
        @Param("csrcRegionName") String csrcRegionName);

    /**
     * 查询年报中的人员、投入和科技资产数量。
     *
     * @param csrcRegionName 证监局辖区名称；为空时统计全量
     * @return 人员和科技资产汇总数据
     */
    WorkbenchTechnologyAssetSummaryVo selectIndicatorAssetSummary(
        @Param("csrcRegionName") String csrcRegionName);

    /**
     * 查询去重后的 APP 数量。
     *
     * @param bureauName 证监局名称；为空时统计全量
     * @return APP 数量
     */
    Long selectAppCount(@Param("bureauName") String bureauName);
}
