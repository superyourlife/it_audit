/*
 * <p>文件名称: TechRiskMetricDao.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.dao;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetric;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricPageQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricQuery;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TechRiskMetricDao {

    List<TechRiskMetricVo> selectByQuery(@Param("query") TechRiskMetricQuery query);

    /** 分页查询指标，直接接收 PageParam 子类供 KOCA 分页切面识别。 */
    List<TechRiskMetricVo> selectPageByQuery(TechRiskMetricPageQueryVo query);

    TechRiskMetric selectById(@Param("id") String id);

    /** 按主键集合一次查询指标。 */
    List<TechRiskMetric> selectByIds(@Param("ids") List<String> ids);

    TechRiskMetric selectByDomainAndCode(@Param("domainId") String domainId,
        @Param("metricCode") String metricCode);

    List<TechRiskMetric> selectActiveByDomain(@Param("domainId") String domainId);

    int insert(@Param("entity") TechRiskMetric entity);

    int update(@Param("entity") TechRiskMetric entity);

    int deactivate(@Param("entity") TechRiskMetric entity);

    /** 恢复作废指标，并置为待验证状态。 */
    int reactivate(@Param("entity") TechRiskMetric entity);

    int updateVerifyStatus(@Param("entity") TechRiskMetric entity);

    int updateVerifyStatuses(@Param("list") List<TechRiskMetric> metrics);

    /** 按各自乐观锁版本批量将指标标记为正常。 */
    int markNormalBatch(@Param("list") List<TechRiskMetric> metrics);
}
