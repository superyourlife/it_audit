/*
 * <p>文件名称: TechRiskInstitutionRiskDetailQueryVo.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** 机构风险详情查询条件。模型由批次决定，不单独传入。 */
@Data
public class TechRiskInstitutionRiskDetailQueryVo {
    @NotBlank(message = "批次主键不能为空")
    @ApiModelProperty(value = "跑分批次主键（必须为成功批次）", required = true)
    private String batchId;

    @Size(max = 100, message = "统计大类不能超过100个字符")
    @ApiModelProperty("统计大类（指标一级分类名称）；空表示全部")
    private String metricCategory;

    @Size(max = 64, message = "机构类型主键不能超过64个字符")
    @ApiModelProperty("机构类型主键，包含其全部下级")
    private String institutionTypeId;

    @Size(max = 64, message = "证监局编码不能超过64个字符")
    @ApiModelProperty("证监局编码；证监局账号由服务端锁定为本辖区")
    private String regionCode;

    @Size(max = 64, message = "机构主键不能超过64个字符")
    @ApiModelProperty("明确选中的批次对象主键（下拉精确选择）；传入即为单机构模式，机构账号由服务端锁定")
    private String runObjectId;
}
