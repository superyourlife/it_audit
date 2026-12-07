/*
 * <p>文件名称: TechRiskInstitutionRiskMatrixVo.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskRatingSegment;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/** 按跑分批次展示的机构风险指标矩阵。 */
@Data
public class TechRiskInstitutionRiskMatrixVo {
    private String batchId;
    private String metricCategory;
    private long total;
    private List<TechRiskMatrixCategoryVo> metricCategories = new ArrayList<>();
    private List<TechRiskInstitutionTypeVo> institutionTypes = new ArrayList<>();
    private List<TechRiskRatingSegment> ratingSegments = new ArrayList<>();
    private List<TechRiskMatrixMetricVo> metrics = new ArrayList<>();
    private List<TechRiskMatrixRowVo> rows = new ArrayList<>();
}
