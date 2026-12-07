/*
 * <p>文件名称: TechRiskRatingStandardServiceImpl.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskRatingStandardDao;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRatingSegment;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRatingStandard;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRatingStandardAddVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRatingStandardDelVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRatingStandardModifyVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRatingStandardQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskDomainVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskRatingStandardVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskDomainService;
import com.szkingdom.audit.module.techrisk.service.TechRiskRatingSegmentService;
import com.szkingdom.audit.module.techrisk.service.TechRiskRatingStandardService;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import com.szkingdom.koca.idgenerator.IdGenerator;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service("techRiskRatingStandardService")
public class TechRiskRatingStandardServiceImpl implements TechRiskRatingStandardService {

    @Resource
    private TechRiskRatingStandardDao standardDao;

    @Resource
    private TechRiskRatingSegmentService segmentService;

    @Resource
    private TechRiskDomainService domainService;

    @Resource
    private IdGenerator idGenerator;

    @Override
    public List<TechRiskRatingStandardVo> query(TechRiskRatingStandardQueryVo queryVo) {
        TechRiskRatingStandardQueryVo effectiveQuery = queryVo == null
            ? new TechRiskRatingStandardQueryVo() : queryVo;
        List<TechRiskRatingStandard> standards = standardDao.selectByQuery(effectiveQuery);
        if (standards.isEmpty()) {
            return Collections.emptyList();
        }
        List<String> standardIds = new ArrayList<>();
        for (TechRiskRatingStandard standard : standards) {
            standardIds.add(standard.getId());
        }
        List<TechRiskRatingSegment> allSegments = segmentService.queryByStandardIds(standardIds);
        List<TechRiskDomainVo> domains = domainService.query(null);
        List<TechRiskRatingStandardVo> result = new ArrayList<>();
        for (TechRiskRatingStandard standard : standards) {
            List<TechRiskRatingSegment> segments = new ArrayList<>();
            for (TechRiskRatingSegment segment : allSegments) {
                if (standard.getId().equals(segment.getStandardId())) {
                    segments.add(segment);
                }
            }
            result.add(toVo(standard, segments, findDomainName(domains, standard.getDomainId())));
        }
        return result;
    }

    @Override
    public TechRiskRatingStandardVo queryById(String id) {
        TechRiskRatingStandard standard = requireStandard(id);
        TechRiskDomainVo domain = domainService.queryById(standard.getDomainId());
        return toVo(standard, segmentService.queryByStandardId(id), domain.getDomainName());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String add(TechRiskRatingStandardAddVo addVo) {
        validateDomain(addVo.getDomainId());
        assertUniqueName(addVo.getDomainId(), addVo.getStandardName(), null);
        TechRiskRatingStandard standard = TechRiskRatingStandard.createFrom(addVo,
            currentUserNo(), idGenerator);
        Assert.isTrue(standardDao.insert(standard) == 1, "评级标准新增失败");
        segmentService.replace(standard.getId(), addVo.getSegments());
        return standard.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void modify(TechRiskRatingStandardModifyVo modifyVo) {
        TechRiskRatingStandard standard = requireStandard(modifyVo.getId());
        Assert.isTrue(standard.isActive(), "评级标准已停用，不允许修改");
        Assert.isTrue(standard.getDomainId().equals(modifyVo.getDomainId()),
            "评级标准所属领域不允许修改");
        validateDomain(standard.getDomainId());
        assertUniqueName(standard.getDomainId(), modifyVo.getStandardName(), standard.getId());
        standard.updateFrom(modifyVo, currentUserNo());
        Assert.isTrue(standardDao.update(standard) == 1,
            "评级标准已被其他用户修改，请刷新后重试");
        segmentService.replace(standard.getId(), modifyVo.getSegments());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(TechRiskRatingStandardDelVo delVo) {
        TechRiskRatingStandard standard = requireStandard(delVo.getId());
        standard.setRevision(delVo.getRevision());
        standard.markDeleted(currentUserNo());
        Assert.isTrue(standardDao.deactivate(standard) == 1,
            "评级标准已被其他用户修改，请刷新后重试");
        segmentService.removeByStandardId(standard.getId());
    }

    private TechRiskRatingStandardVo toVo(TechRiskRatingStandard standard,
        List<TechRiskRatingSegment> segments, String domainName) {
        TechRiskRatingStandardVo vo = new TechRiskRatingStandardVo();
        BeanUtils.copyProperties(standard, vo);
        vo.setSegments(segments);
        vo.setSegmentCount(segments.size());
        vo.setDomainName(domainName);
        return vo;
    }

    private String findDomainName(List<TechRiskDomainVo> domains, String domainId) {
        for (TechRiskDomainVo domain : domains) {
            if (domainId.equals(domain.getId())) {
                return domain.getDomainName();
            }
        }
        return domainId;
    }

    private TechRiskRatingStandard requireStandard(String id) {
        TechRiskRatingStandard standard = standardDao.selectById(id);
        Assert.notNull(standard, "评级标准不存在");
        return standard;
    }

    private void validateDomain(String domainId) {
        TechRiskDomainVo domain = domainService.queryById(domainId);
        Assert.isTrue(domain.isActive(), "所属领域已停用");
    }

    private void assertUniqueName(String domainId, String standardName, String currentId) {
        TechRiskRatingStandard duplicate = standardDao.selectByDomainAndName(domainId,
            standardName);
        Assert.isTrue(duplicate == null || duplicate.getId().equals(currentId),
            "评级标准名称已存在");
    }

    private String currentUserNo() {
        try {
            return AuthContextHolder.getPrincipal() == null ? "SYSTEM"
                : AuthContextHolder.getPrincipal().getUserNo();
        } catch (RuntimeException exception) {
            return "SYSTEM";
        }
    }
}
