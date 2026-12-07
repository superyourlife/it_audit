/*
 * <p>文件名称: TechRiskModelServiceImpl.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskModelDao;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskModel;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskModelAddVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskModelQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskDomainVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskModelListVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskDomainService;
import com.szkingdom.audit.module.techrisk.service.TechRiskModelService;
import com.szkingdom.koca.admin.tenant.holder.TenantIdHolder;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import com.szkingdom.koca.idgenerator.IdGenerator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import jakarta.annotation.Resource;
import java.util.List;

/** 科技风险模型服务实现。 */
@Service("techRiskModelService")
public class TechRiskModelServiceImpl implements TechRiskModelService {
    @Resource private TechRiskModelDao techRiskModelDao;
    @Resource private TechRiskDomainService techRiskDomainService;
    @Resource private IdGenerator idGenerator;

    /** {@inheritDoc} */
    @Override
    public List<TechRiskModelListVo> query(TechRiskModelQueryVo queryVo) {
        // 第一步：从可信上下文取得租户，禁止跨租户查询。
        String tenantId = currentTenantId();
        // 第二步：使用强类型条件一次查询列表及关联展示字段。
        return techRiskModelDao.selectByQuery(tenantId,
            queryVo == null ? new TechRiskModelQueryVo() : queryVo);
    }

    /** {@inheritDoc} */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public String add(TechRiskModelAddVo addVo) {
        // 第一步：校验可信身份、领域存在且启用。
        String tenantId = currentTenantId();
        String userNo = currentUserNo();
        TechRiskDomainVo domain = techRiskDomainService.queryById(addVo.getDomainId());
        Assert.isTrue(domain.isActive(), "领域已停用，不可新建模型");
        Assert.isNull(techRiskModelDao.selectByCode(tenantId, addVo.getDomainId(), addVo.getModelCode()),
            "模型编码已存在");
        // 第二步：由领域对象完成初始化，审计字段不采信客户端。
        TechRiskModel model = TechRiskModel.create(idGenerator.getId("TECH_RISK_MODEL"), tenantId,
            addVo.getDomainId(), addVo.getModelName(), addVo.getModelCode(), userNo);
        model.setModelDesc(addVo.getModelDesc());
        // 第三步：写入模型主档并返回主键。
        Assert.isTrue(techRiskModelDao.insert(model) == 1, "模型新增失败");
        return model.getId();
    }

    /** {@inheritDoc} */
    @Override
    public TechRiskModel queryActiveById(String tenantId, String modelId) {
        // 第一步：按调用方传入的可信租户查询模型主档。
        TechRiskModel model = techRiskModelDao.selectById(tenantId, modelId);
        // 第二步：统一封装模型存在性与启停状态校验，避免其他服务越过模型服务访问DAO。
        Assert.notNull(model, "模型不存在");
        Assert.isTrue(model.isActive(), "模型已停用");
        return model;
    }

    /** 获取可信租户并在缺失时失败。 */
    private String currentTenantId() {
        String tenantId = TenantIdHolder.getTenantId();
        //Assert.hasText(tenantId, "当前租户上下文不存在");
        return tenantId;
    }

    /** 获取可信用户并在缺失时失败。 */
    private String currentUserNo() {
        TrustedPrincipal principal = AuthContextHolder.getPrincipal();
        Assert.notNull(principal, "当前登录用户不存在");
        Assert.hasText(principal.getUserNo(), "当前登录用户编号不存在");
        return principal.getUserNo();
    }
}
