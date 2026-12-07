/*
 * <p>文件名称: TechRiskInstitutionRiskMatrixQueryVo.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import com.szkingdom.koca.core.protocol.page.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

/** 机构风险指标矩阵查询条件。 */
@Data
@ApiModel("机构风险指标矩阵查询条件")
public class TechRiskInstitutionRiskMatrixQueryVo extends PageParam {
    @ApiModelProperty(value = "当前租户主键，由服务端可信上下文写入", hidden = true)
    private String tenantId;

    @NotBlank(message = "批次主键不能为空")
    @ApiModelProperty(value = "跑分批次主键", required = true)
    private String batchId;

    @Size(max = 100, message = "指标大类不能超过100个字符")
    @ApiModelProperty("指标大类；空值时默认第一个大类")
    private String metricCategory;

    @ApiModelProperty("机构类型主键")
    private String institutionTypeId;

    @Size(max = 100, message = "机构名称不能超过100个字符")
    @ApiModelProperty("机构名称关键词")
    private String institutionName;

    @Size(max = 50, message = "评级筛选不能超过50项")
    @ApiModelProperty("模型评级名称集合")
    private List<String> ratings;
}
