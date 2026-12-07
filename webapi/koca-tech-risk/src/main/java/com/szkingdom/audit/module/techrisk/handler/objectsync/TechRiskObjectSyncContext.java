/*
 * <p>文件名称: TechRiskObjectSyncContext.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.handler.objectsync;

import com.szkingdom.audit.module.techrisk.dao.TechRiskObjectDao;
import com.szkingdom.audit.module.techrisk.service.TechRiskObjectCategoryService;
import lombok.AllArgsConstructor;
import lombok.Data;

/** 同步模板的运行上下文，由服务层组装，避免处理器依赖具体 Service 实现。 */
@Data
@AllArgsConstructor
public class TechRiskObjectSyncContext {

    /** 本次同步所属的领域主键。 */
    private String domainId;
    /** 当前操作人，用于维护新增、更新和失效的审计字段。 */
    private String userNo;
    /** 对象 DAO，只用于一次查询与批量写入。 */
    private TechRiskObjectDao objectDao;
    /** 分类服务，用于一次性保障同步数据涉及的分类存在。 */
    private TechRiskObjectCategoryService categoryService;
    /** 场景同步器，用于按对象属地增量维护场景及其对象关联。 */
    private TechRiskSceneSynchronizer sceneSynchronizer;
}
