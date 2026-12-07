/*
 * <p>文件名称: TechRiskObjectServiceImpl.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskObjectDao;
import com.szkingdom.audit.module.techrisk.handler.objectsync.TechRiskObjectSyncContext;
import com.szkingdom.audit.module.techrisk.handler.objectsync.TechRiskObjectSyncHandler;
import com.szkingdom.audit.module.techrisk.handler.objectsync.TechRiskSceneSynchronizer;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObject;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.*;
import com.szkingdom.audit.module.techrisk.pojo.vo.*;
import com.szkingdom.audit.module.techrisk.service.*;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import com.szkingdom.koca.core.protocol.PageListResult;
import com.szkingdom.koca.idgenerator.IdGenerator;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import jakarta.annotation.Resource;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/** 科技风险对象服务实现。 */
@Service("techRiskObjectService")
public class TechRiskObjectServiceImpl implements TechRiskObjectService {

    @Resource(name = "techRiskObjectDao")
    private TechRiskObjectDao objectDao;

    @Resource
    private TechRiskObjectCategoryService categoryService;

    @Resource
    private TechRiskDomainService domainService;

    @Resource
    private TechRiskSceneSynchronizer sceneSynchronizer;

    @Resource
    private IdGenerator idGenerator;

    @Autowired
    private Map<String, TechRiskObjectSyncHandler> objectSyncHandlers;

    @Override
    public List<TechRiskObjectVo> query(TechRiskObjectQueryVo queryVo) {
        TechRiskObjectQueryVo effectiveQuery = queryVo == null
            ? new TechRiskObjectQueryVo() : queryVo;
        return objectDao.selectByQuery(effectiveQuery);
    }

    /**
     * 按筛选条件分页查询科技风险对象。
     *
     * @param queryVo 分页和筛选条件
     * @return 包含当页数据及总数的分页结果
     */
    @Override
    public PageListResult<TechRiskObjectVo> queryPage(TechRiskObjectPageQueryVo queryVo) {
        // 第一步：补齐空查询条件，保证分页参数始终可用。
        TechRiskObjectPageQueryVo effectiveQuery = queryVo == null
            ? new TechRiskObjectPageQueryVo() : queryVo;
        // 第二步：将 PageParam 直接交给 DAO，由 KOCA 分页切面统计完整总数。
        return new PageListResult<>(objectDao.selectPageByQuery(effectiveQuery));
    }

    @Override
    public TechRiskObjectVo queryById(String id) {
        TechRiskObject object = objectDao.selectById(id);
        Assert.notNull(object, "对象不存在");
        return TechRiskObjectVo.from(object);
    }

    @Override
    public List<TechRiskObject> queryByIds(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return Collections.emptyList();
        }
        return objectDao.selectByIds(ids);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String add(TechRiskObjectAddVo addVo) {
        Assert.isTrue("MANUAL".equals(addVo.getSourceType()),
            "手动新增对象的数据来源只能是MANUAL");
        assertReferences(addVo.getDomainId(), addVo.getCategoryId());
        Assert.isNull(objectDao.selectByDomainAndCode(addVo.getDomainId(), addVo.getObjectCode()),
            "对象编码已存在");
        TechRiskObject object = TechRiskObject.createFrom(addVo, currentUserNo(), idGenerator);
        Assert.isTrue(objectDao.insert(object) == 1, "对象新增失败");
        return object.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void modify(TechRiskObjectModifyVo modifyVo) {
        TechRiskObject object = objectDao.selectById(modifyVo.getId());
        Assert.notNull(object, "对象不存在");
        Assert.isTrue(object.isActive(), "对象已停用，不允许修改");
        assertReferences(object.getDomainId(), modifyVo.getCategoryId());
        object.updateFrom(modifyVo, currentUserNo());
        Assert.isTrue(objectDao.update(object) == 1, "对象已被其他用户修改，请刷新后重试");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(TechRiskObjectDelVo delVo) {
        TechRiskObject object = objectDao.selectById(delVo.getId());
        Assert.notNull(object, "对象不存在");
        Assert.isTrue(objectDao.countSceneReferences(object.getId()) == 0,
            "对象已被场景引用，不允许删除");
        object.setRevision(delVo.getRevision());
        object.markDeleted(currentUserNo());
        Assert.isTrue(objectDao.deactivate(object) == 1, "对象已被其他用户修改，请刷新后重试");
    }

    @Override
    public List<TechRiskObjectSyncHandlerVo> querySyncHandlers(String domainId) {
        TechRiskDomainVo domain = domainService.queryById(domainId);
        return objectSyncHandlers.entrySet().stream()
            .filter(entry -> entry.getValue().getSupportedDomainCodes().contains(domain.getDomainCode()))
            .sorted(Comparator
                .comparingInt((Map.Entry<String, TechRiskObjectSyncHandler> entry) ->
                    entry.getValue().getSortNo())
                .thenComparing(Map.Entry::getKey))
            .map(entry -> TechRiskObjectSyncHandlerVo.from(entry.getKey(),
                entry.getValue().getDisplayName(), entry.getValue().getClass().getName(),
                entry.getValue().getSortNo()))
            .collect(Collectors.toList());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public TechRiskObjectSyncResultVo sync(TechRiskObjectSyncVo syncVo) {
        // 第 1 步：确认领域存在且处于可同步状态。
        TechRiskDomainVo domain = domainService.queryById(syncVo.getDomainId());
        Assert.isTrue(domain.isActive(), "所属领域已停用");
        // 第 2 步：按客户选择的 Spring Bean 名称取得同步处理器。
        TechRiskObjectSyncHandler objectSyncHandler = objectSyncHandlers.get(syncVo.getHandlerCode());
        Assert.notNull(objectSyncHandler, "未注册的对象同步处理类：" + syncVo.getHandlerCode());
        // 第 3 步：确认处理器在类内明确声明支持该领域。
        Assert.isTrue(objectSyncHandler.getSupportedDomainCodes().contains(domain.getDomainCode()),
            "对象同步处理类不支持当前领域：" + syncVo.getHandlerCode());
        // 第 4 步：将完整同步编排委托给处理器模板。
        return objectSyncHandler.sync(new TechRiskObjectSyncContext(syncVo.getDomainId(),
            currentUserNo(), objectDao, categoryService, sceneSynchronizer));
    }

    private void assertReferences(String domainId, String categoryId) {
        TechRiskDomainVo domain = domainService.queryById(domainId);
        Assert.notNull(domain, "所属领域不存在");
        Assert.isTrue(domain.isActive(), "所属领域已停用");
        TechRiskObjectCategoryVo category = categoryService.queryById(categoryId);
        Assert.isTrue(category.isActive(), "对象分类已停用");
        Assert.isTrue(domainId.equals(category.getDomainId()), "对象分类必须属于所属领域");
    }

    private String currentUserNo() {
        return AuthContextHolder.getPrincipal() == null ? "SYSTEM"
            : AuthContextHolder.getPrincipal().getUserNo();
    }
}
