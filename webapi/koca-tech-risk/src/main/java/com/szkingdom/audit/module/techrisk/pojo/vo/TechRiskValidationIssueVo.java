/*
 * <p>文件名称: TechRiskValidationIssueVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/** 模型校验问题。 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class TechRiskValidationIssueVo {
    private String code;
    private String message;
    private String severity;
    private String target;
}
