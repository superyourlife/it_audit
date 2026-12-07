/*
 * <p>文件名称: TechRiskModelListVo.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import lombok.Data;

/** 科技风险模型列表展示对象。 */
@Data
public class TechRiskModelListVo {
    private String id;
    private String name;
    private String code;
    private String domainId;
    private String domainName;
    private String version;
    private String strategy;
    private String status;
    private String execution;
}
