/*
 * <p>文件名称: SecurityOrgImportantSystemMlpsClassifiedMetricHandler.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.handler.metric.securityorg;

import com.szkingdom.audit.module.techrisk.dao.securityorg.TechRiskSecurityOrgDao;
import com.szkingdom.audit.module.techrisk.handler.metric.TechRiskMetricHandler;
import com.szkingdom.audit.module.techrisk.handler.metric.TechRiskMetricHandlerUtils;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricLoadContext;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricValueVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;
import org.springframework.stereotype.Component;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 判断证券机构的重要信息系统是否全部完成等级保护备案。
 *
 * <p>只使用重要信息系统（1060100）表单自身的数据判断，不再按系统名称与等保备案表单（2010100）跨表匹配
 * （新版指标层级规则：不做跨表单名称匹配或强绑定；且2010100为变更类，与年报口径也不一致）。
 * 同一系统的名称、等级保护级别和备案证书编号拥有相同PARENT_ID，按PARENT_ID组装为一条系统记录。</p>
 *
 * <p>判定规则：系统等级保护级别（1060105）为二级至五级，且关联的等级保护备案证书编号（1060106）
 * 不为空、不为“无”（填报说明：一级和未定级填“无”），视为已完成等保备案；
 * 机构至少有一个重要信息系统且全部已备案时返回true。</p>
 */
@Component("securityOrgImportantSystemMlpsClassifiedMetricHandler")
public class SecurityOrgImportantSystemMlpsClassifiedMetricHandler
    implements TechRiskMetricHandler {

    private static final String TARGET_METRIC_CODE = "IMPORTANT_SYS_MLPS_CLASSIFIED";
    /** 1060101 重要信息系统名称。 */
    static final String IMPORTANT_SYSTEM_NAME_CODE = "1060101";
    /** 1060105 等级保护级别：一级、二级、三级、四级、五级、未定级。 */
    static final String MLPS_LEVEL_CODE = "1060105";
    /** 1060106 关联的等级保护备案证书编号，一级和未定级填“无”。 */
    static final String MLPS_CERTIFICATE_CODE = "1060106";
    /** 需要备案的等级保护级别。 */
    private static final Set<String> FILED_LEVELS = Set.of("二级", "三级", "四级", "五级");
    /** 未备案时证书编号填写的占位值。 */
    private static final String NO_CERTIFICATE = "无";

    private final TechRiskSecurityOrgDao securityOrgDao;

    /**
     * 创建重要信息系统等保覆盖处理器。
     *
     * @param securityOrgDao 证券机构指标明细数据访问对象
     */
    public SecurityOrgImportantSystemMlpsClassifiedMetricHandler(
        TechRiskSecurityOrgDao securityOrgDao) {
        this.securityOrgDao = securityOrgDao;
    }

    /** {@inheritDoc} */
    @Override
    public String getDisplayName() {
        // 显式标记为运算类指标，便于当前固定指标处理器下拉区分普通取数类。
        return "（运算）重要信息系统是否开展等保定级";
    }

    /** {@inheritDoc} */
    @Override
    public int getSortNo() {
        // 排在证券机构通用年报和实时取数处理器之后。
        return 30;
    }

    /** {@inheritDoc} */
    @Override
    public Set<String> getSupportedDomainCodes() {
        // 当前运算逻辑只适用于证券机构领域。
        return Collections.singleton("SECURITY_ORG");
    }

    /** {@inheritDoc} */
    @Override
    public List<TechRiskMetricValueVo> batchLoad(TechRiskMetricLoadContext context) {
        // 第一步：校验上下文并筛选本处理器负责的指标与具备机构编码的对象。
        TechRiskMetricHandlerUtils.validateContextWithTimeRange(context,"模型运行时间范围不能为空");
        List<TechRiskMetric> targetMetrics = TechRiskMetricHandlerUtils.validMetrics(context.getMetrics()).stream()
            .filter(metric -> TARGET_METRIC_CODE.equalsIgnoreCase(metric.getMetricCode()))
            .collect(Collectors.toList());
        List<TechRiskObject> objects = TechRiskMetricHandlerUtils.validObjects(context.getObjects());
        if (targetMetrics.isEmpty() || objects.isEmpty()) {
            return Collections.emptyList();
        }

        // 第二步：重要信息系统为定期（年报）表单，按年报口径批量查询名称、等保级别和备案证书编号。
        TechRiskTimeRangeVo timeRange = context.getTimeRange();
        List<String> orgCodes = objects.stream().map(TechRiskMetricHandlerUtils::resolveOrgCode).distinct()
            .collect(Collectors.toList());
        List<String> sourceCodes = List.of(IMPORTANT_SYSTEM_NAME_CODE, MLPS_LEVEL_CODE,
            MLPS_CERTIFICATE_CODE);
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows;
        if (timeRange.isLatestReport()) {
            // 最新有效年按机构 KV 年度定位，仍读取重要系统表单的三个字段。
            rows = securityOrgDao.selectLatestRealtimeValues(orgCodes, sourceCodes);
        } else {
            String reportYear = timeRange.getTimePoint() != null
                ? timeRange.getTimePoint() : timeRange.getAnnualReportYear();
            TechRiskMetricHandlerUtils.requireText(reportYear,
                "重要信息系统报告年度不能为空");
            rows = securityOrgDao.selectValues(orgCodes, reportYear, sourceCodes);
        }
        Map<String, Map<String, SystemRecord>> recordsByOrg = indexRecords(rows);

        // 第三步：每个机构仅判断自身重要信息系统，并为目标指标返回统一布尔文本。
        List<TechRiskMetricValueVo> results = new ArrayList<>();
        for (TechRiskObject object : objects) {
            String orgCode = TechRiskMetricHandlerUtils.resolveOrgCode(object);
            List<SystemRecord> systems = recordsByOrg.getOrDefault(orgCode, Collections.emptyMap())
                .values().stream().filter(SystemRecord::hasSystem)
                .sorted(Comparator.comparing(record -> record.systemName))
                .collect(Collectors.toList());
            String classified = systems.isEmpty() ? null
                : Boolean.toString(systems.stream().allMatch(SystemRecord::isFiled));
            List<String> systemNames = systems.stream().map(record -> record.systemName)
                .distinct().collect(Collectors.toList());
            for (TechRiskMetric metric : targetMetrics) {
                results.add(TechRiskMetricHandlerUtils.value(object.getId(), metric,
                    classified, describe(systems), new ArrayList<>(systemNames)));
            }
        }
        return results;
    }

    /**
     * 按机构和PARENT_ID把同一重要信息系统的名称、等保级别和备案证书编号组装为一条记录。
     *
     * @param rows 指标明细查询结果
     * @return 机构编码到“PARENT_ID→系统记录”的索引
     */
    private Map<String, Map<String, SystemRecord>> indexRecords(
        List<TechRiskSecurityOrgDao.IndicatorValueRow> rows) {
        Map<String, Map<String, SystemRecord>> recordsByOrg = new HashMap<>();
        for (TechRiskSecurityOrgDao.IndicatorValueRow row : rows == null
            ? Collections.<TechRiskSecurityOrgDao.IndicatorValueRow>emptyList() : rows) {
            if (row == null || !TechRiskMetricHandlerUtils.hasText(row.getOrgCode())
                || !TechRiskMetricHandlerUtils.hasText(row.getParentId())
                || !TechRiskMetricHandlerUtils.hasText(row.getMetricCode())) {
                continue;
            }
            SystemRecord record = recordsByOrg
                .computeIfAbsent(row.getOrgCode().trim(), ignored -> new HashMap<>())
                .computeIfAbsent(row.getParentId().trim(), ignored -> new SystemRecord());
            String code = row.getMetricCode().trim();
            String value = TechRiskMetricHandlerUtils.trimToNull(row.getIndicatorValue());
            if (IMPORTANT_SYSTEM_NAME_CODE.equals(code)) {
                record.systemName = value;
            } else if (MLPS_LEVEL_CODE.equals(code)) {
                record.level = value;
            } else if (MLPS_CERTIFICATE_CODE.equals(code)) {
                record.certificateNo = value;
            }
        }
        return recordsByOrg;
    }

    /** 解释等保备案布尔值的实际数据依据。 */
    private String describe(List<SystemRecord> systems) {
        if (systems.isEmpty()) {
            return "没有填报重要信息系统，按空值处理";
        }
        List<String> unfiled = systems.stream().filter(record -> !record.isFiled())
            .map(SystemRecord::describe).collect(Collectors.toList());
        if (!unfiled.isEmpty()) {
            return "存在未完成等保备案的重要信息系统：" + String.join("、", unfiled);
        }
        return "重要信息系统共" + systems.size() + "个，均为二级及以上且已关联等保备案证书";
    }

    /** 同一PARENT_ID下的重要信息系统名称、等保级别和备案证书编号。 */
    private static class SystemRecord {
        private String systemName;
        private String level;
        private String certificateNo;

        /** @return 是否存在有效的重要信息系统名称 */
        private boolean hasSystem() {
            return systemName != null;
        }

        /** @return 等保级别为二级至五级且备案证书编号有效 */
        private boolean isFiled() {
            return level != null && FILED_LEVELS.contains(level)
                && certificateNo != null && !NO_CERTIFICATE.equals(certificateNo);
        }

        /** @return 未备案系统的说明文本 */
        private String describe() {
            return systemName + "（等保级别：" + (level == null ? "未填" : level)
                + "，备案证书：" + (certificateNo == null ? "未填" : certificateNo) + "）";
        }
    }
}
