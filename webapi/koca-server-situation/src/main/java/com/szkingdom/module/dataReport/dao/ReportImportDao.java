package com.szkingdom.module.dataReport.dao;

import com.szkingdom.module.dataReport.model.ReportImportBatch;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/** 维护数据报送导入批次和确认日志，并提供草稿写入共用的行锁。 */
@Mapper
public interface ReportImportDao {
    /** 锁定机构，串行处理主动报送任务创建和实时快照提交。 */
    String lockOrganization(@Param("orgCode") String orgCode);

    /** 锁定当前机构的年度下发任务记录。 */
    String lockNoticeTask(@Param("orgCode") String orgCode, @Param("noticeId") String noticeId);

    /** 锁定当前机构指定主动报送任务的最新快照。 */
    String lockRealtimeTask(@Param("orgCode") String orgCode, @Param("noticeId") String noticeId);

    /** 保存预检通过后待确认的表单数据和版本复核上下文。 */
    void insertBatch(ReportImportBatch batch);

    /** 按批次和机构锁定导入记录，防止并发请求重复确认。 */
    ReportImportBatch lockBatch(@Param("importId") String importId, @Param("orgCode") String orgCode);

    /** 保存首次确认结果和重试有效期，并清除预检数据和复核上下文。 */
    void confirmBatch(ReportImportBatch batch);

    /** 记录首次成功确认的操作日志，与草稿和批次结果一并提交。 */
    void insertConfirmation(ReportImportBatch batch);
}

