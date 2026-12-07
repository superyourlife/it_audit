/*
 * <p>文件名称: TechRiskRatingSegmentService.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.service;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskRatingSegment;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRatingSegmentAddVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRatingSegmentDelVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRatingSegmentModifyVo;
import com.szkingdom.audit.module.techrisk.pojo.kocavo.TechRiskRatingSegmentQueryVo;
import com.szkingdom.audit.module.techrisk.pojo.vo.TechRiskRatingSegmentVo;

import java.util.List;

public interface TechRiskRatingSegmentService {

    List<TechRiskRatingSegmentVo> query(TechRiskRatingSegmentQueryVo queryVo);

    String add(TechRiskRatingSegmentAddVo addVo);

    void modify(TechRiskRatingSegmentModifyVo modifyVo);

    void remove(TechRiskRatingSegmentDelVo delVo);

    List<TechRiskRatingSegment> queryByStandardId(String standardId);

    List<TechRiskRatingSegment> queryByStandardIds(List<String> standardIds);

    void replace(String standardId, List<TechRiskRatingSegment> segments);

    void removeByStandardId(String standardId);
}
