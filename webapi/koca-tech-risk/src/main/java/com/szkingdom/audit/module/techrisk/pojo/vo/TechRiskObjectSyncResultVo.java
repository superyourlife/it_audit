/*
 * <p>文件名称: TechRiskObjectSyncResultVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@ApiModel("科技风险对象同步结果")
public class TechRiskObjectSyncResultVo {

    @ApiModelProperty("新增数量")
    private Integer addedCount;

    @ApiModelProperty("更新数量")
    private Integer updatedCount;

    @ApiModelProperty("失效数量")
    private Integer invalidatedCount;

}
