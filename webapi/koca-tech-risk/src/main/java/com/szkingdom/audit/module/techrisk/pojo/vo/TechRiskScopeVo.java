/*
 * <p>文件名称: TechRiskScopeVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskScope;
import com.szkingdom.audit.module.techrisk.pojo.constant.TechRiskRunScopeType;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.util.Assert;

import java.util.Collections;
import java.util.List;

/** 不可变运行范围的对外展示对象。 */
@Data
@ApiModel("科技风险运行范围")
public class TechRiskScopeVo {
    @ApiModelProperty("范围主键")
    private String id;
    @ApiModelProperty("所属领域主键")
    private String domainId;
    @ApiModelProperty("范围类型")
    private String type;
    @ApiModelProperty("分类主键集合")
    private List<String> categoryIds = Collections.emptyList();
    @ApiModelProperty("场景主键集合")
    private List<String> sceneIds = Collections.emptyList();

    /**
     * 将已归一化的领域范围转换为对外展示协议。
     *
     * @param scope 不可变运行范围
     * @return 仅包含与范围类型匹配引用集合的展示对象
     */
    public static TechRiskScopeVo from(TechRiskScope scope) {
        // 第一步：校验待展示范围存在，避免空对象被转换为误导性成功响应。
        Assert.notNull(scope, "范围不能为空");
        // 第二步：复制范围标识和规则，仅填充与当前类型匹配的引用集合。
        TechRiskScopeVo result = new TechRiskScopeVo();
        result.id = scope.getId();
        result.domainId = scope.getDomainId();
        result.type = scope.getScopeType();
        if (TechRiskRunScopeType.CATEGORY.name().equals(scope.getScopeType())) {
            result.categoryIds = scope.getReferenceIds();
        } else if (TechRiskRunScopeType.SCENE.name().equals(scope.getScopeType())) {
            result.sceneIds = scope.getReferenceIds();
        }
        return result;
    }
}
