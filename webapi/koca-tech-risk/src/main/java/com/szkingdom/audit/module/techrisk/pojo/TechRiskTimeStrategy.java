/*
 * <p>文件名称: TechRiskTimeStrategy.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskTimeStrategyAddVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskTimeStrategyModifyVo;
import com.szkingdom.koca.idgenerator.IdGenerator;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.beans.BeanUtils;

import jakarta.validation.constraints.NotBlank;
import java.sql.Timestamp;

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("科技风险时间策略")
public class TechRiskTimeStrategy extends TechRiskBaseEntity {

    @ApiModelProperty("所属领域主键")
    @NotBlank(message = "领域主键不能为空")
    private String domainId;

    @ApiModelProperty("策略名称")
    @NotBlank(message = "策略名称不能为空")
    private String strategyName;

    @ApiModelProperty("策略类型：FIXED、DYNAMIC")
    @NotBlank(message = "策略类型不能为空")
    private String strategyType;

    @ApiModelProperty("策略说明")
    private String strategyDesc;

    @ApiModelProperty("固定日期模式：RANGE、POINT")
    private String fixedMode;

    @ApiModelProperty("时间范围开始时间，精确到秒")
    private String startTime;

    @ApiModelProperty("时间范围结束时间，精确到秒")
    private String endTime;

    @ApiModelProperty("固定时间点：年、年月或日期")
    private String timePoint;

    @ApiModelProperty("动态计算处理类 Spring Bean Code")
    private String handlerCode;

    @ApiModelProperty("排序号，数字越小越靠前")
    private Integer sortNo;

    public static TechRiskTimeStrategy createFrom(TechRiskTimeStrategyAddVo addVo, String userNo,
        IdGenerator idGenerator) {
        TechRiskTimeStrategy strategy = new TechRiskTimeStrategy();
        BeanUtils.copyProperties(addVo, strategy);
        strategy.setId(idGenerator.getId("TECH_RISK_TIME_STRATEGY"));
        strategy.setState(addVo.getState() == null ? "1" : addVo.getState());
        strategy.setCreatedUserNo(userNo);
        strategy.setGmtCreated(new Timestamp(System.currentTimeMillis()));
        strategy.setRevision(0);
        strategy.normalizeConfiguration();
        return strategy;
    }

    public void updateFrom(TechRiskTimeStrategyModifyVo modifyVo, String userNo) {
        BeanUtils.copyProperties(modifyVo, this);
        normalizeConfiguration();
        setModifiedUserNo(userNo);
        setGmtModified(new Timestamp(System.currentTimeMillis()));
    }

    /** 清除当前策略模式不使用的配置字段。 */
    public void normalizeConfiguration() {
        if ("DYNAMIC".equals(strategyType)) {
            fixedMode = null;
            startTime = null;
            endTime = null;
            timePoint = null;
            return;
        }
        handlerCode = null;
        if ("RANGE".equals(fixedMode)) {
            timePoint = null;
        } else if ("POINT".equals(fixedMode)) {
            startTime = null;
            endTime = null;
        }
    }

}
