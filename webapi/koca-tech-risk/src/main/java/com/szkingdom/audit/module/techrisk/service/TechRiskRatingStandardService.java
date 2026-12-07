/*
 * <p>文件名称: TechRiskRatingStandardService.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRatingStandardAddVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRatingStandardDelVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRatingStandardModifyVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRatingStandardQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskRatingStandardVo;

import java.util.List;

public interface TechRiskRatingStandardService {

    List<TechRiskRatingStandardVo> query(TechRiskRatingStandardQueryVo queryVo);

    TechRiskRatingStandardVo queryById(String id);

    String add(TechRiskRatingStandardAddVo addVo);

    void modify(TechRiskRatingStandardModifyVo modifyVo);

    void remove(TechRiskRatingStandardDelVo delVo);
}
