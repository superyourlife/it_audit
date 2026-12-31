package com.szkingdom.module.operationStatistics.service;

import com.szkingdom.module.operationStatistics.dao.OperationStatisticsDao;
import com.szkingdom.module.operationStatistics.model.StatisticsPeriod;
import com.szkingdom.module.operationStatistics.vo.OperationStatisticsQuery;
import com.szkingdom.module.operationStatistics.vo.OperationStatisticsVo;
import com.szkingdom.koca.core.exception.BizException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class OperationStatisticsService {
    private final OperationStatisticsDao dao;
    private final StatisticsScopeResolver scopeResolver;
    private static final Map<String, String> NOTICE_TYPES = new LinkedHashMap<>();
    static {
        NOTICE_TYPES.put("NETWORK_RISK", "日常网络安全风险");
        NOTICE_TYPES.put("NETWORK_EMERGENCY", "网络安全应急指挥");
        NOTICE_TYPES.put("THREAT_INTEL", "威胁情报");
        NOTICE_TYPES.put("SOFTWARE_VULN", "行业专用软件漏洞");
        NOTICE_TYPES.put("MINISTRY_NOTICE", "其他部委通报事项");
        NOTICE_TYPES.put("TRADE_RISK", "交易运行风险");
        NOTICE_TYPES.put("APP_SECURITY", "APP合规安全");
        NOTICE_TYPES.put("ZERO_REPORT", "重保零报告");
        NOTICE_TYPES.put("DATA_QUALITY", "数据质量问题通知");
        NOTICE_TYPES.put("OTHER", "其他事项");
    }

    /** 无登录主体或不支持的角色返回null，区别于有权限但统计值为零。 */
    public OperationStatisticsVo query(OperationStatisticsQuery query) {
        if (query == null) {
            throw new BizException("200001", "统计查询参数不能为空");
        }
        StatisticsPeriod period = StatisticsPeriod.of(query.getStartTime(), query.getEndTime());
        var scope = scopeResolver.resolve(query.getOrgId());
        if (scope.empty()) {
            return null;
        }
        OperationStatisticsVo result = dao.selectAuditCounts(scope, period);
        OperationStatisticsVo accounts = dao.selectAccountCounts(scope, period);
        result.setAccountCount(accounts.getAccountCount());
        result.setNewAccountCount(accounts.getNewAccountCount());
        result.setFileInteractionCount(dao.selectFileCount(scope, period));
        Map<String, OperationStatisticsVo.NoticeTypeCount> counts = new LinkedHashMap<>();
        NOTICE_TYPES.forEach((code, name) -> {
            var row = new OperationStatisticsVo.NoticeTypeCount();
            row.setNoticeType(code);
            row.setNoticeTypeName(name);
            counts.put(code, row);
        });
        for (var row : dao.selectNoticeCounts(scope, period)) {
            // 未识别的历史类型保留原编码，避免静默丢失任务数。
            var target = counts.computeIfAbsent(row.getNoticeType(), code -> {
                var extra = new OperationStatisticsVo.NoticeTypeCount();
                extra.setNoticeType(code);
                extra.setNoticeTypeName(code);
                return extra;
            });
            target.setCount(row.getCount());
        }
        result.setWarningNoticeCounts(List.copyOf(counts.values()));
        VisitDurationAccumulator durations = new VisitDurationAccumulator(period);
        dao.scanSuccessfulAuthEvents(scope, period, context -> durations.accept(context.getResultObject()));
        result.setAverageVisitMinutes(durations.averageMinutes());
        return result;
    }
}
