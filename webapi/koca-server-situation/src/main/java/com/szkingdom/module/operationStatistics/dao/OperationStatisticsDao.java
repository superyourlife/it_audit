package com.szkingdom.module.operationStatistics.dao;

import com.szkingdom.module.operationStatistics.model.AuthVisitEvent;
import com.szkingdom.module.operationStatistics.model.StatisticsPeriod;
import com.szkingdom.module.operationStatistics.model.StatisticsScope;
import com.szkingdom.module.operationStatistics.vo.OperationStatisticsVo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.session.ResultHandler;
import java.util.List;

public interface OperationStatisticsDao {
    OperationStatisticsVo selectAuditCounts(@Param("scope") StatisticsScope scope,
                                           @Param("period") StatisticsPeriod period);
    OperationStatisticsVo selectAccountCounts(@Param("scope") StatisticsScope scope,
                                             @Param("period") StatisticsPeriod period);
    long selectFileCount(@Param("scope") StatisticsScope scope, @Param("period") StatisticsPeriod period);
    List<OperationStatisticsVo.NoticeTypeCount> selectNoticeCounts(@Param("scope") StatisticsScope scope,
                                                                  @Param("period") StatisticsPeriod period);
    void scanSuccessfulAuthEvents(@Param("scope") StatisticsScope scope,
                                  @Param("period") StatisticsPeriod period,
                                  ResultHandler<AuthVisitEvent> handler);
}
