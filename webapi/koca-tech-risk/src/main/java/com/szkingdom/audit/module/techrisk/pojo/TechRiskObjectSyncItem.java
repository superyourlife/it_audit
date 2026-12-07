/*
 * <p>文件名称: TechRiskObjectSyncItem.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.NoArgsConstructor;

import jakarta.validation.constraints.NotBlank;

@Data
@NoArgsConstructor
@ApiModel("科技风险同步对象数据")
public class TechRiskObjectSyncItem {

    @NotBlank(message = "同步对象名称不能为空")
    @ApiModelProperty("对象名称")
    private String objectName;

    @NotBlank(message = "同步对象代码不能为空")
    @ApiModelProperty("对象代码")
    private String objectCode;

    @NotBlank(message = "同步对象分类名称不能为空")
    @ApiModelProperty("分类名称")
    private String categoryName;

    @NotBlank(message = "同步来源标识不能为空")
    @ApiModelProperty("来源标识")
    private String sourceId;

    @ApiModelProperty("对象说明")
    private String objectDesc;

    @ApiModelProperty("对象所属同步场景名称")
    private String sceneName;

    public TechRiskObjectSyncItem(String objectName, String objectCode, String categoryName,
        String sourceId, String objectDesc) {
        this(objectName, objectCode, categoryName, sourceId, objectDesc, null);
    }

    public TechRiskObjectSyncItem(String objectName, String objectCode, String categoryName,
        String sourceId, String objectDesc, String sceneName) {
        this.objectName = objectName;
        this.objectCode = objectCode;
        this.categoryName = categoryName;
        this.sourceId = sourceId;
        this.objectDesc = objectDesc;
        this.sceneName = sceneName;
    }

}
