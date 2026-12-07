/*
 * <p>文件名称: TechRiskScheduleDao.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.dao;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskSchedule;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskScheduleQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskScheduleVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;
/** 科技风险定时任务数据访问接口。 */
public interface TechRiskScheduleDao {
    /** 查询租户任务列表。 */ List<TechRiskScheduleVo> selectByQuery(@Param("tenantId") String tenantId,
        @Param("query") TechRiskScheduleQueryVo query);
    /** 按租户和主键查询任务。 */ TechRiskSchedule selectById(@Param("tenantId") String tenantId,
        @Param("id") String id);
    /** 查询租户全部任务，用于向 KOCA 任务调度补登记。 */
    List<TechRiskSchedule> selectByTenant(@Param("tenantId") String tenantId);
    /** 新增任务。 */ int insert(@Param("entity") TechRiskSchedule entity);
    /** 乐观锁更新任务。 */ int update(@Param("entity") TechRiskSchedule entity);
}
