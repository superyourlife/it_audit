/*
 * <p>文件名称: TechRiskModelVersionDetailVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import lombok.Data;

/** 历史模型版本完整只读配置。 */
@Data
public class TechRiskModelVersionDetailVo extends TechRiskModelDraftVo {
    /** 历史详情始终只读，客户端不得据此直接保存原版本。 */
    private boolean readOnly = true;
    private String timeStrategyName;
    private String ratingStandardName;
}
