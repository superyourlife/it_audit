/*
 * <p>文件名称: TechRiskRunScopeVo.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import com.szkingdom.audit.module.techrisk.pojo.constant.TechRiskRunScopeType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.util.Assert;

import java.util.Collections;
import java.util.List;

/** 前端对象范围结构。 */
@Data
@ApiModel("科技风险运行范围入参")
public class TechRiskRunScopeVo {
    @ApiModelProperty("范围类型")
    private String type;
    @ApiModelProperty("分类主键集合")
    private List<String> categoryIds;
    @ApiModelProperty("场景主键集合")
    private List<String> sceneIds;
    @ApiModelProperty("预估对象数量")
    private Integer objectCount;

    /**
     * 返回指定范围类型对应的引用集合，并将空集合归一化为空列表。
     *
     * @param scopeType 待获取引用的范围类型
     * @return 指定类型的引用集合；全量范围始终返回空列表
     */
    public List<String> referencesFor(TechRiskRunScopeType scopeType) {
        // 第一步：拒绝没有语义的空类型，避免调用方误把场景当作分类处理。
        Assert.notNull(scopeType, "范围类型不能为空");
        // 第二步：按稳定类型返回原始引用，并将协议中的null统一为空列表。
        if (scopeType == TechRiskRunScopeType.CATEGORY) {
            return categoryIds == null ? Collections.emptyList() : categoryIds;
        }
        if (scopeType == TechRiskRunScopeType.SCENE) {
            return sceneIds == null ? Collections.emptyList() : sceneIds;
        }
        return Collections.emptyList();
    }
}
