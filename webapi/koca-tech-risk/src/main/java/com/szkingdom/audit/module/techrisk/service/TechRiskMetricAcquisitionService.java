package com.szkingdom.audit.module.techrisk.service;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetricAcquisition;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModelVersionSnapshot;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskTimeRangeVo;

import java.util.List;

/** 模型运行统一指标取值服务。 */
public interface TechRiskMetricAcquisitionService {
    TechRiskMetricAcquisition acquire(TechRiskModelVersionSnapshot snapshot,
        List<TechRiskObject> objects, TechRiskTimeRangeVo timeRange);
}
