/*
 * <p>文件名称: TechRiskObject.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskObjectAddVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskObjectModifyVo;
import com.szkingdom.koca.idgenerator.IdGenerator;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.beans.BeanUtils;

import jakarta.validation.constraints.NotBlank;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.util.Objects;
import java.util.UUID;

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("科技风险对象")
public class TechRiskObject extends TechRiskBaseEntity {

    @ApiModelProperty("所属领域主键")
    @NotBlank(message = "领域主键不能为空")
    private String domainId;

    @ApiModelProperty("对象分类主键")
    @NotBlank(message = "对象分类主键不能为空")
    private String categoryId;

    @ApiModelProperty("对象分类名称（查询批次对象时用于固化快照）")
    private String categoryName;

    @ApiModelProperty("对象分类编码（查询批次对象时用于固化快照）")
    private String categoryCode;

    @ApiModelProperty("对象名称")
    @NotBlank(message = "对象名称不能为空")
    private String objectName;

    @ApiModelProperty("对象编码")
    @NotBlank(message = "对象编码不能为空")
    private String objectCode;

    @ApiModelProperty("来源类型：MANUAL、SYNC")
    private String sourceType;

    @ApiModelProperty("来源标识")
    private String sourceId;

    @ApiModelProperty("对象说明")
    private String objectDesc;

    public static TechRiskObject createFrom(TechRiskObjectAddVo addVo, String userNo,
        IdGenerator idGenerator) {
        TechRiskObject object = new TechRiskObject();
        BeanUtils.copyProperties(addVo, object);
        object.setId(idGenerator.getId("TECH_RISK_OBJECT"));
        object.setSourceType("MANUAL");
        object.setSourceId(null);
        object.setState("1");
        object.setCreatedUserNo(userNo);
        object.setGmtCreated(new Timestamp(System.currentTimeMillis()));
        object.setRevision(0);
        return object;
    }

    public void updateFrom(TechRiskObjectModifyVo modifyVo, String userNo) {
        String originalSourceType = getSourceType();
        String originalSourceId = getSourceId();
        String originalState = getState();
        BeanUtils.copyProperties(modifyVo, this);
        setSourceType(originalSourceType);
        setSourceId(originalSourceId);
        setState(originalState);
        setModifiedUserNo(userNo);
        setGmtModified(new Timestamp(System.currentTimeMillis()));
    }

    public static TechRiskObject createFromSync(String domainId, String categoryId,
        TechRiskObjectSyncItem item, String userNo) {
        TechRiskObject object = new TechRiskObject();
        String uniqueSource = domainId + "|" + item.getSourceId();
        object.setId(UUID.nameUUIDFromBytes(uniqueSource.getBytes(StandardCharsets.UTF_8))
            .toString().replace("-", ""));
        object.setDomainId(domainId);
        object.setCategoryId(categoryId);
        object.applySyncItem(item, categoryId, userNo);
        object.setCreatedUserNo(userNo);
        object.setGmtCreated(new Timestamp(System.currentTimeMillis()));
        object.setRevision(0);
        return object;
    }

    public void applySyncItem(TechRiskObjectSyncItem item, String categoryId, String userNo) {
        setCategoryId(categoryId);
        setObjectName(item.getObjectName());
        setObjectCode(item.getObjectCode());
        setSourceType("SYNC");
        setSourceId(item.getSourceId());
        setObjectDesc(item.getObjectDesc());
        setState("1");
        setModifiedUserNo(userNo);
        setGmtModified(new Timestamp(System.currentTimeMillis()));
    }

    public boolean matchesSyncItem(TechRiskObjectSyncItem item, String categoryId) {
        return isActive()
            && Objects.equals(getCategoryId(), categoryId)
            && Objects.equals(getObjectName(), item.getObjectName())
            && Objects.equals(getObjectCode(), item.getObjectCode())
            && Objects.equals(getSourceId(), item.getSourceId())
            && Objects.equals(getObjectDesc(), item.getObjectDesc());
    }

    public void invalidateFromSync(String userNo) {
        setState("0");
        setModifiedUserNo(userNo);
        setGmtModified(new Timestamp(System.currentTimeMillis()));
    }

}
