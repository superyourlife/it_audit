/*
 * <p>文件名称: TechRiskRunSubmitVo.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;

/**
 * 手动执行模型入参。
 */
@Data
@ApiModel("手动执行模型入参")
public class TechRiskRunSubmitVo {
    @NotBlank
    @ApiModelProperty("模型主键")
    private String modelId;
    @NotBlank
    @ApiModelProperty("版本主键")
    private String versionId;
    @NotBlank
    @ApiModelProperty("时间策略主键")
    private String timeStrategyId;
    @ApiModelProperty("复用的不可变范围主键")
    private String scopeId;
    @ApiModelProperty("对象范围结构")
    private TechRiskRunScopeVo scope;

    /**
     * 校验嵌套范围协议完整。
     *
     * @return 嵌套范围存在且范围类型符合稳定枚举时返回true
     */
    @AssertTrue(message = "对象范围不能为空")
    public boolean isScopeComplete() {
        // 第一步：仅接受新的嵌套范围协议，阻止平铺字段绕过统一范围规则。
        return scope != null && scope.getType() != null && scope.getType().matches("CATEGORY|SCENE|ALL");
    }

}
