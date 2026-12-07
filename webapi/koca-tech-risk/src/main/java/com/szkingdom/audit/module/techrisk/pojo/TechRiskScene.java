/*
 * <p>文件名称: TechRiskScene.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskSceneAddVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskSceneModifyVo;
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
@ApiModel("科技风险场景")
public class TechRiskScene extends TechRiskBaseEntity {

    private static final String SYNC_DESCRIPTION = "根据机构属地自动同步";

    @ApiModelProperty("所属领域主键")
    @NotBlank(message = "领域主键不能为空")
    private String domainId;

    @ApiModelProperty("场景名称")
    @NotBlank(message = "场景名称不能为空")
    private String sceneName;

    @ApiModelProperty("场景说明")
    private String sceneDesc;

    public static TechRiskScene createFrom(TechRiskSceneAddVo addVo, String userNo,
        IdGenerator idGenerator) {
        TechRiskScene scene = new TechRiskScene();
        BeanUtils.copyProperties(addVo, scene);
        scene.setId(idGenerator.getId("TECH_RISK_SCENE"));
        scene.setState(addVo.getState() == null ? "1" : addVo.getState());
        scene.setCreatedUserNo(userNo);
        scene.setGmtCreated(new Timestamp(System.currentTimeMillis()));
        scene.setRevision(0);
        return scene;
    }

    public void updateFrom(TechRiskSceneModifyVo modifyVo, String userNo) {
        BeanUtils.copyProperties(modifyVo, this);
        setModifiedUserNo(userNo);
        setGmtModified(new Timestamp(System.currentTimeMillis()));
    }

    public static TechRiskScene createFromSync(String domainId, String sceneName, String userNo) {
        TechRiskScene scene = new TechRiskScene();
        scene.setId(syncId(domainId, sceneName));
        scene.setDomainId(domainId);
        scene.setSceneName(sceneName);
        scene.setSceneDesc(SYNC_DESCRIPTION);
        scene.setState("1");
        scene.setCreatedUserNo(userNo);
        scene.setGmtCreated(new Timestamp(System.currentTimeMillis()));
        scene.setRevision(0);
        return scene;
    }

    public boolean isFromSync() {
        return getId() != null && getId().equals(syncId(getDomainId(), getSceneName()));
    }

    public void reactivateFromSync(String userNo) {
        setSceneDesc(SYNC_DESCRIPTION);
        setState("1");
        setModifiedUserNo(userNo);
        setGmtModified(new Timestamp(System.currentTimeMillis()));
    }

    public void invalidateFromSync(String userNo) {
        markDeleted(userNo);
    }

    private static String syncId(String domainId, String sceneName) {
        String uniqueSource = domainId + "|SYNC_SCENE|" + sceneName;
        return UUID.nameUUIDFromBytes(uniqueSource.getBytes(StandardCharsets.UTF_8))
            .toString().replace("-", "");
    }

}
