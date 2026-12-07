package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import java.util.List;

/** 指标查询条件契约，分页与非分页入参共用。 */
public interface TechRiskMetricQuery {
    String getDomainId(); String getTypeId(); List<String> getTypeIds();
    String getKeyword(); String getState(); String getVerifyStatus();
    Integer getUsageMask();
}
