/*
 * <p>文件名称: TechRiskMetricTypeServiceImpl.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskMetricTypeDao;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetricType;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskMetricUsage;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskObjectCategoryCodeRules;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricTypeAddVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricTypeDelVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricTypeModifyVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricTypeQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricTypeSortItemVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskMetricTypeSortVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskDomainVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskMetricTypeVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskDomainService;
import com.szkingdom.audit.module.techrisk.service.TechRiskMetricTypeService;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import com.szkingdom.koca.idgenerator.IdGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import jakarta.annotation.Resource;
import java.sql.Timestamp;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/** 科技风险指标分类服务实现。 */
@Service("techRiskMetricTypeService")
public class TechRiskMetricTypeServiceImpl implements TechRiskMetricTypeService {

    @Resource
    private TechRiskMetricTypeDao techRiskMetricTypeDao;

    @Resource
    private TechRiskDomainService domainService;

    @Resource
    private IdGenerator idGenerator;

    @Override
    public List<TechRiskMetricTypeVo> query(TechRiskMetricTypeQueryVo queryVo) {
        Assert.notNull(queryVo, "查询参数不能为空");
        assertSingleUsage(queryVo.getTypeUsage());
        return techRiskMetricTypeDao.selectByQuery(queryVo);
    }

    @Override
    public TechRiskMetricTypeVo queryById(String id) {
        TechRiskMetricType metricType = techRiskMetricTypeDao.selectById(id);
        Assert.notNull(metricType, "指标分类不存在");
        return TechRiskMetricTypeVo.from(metricType);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String add(TechRiskMetricTypeAddVo addVo) {
        assertSingleUsage(addVo.getTypeUsage());
        assertActiveDomain(addVo.getDomainId());
        TechRiskMetricType parent = assertParent(addVo.getDomainId(), addVo.getTypeUsage(),
            addVo.getParentId(), null);
        applyTypeCode(addVo, parent);
        TechRiskMetricType entity = TechRiskMetricType.createFrom(addVo, currentUserNo(), idGenerator);
        Assert.isTrue(techRiskMetricTypeDao.insert(entity) == 1, "指标分类新增失败");
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void modify(TechRiskMetricTypeModifyVo modifyVo) {
        TechRiskMetricType existing = techRiskMetricTypeDao.selectById(modifyVo.getId());
        Assert.notNull(existing, "指标分类不存在");
        Assert.isTrue(existing.isActive(), "指标分类已停用，不允许修改");
        Assert.isTrue(existing.getTypeUsage().equals(modifyVo.getTypeUsage()),
            "指标分类用途不允许修改");
        assertParent(existing.getDomainId(), existing.getTypeUsage(), modifyVo.getParentId(),
            existing.getId());
        existing.updateFrom(modifyVo, currentUserNo());
        Assert.isTrue(techRiskMetricTypeDao.update(existing) == 1,
            "指标分类已被其他用户修改，请刷新后重试");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void sort(TechRiskMetricTypeSortVo sortVo) {
        Assert.notNull(sortVo, "指标分类排序参数不能为空");
        assertSingleUsage(sortVo.getTypeUsage());
        assertActiveDomain(sortVo.getDomainId());
        Assert.notEmpty(sortVo.getItems(), "指标分类排序项不能为空");
        String parentId = normalizeParentId(sortVo.getParentId());
        Set<String> ids = new HashSet<>();
        Set<Integer> sortNos = new HashSet<>();
        for (TechRiskMetricTypeSortItemVo item : sortVo.getItems()) {
            Assert.notNull(item, "指标分类排序项不能为空");
            Assert.hasText(item.getId(), "指标分类主键不能为空");
            Assert.notNull(item.getRevision(), "乐观锁版本不能为空");
            Assert.isTrue(item.getSortNo() != null && item.getSortNo() > 0,
                "排序号必须大于0");
            Assert.isTrue(ids.add(item.getId()), "指标分类排序项不能重复");
            Assert.isTrue(sortNos.add(item.getSortNo()), "指标分类排序号不能重复");
            TechRiskMetricType existing = techRiskMetricTypeDao.selectById(item.getId());
            Assert.notNull(existing, "指标分类不存在");
            Assert.isTrue(existing.isActive(), "指标分类已停用，不允许排序");
            Assert.isTrue(sortVo.getDomainId().equals(existing.getDomainId()),
                "仅允许同一领域的指标分类排序");
            Assert.isTrue(sortVo.getTypeUsage().equals(existing.getTypeUsage()),
                "仅允许同一用途的指标分类排序");
            Assert.isTrue(Objects.equals(parentId, normalizeParentId(existing.getParentId())),
                "仅允许同级指标分类排序");
            Assert.isTrue(item.getRevision().equals(existing.getRevision()),
                "指标分类已被其他用户修改，请刷新后重试");
        }
        Timestamp modifiedTime = new Timestamp(System.currentTimeMillis());
        String userNo = currentUserNo();
        for (TechRiskMetricTypeSortItemVo item : sortVo.getItems()) {
            Assert.isTrue(techRiskMetricTypeDao.updateSortNo(item.getId(), item.getRevision(),
                item.getSortNo(), userNo, modifiedTime) == 1,
                "指标分类已被其他用户修改，请刷新后重试");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(TechRiskMetricTypeDelVo delVo) {
        TechRiskMetricType existing = techRiskMetricTypeDao.selectById(delVo.getId());
        Assert.notNull(existing, "指标分类不存在");
        Assert.isTrue(techRiskMetricTypeDao.countMetrics(existing.getId()) == 0,
            "指标分类存在关联指标，不允许删除");
        Assert.isTrue(techRiskMetricTypeDao.countChildren(existing.getId()) == 0,
            "指标分类存在下级分类，不允许删除");
        existing.setRevision(delVo.getRevision());
        existing.markDeleted(currentUserNo());
        Assert.isTrue(techRiskMetricTypeDao.deactivate(existing) == 1,
            "指标分类已被其他用户修改，请刷新后重试");
    }

    private void assertActiveDomain(String domainId) {
        TechRiskDomainVo domain = domainService.queryById(domainId);
        Assert.isTrue(domain.isActive(), "所属领域已停用");
    }

    private void assertSingleUsage(Integer typeUsage) {
        Assert.isTrue(TechRiskMetricUsage.isSingleUsage(typeUsage), "指标分类用途只能是评分或统计");
    }

    private TechRiskMetricType assertParent(String domainId, Integer typeUsage, String parentId,
        String currentId) {
        if (parentId == null || parentId.isEmpty()) {
            return null;
        }
        Assert.isTrue(!parentId.equals(currentId), "父级分类不能是自身");
        TechRiskMetricType parent = techRiskMetricTypeDao.selectById(parentId);
        Assert.notNull(parent, "父级指标分类不存在");
        Assert.isTrue(parent.isActive(), "父级指标分类已停用");
        Assert.isTrue(domainId.equals(parent.getDomainId()), "父级指标分类必须属于同一领域");
        Assert.isTrue(typeUsage.equals(parent.getTypeUsage()), "父级指标分类必须属于同一用途");
        return parent;
    }

    private void applyTypeCode(TechRiskMetricTypeAddVo addVo, TechRiskMetricType parent) {
        String requestedCode = addVo.getTypeCode() == null ? "" : addVo.getTypeCode().trim();
        if (!requestedCode.isEmpty()) {
            Assert.isNull(techRiskMetricTypeDao.selectByDomainAndCode(addVo.getDomainId(),
                addVo.getTypeUsage(), requestedCode), "指标分类编码已存在");
            addVo.setTypeCode(requestedCode);
            return;
        }
        String parentCode = parent == null ? "" : parent.getTypeCode();
        String codePrefix = TechRiskObjectCategoryCodeRules.createUniqueCode(parentCode,
            addVo.getTypeName(), java.util.Collections.emptyList());
        List<String> existingCodes = techRiskMetricTypeDao.selectCodesByPrefix(
            addVo.getDomainId(), addVo.getTypeUsage(), codePrefix);
        addVo.setTypeCode(TechRiskObjectCategoryCodeRules.createUniqueCode(parentCode,
            addVo.getTypeName(), existingCodes));
    }

    private String currentUserNo() {
        return AuthContextHolder.getPrincipal() == null ? "SYSTEM"
            : AuthContextHolder.getPrincipal().getUserNo();
    }

    private String normalizeParentId(String parentId) {
        return parentId == null || parentId.trim().isEmpty() ? null : parentId.trim();
    }
}
