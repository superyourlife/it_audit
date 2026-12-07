/*
 * <p>文件名称: TechRiskObjectCategory.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskObjectCategoryAddVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskObjectCategoryModifyVo;
import com.szkingdom.koca.idgenerator.IdGenerator;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.beans.BeanUtils;

import jakarta.validation.constraints.NotBlank;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.util.UUID;

@Data
@EqualsAndHashCode(callSuper = true)
@ApiModel("科技风险对象分类")
public class TechRiskObjectCategory extends TechRiskBaseEntity {

    @ApiModelProperty("所属领域主键")
    @NotBlank(message = "领域主键不能为空")
    private String domainId;

    @ApiModelProperty("父级分类主键")
    private String parentId;

    @ApiModelProperty("分类名称")
    @NotBlank(message = "对象分类名称不能为空")
    private String categoryName;

    @ApiModelProperty("分类编码")
    @NotBlank(message = "对象分类编码不能为空")
    private String categoryCode;

    @ApiModelProperty("排序号")
    private Integer sortNo;

    public static TechRiskObjectCategory createFrom(TechRiskObjectCategoryAddVo addVo,
        String userNo, IdGenerator idGenerator) {
        TechRiskObjectCategory category = new TechRiskObjectCategory();
        BeanUtils.copyProperties(addVo, category);
        category.setId(idGenerator.getId("TECH_RISK_OBJECT_CATEGORY"));
        category.setState(addVo.getState() == null ? "1" : addVo.getState());
        category.setCreatedUserNo(userNo);
        category.setGmtCreated(new Timestamp(System.currentTimeMillis()));
        category.setRevision(0);
        return category;
    }

    public void updateFrom(TechRiskObjectCategoryModifyVo modifyVo, String userNo) {
        String currentState = getState();
        BeanUtils.copyProperties(modifyVo, this);
        if (getState() == null || getState().isEmpty()) {
            setState(currentState);
        }
        setModifiedUserNo(userNo);
        setGmtModified(new Timestamp(System.currentTimeMillis()));
    }

    public static TechRiskObjectCategory createFromSync(String domainId, String categoryName,
        String categoryCode, String userNo) {
        TechRiskObjectCategory category = new TechRiskObjectCategory();
        category.setId(syncId(domainId, categoryName));
        category.setDomainId(domainId);
        category.setCategoryName(categoryName);
        category.setCategoryCode(categoryCode);
        category.setSortNo(0);
        category.setState("1");
        category.setCreatedUserNo(userNo);
        category.setGmtCreated(new Timestamp(System.currentTimeMillis()));
        category.setRevision(0);
        return category;
    }

    public void reactivateFromSync(String userNo) {
        setParentId(null);
        setState("1");
        setModifiedUserNo(userNo);
        setGmtModified(new Timestamp(System.currentTimeMillis()));
    }

    public boolean isFromSync() {
        return getId() != null && getId().equals(syncId(getDomainId(), getCategoryName()));
    }

    public void invalidateFromSync(String userNo) {
        markDeleted(userNo);
    }

    private static String syncId(String domainId, String categoryName) {
        String uniqueSource = domainId + "|SYNC_CATEGORY|" + categoryName;
        return UUID.nameUUIDFromBytes(uniqueSource.getBytes(StandardCharsets.UTF_8))
            .toString().replace("-", "");
    }

}
