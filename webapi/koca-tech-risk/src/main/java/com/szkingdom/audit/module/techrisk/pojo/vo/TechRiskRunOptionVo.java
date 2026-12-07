/*
 * <p>文件名称: TechRiskRunOptionVo.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;
import lombok.Data;
/** 模型运行可选版本和默认策略。 */
@Data
public class TechRiskRunOptionVo {
    private String modelId;
    private String domainId;
    private String versionId;
    private String versionNo;
    private String versionName;
    private String timeStrategyId;
    private String runningBatchId;
}
