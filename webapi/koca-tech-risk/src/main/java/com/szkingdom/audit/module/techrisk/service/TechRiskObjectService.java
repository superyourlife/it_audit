/*
 * <p>文件名称: TechRiskObjectService.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.*;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskObjectSyncHandlerVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskObjectSyncResultVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskObjectVo;
import com.szkingdom.koca.core.protocol.PageListResult;

import java.util.List;

public interface TechRiskObjectService {

    List<TechRiskObjectVo> query(TechRiskObjectQueryVo queryVo);

    PageListResult<TechRiskObjectVo> queryPage(TechRiskObjectPageQueryVo queryVo);

    TechRiskObjectVo queryById(String id);

    List<TechRiskObject> queryByIds(List<String> ids);

    String add(TechRiskObjectAddVo addVo);

    void modify(TechRiskObjectModifyVo modifyVo);

    void remove(TechRiskObjectDelVo delVo);

    List<TechRiskObjectSyncHandlerVo> querySyncHandlers(String domainId);

    TechRiskObjectSyncResultVo sync(TechRiskObjectSyncVo syncVo);
}
