/*
 * <p>文件名称: TechRiskRunStatsVo.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;
import lombok.Data;
/** 批次统计。 */
@Data public class TechRiskRunStatsVo { private Integer total; private Integer success; private Integer failed; private Integer running; private Integer terminated; }
