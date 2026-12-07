/*
 * <p>文件名称: TechRiskRatingStandard.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRatingStandardAddVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRatingStandardModifyVo;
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
@ApiModel("科技风险评级标准")
public class TechRiskRatingStandard extends TechRiskBaseEntity {

    @ApiModelProperty("所属领域主键")
    @NotBlank(message = "领域主键不能为空")
    private String domainId;

    @ApiModelProperty("标准名称")
    @NotBlank(message = "评级标准名称不能为空")
    private String standardName;

    @ApiModelProperty("标准说明")
    private String standardDesc;

    public static TechRiskRatingStandard createFrom(TechRiskRatingStandardAddVo addVo,
        String userNo, IdGenerator idGenerator) {
        TechRiskRatingStandard standard = new TechRiskRatingStandard();
        BeanUtils.copyProperties(addVo, standard);
        standard.setId(idGenerator.getId("TECH_RISK_RATING_STANDARD"));
        standard.setState(addVo.getState() == null ? "1" : addVo.getState());
        standard.setCreatedUserNo(userNo);
        standard.setGmtCreated(new Timestamp(System.currentTimeMillis()));
        standard.setRevision(0);
        return standard;
    }

    public void updateFrom(TechRiskRatingStandardModifyVo modifyVo, String userNo) {
        BeanUtils.copyProperties(modifyVo, this);
        setModifiedUserNo(userNo);
        setGmtModified(new Timestamp(System.currentTimeMillis()));
    }

}
