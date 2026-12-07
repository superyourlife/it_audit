/*
 * <p>文件名称: TechRiskSceneObject.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.szkingdom.audit.util.ExcelDateFormat;
import com.szkingdom.koca.idgenerator.IdGenerator;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;

import jakarta.validation.constraints.NotBlank;
import java.nio.charset.StandardCharsets;
import java.sql.Timestamp;
import java.util.UUID;

@Data
@ApiModel("科技风险场景对象关联")
public class TechRiskSceneObject {

    @ApiModelProperty("主键")
    @NotBlank(message = "主键不能为空")
    private String id;

    @ApiModelProperty("场景主键")
    @NotBlank(message = "场景主键不能为空")
    private String sceneId;

    @ApiModelProperty("对象主键")
    @NotBlank(message = "对象主键不能为空")
    private String objectId;

    @ApiModelProperty("创建人")
    private String createdUserNo;

    @ApiModelProperty("创建时间")
    @DateTimeFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    @ExcelDateFormat
    private Timestamp gmtCreated;

    public static TechRiskSceneObject create(String sceneId, String objectId, String userNo,
        Timestamp createdTime, IdGenerator idGenerator) {
        TechRiskSceneObject link = new TechRiskSceneObject();
        link.setId(idGenerator.getId("TECH_RISK_SCENE_OBJECT"));
        link.setSceneId(sceneId);
        link.setObjectId(objectId);
        link.setCreatedUserNo(userNo);
        link.setGmtCreated(createdTime);
        return link;
    }

    public static TechRiskSceneObject createFromSync(String sceneId, String objectId,
        String userNo) {
        TechRiskSceneObject link = new TechRiskSceneObject();
        String uniqueSource = sceneId + "|" + objectId;
        link.setId(UUID.nameUUIDFromBytes(uniqueSource.getBytes(StandardCharsets.UTF_8))
            .toString().replace("-", ""));
        link.setSceneId(sceneId);
        link.setObjectId(objectId);
        link.setCreatedUserNo(userNo);
        link.setGmtCreated(new Timestamp(System.currentTimeMillis()));
        return link;
    }

}
