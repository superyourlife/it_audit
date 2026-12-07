/*
 * <p>文件名称: TechRiskObjectCategoryServiceImpl.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskObjectCategoryDao;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObjectCategory;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObjectCategoryCodeRules;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskObjectCategoryAddVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskObjectCategoryDelVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskObjectCategoryModifyVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskObjectCategoryQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskDomainVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskObjectCategoryVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskDomainService;
import com.szkingdom.audit.module.techrisk.service.TechRiskObjectCategoryService;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import com.szkingdom.koca.idgenerator.IdGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service("techRiskObjectCategoryService")
public class TechRiskObjectCategoryServiceImpl implements TechRiskObjectCategoryService {

    /** 单次批量 SQL 最多处理的分类数量，避免 SQL 过长和参数过多。 */
    private static final int SYNC_BATCH_SIZE = 100;

    @Resource
    private TechRiskObjectCategoryDao objectCategoryDao;

    @Resource
    private TechRiskDomainService domainService;

    @Resource
    private IdGenerator idGenerator;

    @Override
    public List<TechRiskObjectCategoryVo> query(TechRiskObjectCategoryQueryVo queryVo) {
        TechRiskObjectCategoryQueryVo effectiveQuery = queryVo == null
            ? new TechRiskObjectCategoryQueryVo() : queryVo;
        return objectCategoryDao.selectByQuery(effectiveQuery);
    }

    /** {@inheritDoc} */
    @Override
    public List<TechRiskObjectCategoryVo> queryAllByDomain(String domainId) {
        // 一次查询包含历史状态的分类，供运行快照反查完整层级路径。
        Assert.hasText(domainId, "所属领域不能为空");
        return objectCategoryDao.selectByDomain(domainId).stream()
            .map(TechRiskObjectCategoryVo::from).collect(java.util.stream.Collectors.toList());
    }

    @Override
    public TechRiskObjectCategoryVo queryById(String id) {
        TechRiskObjectCategory category = objectCategoryDao.selectById(id);
        Assert.notNull(category, "对象分类不存在");
        return TechRiskObjectCategoryVo.from(category);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String add(TechRiskObjectCategoryAddVo addVo) {
        assertDomain(addVo.getDomainId());
        TechRiskObjectCategory parent = assertParent(addVo.getDomainId(), addVo.getParentId(), null);
        applyCategoryCode(addVo, parent);
        TechRiskObjectCategory entity = TechRiskObjectCategory.createFrom(addVo, currentUserNo(),
            idGenerator);
        Assert.isTrue(objectCategoryDao.insert(entity) == 1, "对象分类新增失败");
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void modify(TechRiskObjectCategoryModifyVo modifyVo) {
        TechRiskObjectCategory entity = objectCategoryDao.selectById(modifyVo.getId());
        Assert.notNull(entity, "对象分类不存在");
        Assert.isTrue(entity.isActive(), "对象分类已停用，不允许修改");
        assertParent(entity.getDomainId(), modifyVo.getParentId(), entity.getId());
        applyModifiedCategoryCode(modifyVo, entity);
        entity.updateFrom(modifyVo, currentUserNo());
        Assert.isTrue(objectCategoryDao.update(entity) == 1,
            "对象分类已被其他用户修改，请刷新后重试");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public List<TechRiskObjectCategoryVo> ensureSyncCategories(String domainId,
        List<String> categoryNames) {
        assertDomain(domainId);
        List<TechRiskObjectCategory> selectedCategories = objectCategoryDao.selectByDomain(domainId);
        List<TechRiskObjectCategory> allCategories = selectedCategories == null
            ? new ArrayList<>() : new ArrayList<>(selectedCategories);
        List<String> existingCodes = new ArrayList<>();
        for (TechRiskObjectCategory category : allCategories) {
            existingCodes.add(category.getCategoryCode());
        }
        List<TechRiskObjectCategory> addedCategories = new ArrayList<>();
        List<TechRiskObjectCategory> reactivatedCategories = new ArrayList<>();
        List<TechRiskObjectCategoryVo> result = new ArrayList<>();
        String userNo = currentUserNo();
        for (String sourceName : categoryNames) {
            Assert.hasText(sourceName, "同步对象分类名称不能为空");
            String categoryName = sourceName.trim();
            if (containsCategoryName(result, categoryName)) {
                continue;
            }
            TechRiskObjectCategory category = findCategoryByName(allCategories, categoryName);
            if (category == null) {
                String categoryCode = TechRiskObjectCategoryCodeRules.createUniqueCode("",
                    categoryName, existingCodes);
                category = TechRiskObjectCategory.createFromSync(domainId, categoryName,
                    categoryCode, userNo);
                allCategories.add(category);
                addedCategories.add(category);
                existingCodes.add(categoryCode);
            } else if (!category.isActive()) {
                category.reactivateFromSync(userNo);
                reactivatedCategories.add(category);
            }
            result.add(TechRiskObjectCategoryVo.from(category));
        }
        if (!addedCategories.isEmpty()) {
            executeInsertBatches(addedCategories);
        }
        if (!reactivatedCategories.isEmpty()) {
            executeUpdateBatches(reactivatedCategories);
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void invalidateMissingSyncCategories(String domainId,
        List<String> retainedCategoryNames) {
        Set<String> retainedNames = new HashSet<>();
        if (retainedCategoryNames != null) {
            for (String name : retainedCategoryNames) {
                if (name != null && !name.trim().isEmpty()) {
                    retainedNames.add(name.trim());
                }
            }
        }
        List<TechRiskObjectCategory> invalidated = objectCategoryDao.selectByDomain(domainId)
            .stream()
            .filter(TechRiskObjectCategory::isFromSync)
            .filter(TechRiskObjectCategory::isActive)
            .filter(category -> !retainedNames.contains(category.getCategoryName()))
            .filter(category -> objectCategoryDao.countObjects(category.getId()) == 0)
            .collect(java.util.stream.Collectors.toList());
        String userNo = currentUserNo();
        invalidated.forEach(category -> category.invalidateFromSync(userNo));
        if (!invalidated.isEmpty()) {
            executeUpdateBatches(invalidated);
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(TechRiskObjectCategoryDelVo delVo) {
        TechRiskObjectCategory entity = objectCategoryDao.selectById(delVo.getId());
        Assert.notNull(entity, "对象分类不存在");
        Assert.isTrue(objectCategoryDao.countObjects(entity.getId()) == 0,
            "对象分类存在关联对象，不允许删除");
        Assert.isTrue(objectCategoryDao.countChildren(entity.getId()) == 0,
            "对象分类存在下级分类，不允许删除");
        entity.setRevision(delVo.getRevision());
        entity.markDeleted(currentUserNo());
        Assert.isTrue(objectCategoryDao.deactivate(entity) == 1,
            "对象分类已被其他用户修改，请刷新后重试");
    }

    private void assertDomain(String domainId) {
        TechRiskDomainVo domain = domainService.queryById(domainId);
        Assert.notNull(domain, "所属领域不存在");
        Assert.isTrue(domain.isActive(), "所属领域已停用");
    }

    private TechRiskObjectCategory assertParent(String domainId, String parentId, String currentId) {
        if (parentId == null || parentId.isEmpty()) {
            return null;
        }
        Assert.isTrue(!parentId.equals(currentId), "父级分类不能是自身");
        TechRiskObjectCategory parent = objectCategoryDao.selectById(parentId);
        Assert.notNull(parent, "父级对象分类不存在");
        Assert.isTrue(parent.isActive() && domainId.equals(parent.getDomainId()),
            "父级对象分类必须属于同一启用领域");
        return parent;
    }

    private void applyCategoryCode(TechRiskObjectCategoryAddVo addVo,
        TechRiskObjectCategory parent) {
        String categoryCode = addVo.getCategoryCode() == null
            ? "" : addVo.getCategoryCode().trim();
        if (!categoryCode.isEmpty()) {
            Assert.isNull(objectCategoryDao.selectByDomainAndCode(addVo.getDomainId(), categoryCode),
                "对象分类编码已存在");
            addVo.setCategoryCode(categoryCode);
            return;
        }
        String parentCode = parent == null ? "" : parent.getCategoryCode();
        String codePrefix = TechRiskObjectCategoryCodeRules.createUniqueCode(parentCode,
            addVo.getCategoryName(), java.util.Collections.emptyList());
        List<String> existingCodes = objectCategoryDao.selectCodesByPrefix(addVo.getDomainId(),
            codePrefix);
        addVo.setCategoryCode(TechRiskObjectCategoryCodeRules.createUniqueCode(parentCode,
            addVo.getCategoryName(), existingCodes));
    }

    private void applyModifiedCategoryCode(TechRiskObjectCategoryModifyVo modifyVo,
        TechRiskObjectCategory entity) {
        String requestedCode = modifyVo.getCategoryCode() == null
            ? "" : modifyVo.getCategoryCode().trim();
        if (requestedCode.isEmpty()) {
            modifyVo.setCategoryCode(entity.getCategoryCode());
            return;
        }
        if (!requestedCode.equals(entity.getCategoryCode())) {
            TechRiskObjectCategory codeOwner = objectCategoryDao.selectByDomainAndCode(
                entity.getDomainId(), requestedCode);
            Assert.isTrue(codeOwner == null || entity.getId().equals(codeOwner.getId()),
                "对象分类编码已存在");
        }
        modifyVo.setCategoryCode(requestedCode);
    }

    private TechRiskObjectCategory findCategoryByName(
        List<TechRiskObjectCategory> categories, String categoryName) {
        return categories.stream()
            .filter(item -> categoryName.equals(item.getCategoryName()))
            .findFirst()
            .orElse(null);
    }

    private boolean containsCategoryName(List<TechRiskObjectCategoryVo> categories,
        String categoryName) {
        return categories.stream()
            .anyMatch(item -> categoryName.equals(item.getCategoryName()));
    }

    /** 将新增分类按 100 条切分，每批只调用一次 Mapper，不循环提交事务。 */
    private void executeInsertBatches(List<TechRiskObjectCategory> categories) {
        for (int start = 0; start < categories.size(); start += SYNC_BATCH_SIZE) {
            int end = Math.min(start + SYNC_BATCH_SIZE, categories.size());
            objectCategoryDao.insertBatch(categories.subList(start, end));
        }
    }

    /** 将恢复分类按 100 条切分，每批只调用一次 Mapper，不循环提交事务。 */
    private void executeUpdateBatches(List<TechRiskObjectCategory> categories) {
        for (int start = 0; start < categories.size(); start += SYNC_BATCH_SIZE) {
            int end = Math.min(start + SYNC_BATCH_SIZE, categories.size());
            objectCategoryDao.updateBatch(categories.subList(start, end));
        }
    }

    private String currentUserNo() {
        return AuthContextHolder.getPrincipal() == null ? "SYSTEM"
            : AuthContextHolder.getPrincipal().getUserNo();
    }
}
