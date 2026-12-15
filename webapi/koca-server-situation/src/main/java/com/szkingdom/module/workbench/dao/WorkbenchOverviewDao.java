package com.szkingdom.module.workbench.dao;

import com.szkingdom.module.operationStatistics.model.StatisticsPeriod;
import com.szkingdom.module.operationStatistics.model.StatisticsScope;
import com.szkingdom.module.workbench.vo.response.WorkbenchOverviewVo.*;
import com.szkingdom.module.warnNotice.vo.WarnNoticeListVo;
import com.szkingdom.module.workNotice.vo.response.WorkNoticeListVo;
import org.apache.ibatis.annotations.Param;
import java.util.List;

public interface WorkbenchOverviewDao {
    List<WarningCategory> selectWarningCategories(@Param("statuses") List<String> statuses);
    List<WarnNoticeListVo> selectLatestWarnings();
    List<WorkNoticeListVo> selectLatestFillNotices();
    List<DailyMetrics> selectDailyAuditCounts(@Param("period") StatisticsPeriod period,
                                             @Param("scope") StatisticsScope scope);
}
