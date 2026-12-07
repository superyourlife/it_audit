/*
 * <p>文件名称: TechRiskScheduleSaveVo.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.kocavo;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import jakarta.validation.constraints.*;
import java.sql.Timestamp;
/** 保存科技风险定时任务入参。 */
@Data @ApiModel("保存科技风险定时任务入参")
public class TechRiskScheduleSaveVo {
    @NotBlank @ApiModelProperty("模型主键") private String modelId;
    @Size(max=200) @ApiModelProperty("任务名称") private String scheduleName;
    @ApiModelProperty("前端任务名称") private String name;
    @NotBlank @ApiModelProperty("时间策略主键") private String timeStrategyId;
    @Pattern(regexp="DAILY|WEEKLY|MONTHLY|QUARTERLY|YEARLY") @ApiModelProperty("执行周期") private String periodType;
    @ApiModelProperty("前端执行周期") private String period;
    @NotNull @ApiModelProperty("首次执行时间") private Timestamp firstRunTime;
    @ApiModelProperty("对象范围结构") private TechRiskRunScopeVo scope;
    /** 返回协议兼容的任务名称。 @return 任务名称 */
    public String getScheduleName(){return scheduleName!=null?scheduleName:name;}
    /** 返回协议兼容的周期。 @return 周期编码 */
    public String getPeriodType(){return periodType!=null?periodType:period;}
    /** 校验任务名称、周期和嵌套范围均完整。 */
    @AssertTrue(message="任务名称、执行周期和对象范围不能为空")
    public boolean isCompatibleFieldsComplete(){
        // 第一步：校验兼容的任务名称与周期，阻止前端别名字段绕过必填约束。
        boolean baseComplete=getScheduleName()!=null&&!getScheduleName().trim().isEmpty()
            &&getPeriodType()!=null&&getPeriodType().matches("DAILY|WEEKLY|MONTHLY|QUARTERLY|YEARLY");
        // 第二步：仅接受新的嵌套范围类型，防止平铺范围字段绕过统一范围规则。
        return baseComplete&&scope!=null&&scope.getType()!=null&&scope.getType().matches("CATEGORY|SCENE|ALL");
    }
}
