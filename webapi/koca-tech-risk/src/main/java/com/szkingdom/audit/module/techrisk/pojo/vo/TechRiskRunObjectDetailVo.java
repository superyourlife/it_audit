/*
 * <p>文件名称: TechRiskRunObjectDetailVo.java</p><p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p><p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.pojo.vo;

import lombok.Data;
import lombok.EqualsAndHashCode;

import java.util.List;
/** 机构指标评分详情。 */
@Data @EqualsAndHashCode(callSuper=true) public class TechRiskRunObjectDetailVo extends TechRiskRunObjectVo { private List<TechRiskRunScoreVo> scores; }
