/*
 * <p>文件名称: WorkbenchServiceImpl.java</p>
 * <p>项目描述: KOCA 金证云原生平台 1.0</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.module.workbench.service.impl;

import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.dataReport.service.IndicatorDataService;
import com.szkingdom.module.softwarevulnerability.constant.VulnRoleConstants;
import com.szkingdom.module.softwarevulnerability.util.VulnContext;
import com.szkingdom.module.warnNotice.util.WarnNoticeRules;
import com.szkingdom.module.workbench.constant.WorkbenchConstants;
import com.szkingdom.module.workbench.service.WarningCardStatuses;
import com.szkingdom.module.workbench.dao.WorkbenchDao;
import com.szkingdom.module.workbench.service.WorkbenchService;
import com.szkingdom.module.workbench.vo.response.WorkbenchModuleStatusVo;
import com.szkingdom.module.workbench.vo.response.WorkbenchTechnologyAssetSummaryVo;
import com.szkingdom.module.workbench.vo.response.WorkbenchVulnerabilitySummaryVo;
import com.szkingdom.module.workbench.vo.response.WorkbenchWarningNoticeTypeSummaryVo;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 工作台业务服务实现。
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class WorkbenchServiceImpl implements WorkbenchService {

    /**
     * 工作台通报预警卡片的固定类型及展示顺序。
     */
    private static final List<String> WARNING_NOTICE_TYPES = List.of(
        "NETWORK_RISK",
        "NETWORK_EMERGENCY",
        "THREAT_INTEL",
        "SOFTWARE_VULN",
        "MINISTRY_NOTICE",
        "TRADE_RISK",
        "APP_SECURITY",
        "ZERO_REPORT",
        "OTHER");

    /**
     * 通报类型编码与中文名称映射。
     */
    private static final Map<String, String> WARNING_NOTICE_TYPE_NAMES = Map.of(
        "NETWORK_RISK", "日常网络安全风险",
        "NETWORK_EMERGENCY", "网络安全应急指挥",
        "THREAT_INTEL", "威胁情报",
        "SOFTWARE_VULN", "行业专用软件漏洞",
        "MINISTRY_NOTICE", "其他部委通报事项",
        "TRADE_RISK", "交易运行风险",
        "APP_SECURITY", "APP合规安全",
        "ZERO_REPORT", "重保零报告",
        "OTHER", "其他事项");

    private final WorkbenchDao workbenchDao;
    private final IndicatorDataService indicatorDataService;

    /**
     * 查询工作台模块初始化状态。
     *
     * @return 工作台模块状态
     */
    @Override
    public WorkbenchModuleStatusVo queryModuleStatus() {
        // 第一步：创建强类型的模块状态响应。
        WorkbenchModuleStatusVo statusVo = new WorkbenchModuleStatusVo();

        // 第二步：填充模块标识和初始化状态。
        statusVo.setModuleName(WorkbenchConstants.MODULE_NAME);
        statusVo.setStatus(WorkbenchConstants.STATUS_READY);
        return statusVo;
    }

    /**
     * 查询行业专用软件漏洞库汇总数据。
     *
     * @return 漏洞库汇总数据
     */
    @Override
    public WorkbenchVulnerabilitySummaryVo queryVulnerabilitySummary() {
        // 第一步：校验当前用户具备行业漏洞数据查看权限。
        requireVulnerabilitySummaryViewer();

        // 第二步：实时聚合漏洞库全量历史数据，并按厂商、产品 ID 去重。
        WorkbenchVulnerabilitySummaryVo summary = workbenchDao.selectVulnerabilitySummary();
        return summary == null ? emptyVulnerabilitySummary() : summary;
    }

    /**
     * 查询工作台通报预警类型统计。
     *
     * @return 固定顺序的通报类型统计列表
     */
    @Override
    public List<WorkbenchWarningNoticeTypeSummaryVo> queryWarningNoticeTypeSummary() {
        // 第一步：根据当前登录角色解析查询范围；为空表示科技司全量口径。
        String publisherUnit = resolveWarningNoticePublisherUnit();

        // 第二步：查询当前范围内的已发布通报类型数量。
        List<WorkbenchWarningNoticeTypeSummaryVo> rows =
            workbenchDao.selectWarningNoticeTypeSummary(publisherUnit, WarningCardStatuses.forCurrentUser());

        // 第三步：按固定业务类型顺序组装结果，并补齐没有数据的零值卡片。
        Map<String, Long> countByType = new LinkedHashMap<>();
        for (WorkbenchWarningNoticeTypeSummaryVo row : rows) {
            if (!WARNING_NOTICE_TYPE_NAMES.containsKey(row.getNoticeType())) {
                log.warn("工作台通报统计发现未知通报类型：{}", row.getNoticeType());
                continue;
            }
            countByType.put(row.getNoticeType(), row.getNoticeCount());
        }
        List<WorkbenchWarningNoticeTypeSummaryVo> result = new ArrayList<>(WARNING_NOTICE_TYPES.size());
        for (String noticeType : WARNING_NOTICE_TYPES) {
            WorkbenchWarningNoticeTypeSummaryVo summary = new WorkbenchWarningNoticeTypeSummaryVo();
            summary.setNoticeType(noticeType);
            summary.setNoticeTypeName(WARNING_NOTICE_TYPE_NAMES.get(noticeType));
            summary.setNoticeCount(countByType.getOrDefault(noticeType, 0L));
            result.add(summary);
        }
        return result;
    }

    /**
     * 查询行业科技资产底数概览。
     *
     * @return 行业科技资产底数汇总数据
     */
    @Override
    public WorkbenchTechnologyAssetSummaryVo queryTechnologyAssetSummary() {
        // 第一步：解析当前用户的数据范围，科技司和管理员为空表示全量。
        String region = resolveRegulatorRegion("当前用户无权查看行业科技资产底数");
        String csrcRegionName = region == null ? null : toCsrcRegionName(region);

        // 第二步：查询机构档案和关基机构数量。
        WorkbenchTechnologyAssetSummaryVo organizationSummary =
            workbenchDao.selectOrganizationSummary(csrcRegionName);

        // 第三步：查询最新年报中的科技资产数量；人员和投入按指标值求和。
        // 互联网的指标值落库是密文，不能在 SQL 里求和，查出明文（加密拦截器自动解密）后在 Java 里算。
        WorkbenchTechnologyAssetSummaryVo indicatorSummary =
            workbenchDao.selectIndicatorAssetSummary(csrcRegionName);
        WorkbenchIndicatorSums indicatorSums =
            WorkbenchIndicatorSums.of(workbenchDao.selectIndicatorAssetValues(csrcRegionName));

        // 第四步：查询按应用合并后的 APP 数量。
        Long appCount = workbenchDao.selectAppCount(csrcRegionName);

        // 第五步：合并多个数据源的结果并统一补齐零值。
        WorkbenchTechnologyAssetSummaryVo result = new WorkbenchTechnologyAssetSummaryVo();
        result.setOrgArchiveCount(defaultLong(organizationSummary == null
            ? null : organizationSummary.getOrgArchiveCount()));
        result.setCriticalOrgCount(defaultLong(organizationSummary == null
            ? null : organizationSummary.getCriticalOrgCount()));
        result.setItPersonnelCount(indicatorSums.itPersonnelCount());
        result.setAnnualItInvestmentAmount(indicatorSums.annualItInvestmentAmount());
        result.setImportantSystemCount(defaultLong(indicatorSummary == null
            ? null : indicatorSummary.getImportantSystemCount()));
        result.setDataCenterCount(defaultLong(indicatorSummary == null
            ? null : indicatorSummary.getDataCenterCount()));
        result.setAiModelCount(defaultLong(indicatorSummary == null
            ? null : indicatorSummary.getAiModelCount()));
        result.setAppCount(defaultLong(appCount));
        return result;
    }

    /**
     * 校验行业漏洞汇总查看权限：科技司、证监局或平台管理员。
     */
    private void requireVulnerabilitySummaryViewer() {
        // 第一步：确认当前请求已经登录。
        TrustedPrincipal principal = VulnContext.requirePrincipal();

        // 第二步：平台管理员放行，其余用户仅允许科技司、证监局角色。
        if (AuthContextHolder.isCurrentAdmin(principal)
            || VulnContext.hasAnyRole(principal, VulnRoleConstants.TECH_DEPT, VulnRoleConstants.CSRC_REGION)) {
            return;
        }
        throw new BizException("200001", "当前用户无权查看行业漏洞汇总");
    }

    /**
     * 构造无汇总结果时的零值响应。
     *
     * @return 数量全部为零的汇总数据
     */
    private WorkbenchVulnerabilitySummaryVo emptyVulnerabilitySummary() {
        // 聚合 SQL 使用 COUNT，正常情况下不会返回空对象；这里做防御性兜底。
        WorkbenchVulnerabilitySummaryVo summary = new WorkbenchVulnerabilitySummaryVo();
        summary.setCollectedVulnerabilityCount(0L);
        summary.setInvolvedVendorCount(0L);
        summary.setInvolvedProductCount(0L);
        return summary;
    }

    /**
     * 解析通报统计的数据范围。
     *
     * @return 证监局辖区名称；科技司或管理员返回 null，表示统计全量
     */
    private String resolveWarningNoticePublisherUnit() {
        // 证监局只统计本单位下发的通报。
        String region = resolveRegulatorRegion("当前用户无权查看工作台通报统计");
        return region == null ? null : WarnNoticeRules.bureauCode(region);
    }

    /**
     * 解析监管用户的数据范围。
     *
     * @param permissionError 非监管角色访问时的错误提示
     * @return 证监局辖区简称；科技司或管理员返回 null，表示统计全量
     */
    private String resolveRegulatorRegion(String permissionError) {
        // 第一步：确认当前请求已经登录。
        TrustedPrincipal principal = VulnContext.requirePrincipal();

        // 第二步：科技司和管理员查看全量，不附加辖区条件。
        if (VulnContext.isSuperAdmin()
            || VulnContext.hasAnyRole(principal, VulnRoleConstants.TECH_DEPT)) {
            return null;
        }

        // 第三步：证监局读取当前用户 idIssAgcy，作为辖区简称。
        if (VulnContext.hasAnyRole(principal, VulnRoleConstants.CSRC_REGION)) {
            String region = StringUtils.trimToNull(indicatorDataService.getCurrentUserRegionQuery());
            if (region == null) {
                throw new BizException("200001", "未获取到当前证监局辖区");
            }
            return region;
        }
        throw new BizException("200001", permissionError);
    }

    /**
     * 将 idIssAgcy 辖区简称转换为机构表和 APP 表使用的证监局全称。
     *
     * @param region 辖区简称，例如“上海”
     * @return 证监局全称，例如“上海证监局”
     */
    private String toCsrcRegionName(String region) {
        // 已带“证监局”后缀时直接使用，避免重复拼接。
        return region.endsWith("证监局") ? region : region + "证监局";
    }

    /**
     * 将可能为空的计数转换为零。
     *
     * @param value 原始计数
     * @return 非空计数
     */
    private Long defaultLong(Long value) {
        // 聚合结果为空时统一返回零值，避免前端处理 null。
        return value == null ? 0L : value;
    }
}
