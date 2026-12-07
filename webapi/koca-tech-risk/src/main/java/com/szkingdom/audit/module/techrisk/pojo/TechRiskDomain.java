/*
 * <p>文件名称: TechRiskDomain.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskDomainAddVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskDomainModifyVo;
import com.szkingdom.koca.idgenerator.IdGenerator;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.beans.BeanUtils;

import jakarta.validation.constraints.NotBlank;
import java.sql.Timestamp;

/** 科技风险评价领域。 */
@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel(value = "TechRiskDomain", description = "科技风险评价领域")
public class TechRiskDomain extends TechRiskBaseEntity {

    @ApiModelProperty("领域名称")
    @NotBlank(message = "领域名称不能为空")
    private String domainName;

    @ApiModelProperty("领域编码")
    @NotBlank(message = "领域编码不能为空")
    private String domainCode;

    @ApiModelProperty("领域说明")
    private String domainDesc;

    @ApiModelProperty("默认时间策略主键")
    private String defaultTimeStrategyId;

    public static TechRiskDomain createFrom(TechRiskDomainAddVo addVo, String userNo, IdGenerator idGenerator) {
        TechRiskDomain domain = new TechRiskDomain();
        BeanUtils.copyProperties(addVo, domain);
        domain.setId(idGenerator.getId("TECH_RISK_DOMAIN"));
        domain.setState(addVo.getState() == null ? "1" : addVo.getState());
        domain.setCreatedUserNo(userNo);
        domain.setGmtCreated(new Timestamp(System.currentTimeMillis()));
        domain.setRevision(0);
        return domain;
    }

    public void updateFrom(TechRiskDomainModifyVo modifyVo, String userNo) {
        BeanUtils.copyProperties(modifyVo, this);
        setModifiedUserNo(userNo);
        setGmtModified(new Timestamp(System.currentTimeMillis()));
    }

    public void changeDefaultTimeStrategy(String strategyId, String userNo) {
        setDefaultTimeStrategyId(strategyId);
        setModifiedUserNo(userNo);
        setGmtModified(new Timestamp(System.currentTimeMillis()));
    }

}
