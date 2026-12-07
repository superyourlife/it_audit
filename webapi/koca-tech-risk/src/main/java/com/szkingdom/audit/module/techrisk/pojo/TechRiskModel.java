/*
 * <p>文件名称: TechRiskModel.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import lombok.Data;
import lombok.EqualsAndHashCode;
import org.springframework.util.Assert;

import java.sql.Timestamp;

/** 科技风险评分模型主档。 */
@Data
@EqualsAndHashCode(callSuper = true)
public class TechRiskModel extends TechRiskBaseEntity {
    private String tenantId;
    private String domainId;
    private String modelName;
    private String modelCode;
    private String modelDesc;
    private String draftVersionId;
    private String activeVersionId;

    /** 创建模型并初始化租户和审计字段。 */
    public static TechRiskModel create(String id, String tenantId, String domainId, String name,
        String code, String userNo) {
      //  //Assert.hasText(tenantId, "租户不能为空");
        Assert.hasText(domainId, "所属领域不能为空");
        Assert.hasText(name, "模型名称不能为空");
        Assert.hasText(code, "模型编码不能为空");
        TechRiskModel model = new TechRiskModel();
        model.setId(id);
        model.tenantId = tenantId;
        model.domainId = domainId;
        model.modelName = name;
        model.modelCode = code;
        model.setState("1");
        model.setCreatedUserNo(userNo);
        model.setGmtCreated(new Timestamp(System.currentTimeMillis()));
        model.setRevision(0);
        return model;
    }

    /** 关联模型当前唯一草稿。 */
    public void bindDraft(String versionId, String userNo) {
        Assert.hasText(versionId, "草稿版本不能为空");
        draftVersionId = versionId;
        touch(userNo);
    }

    /** 更新草稿允许修改的模型主档信息。 */
    public void updateDefinition(String name, String description, String userNo) {
        // 第一步：确保模型名称始终完整。
        Assert.hasText(name, "模型名称不能为空");
        // 第二步：只修改允许随草稿调整的字段并记录审计信息。
        modelName = name;
        modelDesc = description;
        touch(userNo);
    }

    /** 发布完成后解除草稿引用，发布版本仍不会自动激活。 */
    public void clearDraft(String versionId, String userNo) {
        if (versionId != null && versionId.equals(draftVersionId)) {
            draftVersionId = null;
            touch(userNo);
        }
    }

    /** 激活版本并清除同一版本的草稿引用。 */
    public void activateVersion(String versionId, String userNo) {
        Assert.hasText(versionId, "激活版本不能为空");
        activeVersionId = versionId;
        if (versionId.equals(draftVersionId)) {
            draftVersionId = null;
        }
        touch(userNo);
    }

    /** 更新模型审计字段。 */
    private void touch(String userNo) {
        setModifiedUserNo(userNo);
        setGmtModified(new Timestamp(System.currentTimeMillis()));
    }

}
