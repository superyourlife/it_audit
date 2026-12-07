/*
 * <p>文件名称: TechRiskInstitutionRiskDetailVo.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/** 机构风险详情页结果。 */
@Data
public class TechRiskInstitutionRiskDetailVo {
    private String batchId;
    @ApiModelProperty("SINGLE：明确选中一家机构；MULTI：多机构统计")
    private String mode;
    @ApiModelProperty("当前用户可见范围：ALL、REGION（证监局锁定本辖区）、ORG（机构锁定本机构）")
    private String accessScope;
    @ApiModelProperty("受限账号锁定的证监局或机构编码")
    private String lockedCode;
    @ApiModelProperty("已生效的筛选条件（受限账号会被服务端覆盖）")
    private String metricCategory;
    private String institutionTypeId;
    private String regionCode;
    private String runObjectId;
    @ApiModelProperty("单机构模式下选中的机构")
    private TechRiskInstitutionRiskDetailObjectVo selectedObject;
    @ApiModelProperty("当前筛选范围内的机构数")
    private Integer scopeObjectCount;
    @ApiModelProperty("全行业（本批次全部成功机构）数")
    private Integer industryObjectCount;
    @ApiModelProperty("一级分类选项，按排序号")
    private List<String> metricCategories = new ArrayList<>();
    @ApiModelProperty("机构类型选项（含上级大类），name为完整路径")
    private List<TechRiskInstitutionRiskDetailOptionVo> institutionTypes = new ArrayList<>();
    @ApiModelProperty("证监局选项，取自批次快照")
    private List<TechRiskInstitutionRiskDetailOptionVo> regions = new ArrayList<>();
    @ApiModelProperty("机构下拉选项：当前机构类型和证监局筛选下、当前用户可见的机构")
    private List<TechRiskInstitutionRiskDetailObjectVo> institutions = new ArrayList<>();
    @ApiModelProperty("指标行，按一级分类、二级分类、指标排序号排列")
    private List<TechRiskInstitutionRiskDetailMetricVo> metrics = new ArrayList<>();
}
