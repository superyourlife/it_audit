/*
 * <p>文件名称: TechRiskRatingSegmentDao.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */
package com.szkingdom.audit.module.techrisk.dao;

import com.szkingdom.audit.module.techrisk.pojo.TechRiskRatingSegment;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface TechRiskRatingSegmentDao {

    TechRiskRatingSegment selectById(@Param("id") String id);

    List<TechRiskRatingSegment> selectByStandardId(@Param("standardId") String standardId);

    List<TechRiskRatingSegment> selectByStandardIds(
        @Param("standardIds") List<String> standardIds);

    int deleteByStandardId(@Param("standardId") String standardId);

    int insertBatch(@Param("entities") List<TechRiskRatingSegment> entities);
}
