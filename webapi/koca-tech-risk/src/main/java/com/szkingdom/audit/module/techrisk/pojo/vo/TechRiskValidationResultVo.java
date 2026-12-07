/*
 * <p>文件名称: TechRiskValidationResultVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/** 模型配置校验结果。 */
@Data
public class TechRiskValidationResultVo {
    private boolean valid;
    private List<TechRiskValidationIssueVo> errors = new ArrayList<>();
    private List<TechRiskValidationIssueVo> warnings = new ArrayList<>();
}
