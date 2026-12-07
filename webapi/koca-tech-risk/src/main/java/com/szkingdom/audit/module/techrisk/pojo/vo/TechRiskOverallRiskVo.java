/*
 * <p>文件名称: TechRiskOverallRiskVo.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/** 整体风险情况（行业关键指标）查询结果。 */
@Data
public class TechRiskOverallRiskVo {
    private String batchId;
    @ApiModelProperty("SINGLE：明确选中一家机构；MULTI：当前范围汇总")
    private String mode;
    @ApiModelProperty("当前用户可见范围：ALL、REGION（证监局锁定本辖区）、ORG（机构锁定本机构）")
    private String accessScope;
    @ApiModelProperty("受限账号锁定的证监局或机构编码")
    private String lockedCode;
    @ApiModelProperty("已生效的筛选条件（受限账号会被服务端覆盖）")
    private String regionCode;
    private String institutionTypeId;
    private String runObjectId;
    @ApiModelProperty("单机构模式下选中的机构")
    private TechRiskInstitutionRiskDetailObjectVo selectedObject;
    @ApiModelProperty("当前范围内的机构数（单机构为 1）")
    private Integer scopeObjectCount;
    @ApiModelProperty("当前账号可见的全部机构数")
    private Integer visibleObjectCount;
    @ApiModelProperty("统计大类选项，按排序号")
    private List<String> metricCategories = new ArrayList<>();
    @ApiModelProperty("机构类型选项（含上级大类），parentId 指向上级")
    private List<TechRiskInstitutionRiskDetailOptionVo> institutionTypes = new ArrayList<>();
    @ApiModelProperty("证监局选项，取自批次快照")
    private List<TechRiskInstitutionRiskDetailOptionVo> regions = new ArrayList<>();
    @ApiModelProperty("机构下拉选项：当前证监局和机构类型筛选下、当前用户可见的机构")
    private List<TechRiskInstitutionRiskDetailObjectVo> institutions = new ArrayList<>();
    @ApiModelProperty("指标行，按统计大类、统计排序号排列")
    private List<TechRiskOverallRiskMetricVo> metrics = new ArrayList<>();
}
