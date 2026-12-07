/*
 * <p>文件名称: TechRiskSceneService.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service;

import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskSceneAddVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskSceneDelVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskSceneModifyVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskSceneQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskSceneObjectVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskSceneVo;

import java.util.List;

public interface TechRiskSceneService {

    List<TechRiskSceneVo> query(TechRiskSceneQueryVo queryVo);

    TechRiskSceneVo queryById(String id);

    List<TechRiskSceneObjectVo> queryObjects(String id);

    String add(TechRiskSceneAddVo addVo);

    void modify(TechRiskSceneModifyVo modifyVo);

    void remove(TechRiskSceneDelVo delVo);
}
