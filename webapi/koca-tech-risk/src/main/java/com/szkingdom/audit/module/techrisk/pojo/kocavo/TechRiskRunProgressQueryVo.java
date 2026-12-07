/*
 * <p>文件名称: TechRiskRunProgressQueryVo.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import jakarta.validation.constraints.NotBlank;
/** 查询模型运行进度入参。 */
@Data @ApiModel("查询模型运行进度入参")
public class TechRiskRunProgressQueryVo {
    @NotBlank @ApiModelProperty("批次主键") private String batchId;
    @ApiModelProperty("机构名称或编码关键词") private String keyword;
    @ApiModelProperty("是否仅查询命中否决的机构") private Boolean onlyVeto;
    @ApiModelProperty("是否加载全部机构结果，默认加载以兼容导出") private Boolean includeObjects;
}
