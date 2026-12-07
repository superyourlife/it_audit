/*
 * <p>文件名称: TechRiskRatingSegmentServiceImpl.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service.impl;

import com.szkingdom.audit.module.techrisk.dao.TechRiskRatingSegmentDao;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRatingSegment;
import com.szkingdom.audit.module.techrisk.pojo.TechRiskRatingSegmentRules;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRatingSegmentAddVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRatingSegmentDelVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRatingSegmentModifyVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRatingSegmentQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskRatingSegmentVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskRatingStandardVo;
import com.szkingdom.audit.module.techrisk.service.TechRiskRatingSegmentService;
import com.szkingdom.audit.module.techrisk.service.TechRiskRatingStandardService;
import com.szkingdom.koca.idgenerator.IdGenerator;
import org.springframework.beans.BeanUtils;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import jakarta.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service("techRiskRatingSegmentService")
public class TechRiskRatingSegmentServiceImpl implements TechRiskRatingSegmentService {

    @Resource
    private TechRiskRatingSegmentDao segmentDao;

    @Resource
    private IdGenerator idGenerator;

    @Lazy
    @Resource
    private TechRiskRatingStandardService standardService;

    @Override
    public List<TechRiskRatingSegmentVo> query(TechRiskRatingSegmentQueryVo queryVo) {
        List<TechRiskRatingSegment> segments = queryByStandardId(queryVo.getStandardId());
        List<TechRiskRatingSegmentVo> result = new ArrayList<>();
        for (TechRiskRatingSegment segment : segments) {
            if (hasGradeName(queryVo.getGradeName())
                && !segment.getGradeName().contains(queryVo.getGradeName())) {
                continue;
            }
            result.add(toVo(segment));
        }
        return result;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String add(TechRiskRatingSegmentAddVo addVo) {
        requireEditableStandard(addVo.getStandardId());
        List<TechRiskRatingSegment> segments = new ArrayList<>(
            queryByStandardId(addVo.getStandardId()));
        TechRiskRatingSegment segment = TechRiskRatingSegment.createFrom(addVo, idGenerator);
        segments.add(segment);
        replace(addVo.getStandardId(), segments);
        return segment.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void modify(TechRiskRatingSegmentModifyVo modifyVo) {
        requireEditableStandard(modifyVo.getStandardId());
        TechRiskRatingSegment segment = requireSegment(modifyVo.getId());
        assertOwnership(segment, modifyVo.getStandardId());
        segment.updateFrom(modifyVo);
        List<TechRiskRatingSegment> segments = new ArrayList<>(
            queryByStandardId(modifyVo.getStandardId()));
        boolean replaced = false;
        for (int index = 0; index < segments.size(); index++) {
            if (segment.getId().equals(segments.get(index).getId())) {
                segments.set(index, segment);
                replaced = true;
                break;
            }
        }
        Assert.isTrue(replaced, "评级分段不存在");
        replace(modifyVo.getStandardId(), segments);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void remove(TechRiskRatingSegmentDelVo delVo) {
        requireEditableStandard(delVo.getStandardId());
        TechRiskRatingSegment segment = requireSegment(delVo.getId());
        assertOwnership(segment, delVo.getStandardId());
        List<TechRiskRatingSegment> segments = new ArrayList<>(
            queryByStandardId(delVo.getStandardId()));
        Assert.isTrue(segments.size() > 1, "评级标准至少保留一个评级分段");
        segments.removeIf(item -> delVo.getId().equals(item.getId()));
        replace(delVo.getStandardId(), segments);
    }

    @Override
    public List<TechRiskRatingSegment> queryByStandardId(String standardId) {
        return segmentDao.selectByStandardId(standardId);
    }

    @Override
    public List<TechRiskRatingSegment> queryByStandardIds(List<String> standardIds) {
        if (standardIds == null || standardIds.isEmpty()) {
            return Collections.emptyList();
        }
        return segmentDao.selectByStandardIds(standardIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void replace(String standardId, List<TechRiskRatingSegment> segments) {
        validateSegments(segments);
        List<TechRiskRatingSegment> sorted = new ArrayList<>(segments);
        // 保存顺序为高分档在前；空下限按 -∞ 处理，始终排在最后。
        sorted.sort((left, right) -> {
            if (left.getLowerScore() == null) {
                return right.getLowerScore() == null ? 0 : 1;
            }
            return right.getLowerScore() == null ? -1
                : right.getLowerScore().compareTo(left.getLowerScore());
        });
        int generatedIdCount = 0;
        for (TechRiskRatingSegment segment : sorted) {
            if (!standardId.equals(segment.getStandardId()) || segment.getId() == null) {
                generatedIdCount++;
            }
        }
        List<String> generatedIds = generatedIdCount == 0 ? Collections.emptyList()
            : idGenerator.getIdList("TECH_RISK_RATING_SEGMENT", generatedIdCount);
        int generatedIdIndex = 0;
        List<TechRiskRatingSegment> entities = new ArrayList<>();
        for (int index = 0; index < sorted.size(); index++) {
            TechRiskRatingSegment source = sorted.get(index);
            String id = standardId.equals(source.getStandardId()) && source.getId() != null
                ? source.getId() : generatedIds.get(generatedIdIndex++);
            entities.add(TechRiskRatingSegment.create(standardId, source, index + 1, id));
        }
        segmentDao.deleteByStandardId(standardId);
        Assert.isTrue(segmentDao.insertBatch(entities) == entities.size(), "评级分段保存失败");
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void removeByStandardId(String standardId) {
        segmentDao.deleteByStandardId(standardId);
    }

    private void validateSegments(List<TechRiskRatingSegment> segments) {
        String validationMessage = TechRiskRatingSegmentRules.validationMessage(segments);
        Assert.isNull(validationMessage, validationMessage);
    }

    private TechRiskRatingSegment requireSegment(String id) {
        TechRiskRatingSegment segment = segmentDao.selectById(id);
        Assert.notNull(segment, "评级分段不存在");
        return segment;
    }

    private void requireEditableStandard(String standardId) {
        TechRiskRatingStandardVo standard = standardService.queryById(standardId);
        Assert.isTrue(standard.isActive(), "评级标准已停用，不允许修改评级分段");
    }

    private void assertOwnership(TechRiskRatingSegment segment, String standardId) {
        Assert.isTrue(standardId.equals(segment.getStandardId()),
            "评级分段不属于指定评级标准");
    }

    private boolean hasGradeName(String gradeName) {
        return gradeName != null && !gradeName.isEmpty();
    }

    private TechRiskRatingSegmentVo toVo(TechRiskRatingSegment segment) {
        TechRiskRatingSegmentVo vo = new TechRiskRatingSegmentVo();
        BeanUtils.copyProperties(segment, vo);
        return vo;
    }
}
