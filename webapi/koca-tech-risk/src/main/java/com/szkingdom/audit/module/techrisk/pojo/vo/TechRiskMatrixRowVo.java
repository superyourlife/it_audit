/*
 * <p>文件名称: TechRiskMatrixRowVo.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/** 机构风险矩阵中的机构行。 */
@Data
public class TechRiskMatrixRowVo {
    private String runObjectId;
    private String institutionId;
    private String institutionName;
    private String institutionTypeId;
    private String institutionTypeName;
    private String rating;
    private String ratingColor;
    private List<TechRiskMatrixScoreVo> scores = new ArrayList<>();
}
