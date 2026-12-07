package com.szkingdom.module.safeManage.dao;

import com.szkingdom.module.safeManage.vo.response.AppSecurityDatasetSummary;
import org.apache.ibatis.annotations.Param;
import java.time.LocalDateTime;

public interface AppSecurityDatasetDao {
    /** 无值变更的更新，获取行锁至事务结束；返回 0 不代表数据集不存在。 */
    int lockDataset(@Param("dataset") String dataset);
    /** 加锁后在同一事务中查询数据集是否已初始化。 */
    String selectDataset(@Param("dataset") String dataset);
    int markImported(@Param("dataset") String dataset,
                     @Param("importedAt") LocalDateTime importedAt, @Param("user") String user);
    AppSecurityDatasetSummary selectFilingSummary();
    AppSecurityDatasetSummary selectCertificationSummary();
}
