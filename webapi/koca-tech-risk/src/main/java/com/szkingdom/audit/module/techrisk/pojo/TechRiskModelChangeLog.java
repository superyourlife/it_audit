/*
 * <p>文件名称: TechRiskModelChangeLog.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo;

import lombok.Data;
import org.springframework.util.Assert;

import java.sql.Timestamp;

/** 模型版本生命周期变更日志。 */
@Data
public class TechRiskModelChangeLog {
    private String id;
    private String tenantId;
    private String modelId;
    private String versionId;
    private String changeType;
    private String changeDetail;
    private String operatorNo;
    private Timestamp gmtCreated;

    /** 创建可信身份下的模型变更日志。 */
    public static TechRiskModelChangeLog create(String id, String tenantId, String modelId,
        String versionId, String changeType, String detail, String userNo) {
        // 第一步：校验日志定位信息和操作身份。
        Assert.hasText(id, "日志主键不能为空");
       // //Assert.hasText(tenantId, "租户不能为空");
        Assert.hasText(modelId, "模型主键不能为空");
        Assert.hasText(changeType, "变更类型不能为空");
        Assert.hasText(userNo, "操作用户不能为空");
        // 第二步：构建只追加、不修改的审计快照。
        TechRiskModelChangeLog log = new TechRiskModelChangeLog();
        log.id = id;
        log.tenantId = tenantId;
        log.modelId = modelId;
        log.versionId = versionId;
        log.changeType = changeType;
        log.changeDetail = detail;
        log.operatorNo = userNo;
        log.gmtCreated = new Timestamp(System.currentTimeMillis());
        return log;
    }

}
