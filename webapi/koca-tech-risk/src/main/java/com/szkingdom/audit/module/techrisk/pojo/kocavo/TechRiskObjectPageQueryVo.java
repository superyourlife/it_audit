/*
 * <p>文件名称: TechRiskObjectPageQueryVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import com.szkingdom.koca.core.protocol.page.PageParam;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import jakarta.validation.constraints.Pattern;
import java.util.List;

/**
 * 科技风险对象分页查询入参。
 */
@Data
@ApiModel("科技风险对象分页查询入参")
public class TechRiskObjectPageQueryVo extends PageParam {

    @ApiModelProperty("领域主键")
    private String domainId;

    @ApiModelProperty("对象分类主键集合，包含选中分类及其后代")
    private List<String> categoryIds;

    @ApiModelProperty("场景对象主键集合")
    private List<String> objectIds;

    @ApiModelProperty("是否已选择场景，用于区分未筛选与空场景")
    private Boolean sceneSelected;

    @ApiModelProperty("关键词，匹配对象名称或对象代码")
    private String keyword;

    @ApiModelProperty("数据来源")
    @Pattern(regexp = "MANUAL|SYNC", message = "数据来源只能是MANUAL或SYNC")
    private String sourceType;

    @ApiModelProperty("状态")
    @Pattern(regexp = "[01]", message = "状态只能是0或1")
    private String state;
}
