package com.szkingdom.audit.module.techrisk.dao;

import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskWorkbenchIndicatorsVo;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import java.util.List;

@Mapper
public interface TechRiskWorkbenchIndicatorsDao {
    TechRiskWorkbenchIndicatorsVo selectLatestSource(@Param("tenantId") String tenantId);
    List<TechRiskWorkbenchIndicatorsVo.Metric> selectMetrics(@Param("tenantId") String tenantId,
        @Param("source") TechRiskWorkbenchIndicatorsVo source);
}
