/*
 * <p>文件名称: TechRiskDomainServiceImpl.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskDomainDao;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskDomain;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskDomainAddVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskDomainDelVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskDomainModifyVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskDomainQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskDomainVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskDomainService;
import com.szkingdom.koca.admin.tenant.holder.TenantIdHolder;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import com.szkingdom.koca.idgenerator.IdGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import jakarta.annotation.Resource;
import java.util.List;

/** 科技风险评价领域服务实现。 */
@Service("techRiskDomainService")
public class TechRiskDomainServiceImpl implements TechRiskDomainService {

    @Resource
    private TechRiskDomainDao techRiskDomainDao;

    @Resource
    private IdGenerator idGenerator;

    @Override
    public List<TechRiskDomainVo> query(TechRiskDomainQueryVo queryVo) {
        TechRiskDomainQueryVo effectiveQuery = queryVo == null
            ? new TechRiskDomainQueryVo() : queryVo;
        // 模型属于租户数据，统计口径必须与模型列表的当前租户一致。
        effectiveQuery.setTenantId(TenantIdHolder.getTenantId());
        return techRiskDomainDao.selectByQuery(effectiveQuery);
    }

    @Override
    public TechRiskDomainVo queryById(String id) {
        TechRiskDomain domain = techRiskDomainDao.selectById(id);
        Assert.notNull(domain, "领域不存在");
        return TechRiskDomainVo.from(domain);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String add(TechRiskDomainAddVo addVo) {
        Assert.isNull(techRiskDomainDao.selectByCode(addVo.getDomainCode()), "领域编码已存在");
        TechRiskDomain entity = TechRiskDomain.createFrom(addVo, currentUserNo(), idGenerator);
        Assert.isTrue(techRiskDomainDao.insert(entity) == 1, "领域新增失败");
        return entity.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void modify(TechRiskDomainModifyVo modifyVo) {
        TechRiskDomain existing = techRiskDomainDao.selectById(modifyVo.getId());
        Assert.notNull(existing, "领域不存在");
        existing.updateFrom(modifyVo, currentUserNo());
        Assert.isTrue(techRiskDomainDao.update(existing) == 1, "领域已被其他用户修改，请刷新后重试");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(TechRiskDomainDelVo delVo) {
        TechRiskDomain existing = techRiskDomainDao.selectById(delVo.getId());
        Assert.notNull(existing, "领域不存在");
        Assert.isTrue(techRiskDomainDao.countRelated(delVo.getId()) == 0, "领域存在关联数据，不允许删除");
        Assert.isTrue(techRiskDomainDao.delete(delVo.getId(), delVo.getRevision()) == 1,
            "领域已被其他用户修改，请刷新后重试");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateDefaultTimeStrategy(String domainId, String strategyId) {
        TechRiskDomain domain = techRiskDomainDao.selectById(domainId);
        Assert.notNull(domain, "领域不存在");
        Assert.isTrue(domain.isActive(), "领域已停用");
        domain.changeDefaultTimeStrategy(strategyId, currentUserNo());
        Assert.isTrue(techRiskDomainDao.update(domain) == 1,
            "领域已被其他用户修改，请刷新后重试");
    }

    private String currentUserNo() {
        return AuthContextHolder.getPrincipal() == null ? "SYSTEM" : AuthContextHolder.getPrincipal().getUserNo();
    }
}
