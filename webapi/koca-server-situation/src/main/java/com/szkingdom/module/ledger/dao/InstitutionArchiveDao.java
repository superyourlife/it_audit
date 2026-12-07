package com.szkingdom.module.ledger.dao;

import com.szkingdom.module.dataReport.dto.IndicatorDataDTO;
import com.szkingdom.module.ledger.model.InstitutionArchiveGroupKey;
import com.szkingdom.module.ledger.model.InstitutionArchiveOrgProfile;
import com.szkingdom.module.ledger.model.InstitutionArchiveScope;
import com.szkingdom.module.ledger.vo.request.InstitutionArchivePageRequest;
import com.szkingdom.module.ledger.vo.response.InstitutionArchiveFilterOptionVo;
import com.szkingdom.module.ledger.vo.response.InstitutionArchiveIndicatorVo;
import com.szkingdom.module.ledger.vo.response.InstitutionArchivePageVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface InstitutionArchiveDao {

    List<InstitutionArchivePageVo> selectTopPages();

    List<InstitutionArchiveIndicatorVo> selectIndicators(InstitutionArchiveScope scope);

    List<InstitutionArchiveIndicatorVo> selectIndicatorsByCodes(
            @Param("indicatorCodes") List<String> indicatorCodes);

    String selectLatestReportYear(InstitutionArchiveScope scope);

    List<InstitutionArchiveFilterOptionVo> selectFilterOptions(
            @Param("reportYear") String reportYear,
            @Param("indicatorCode") String indicatorCode,
            @Param("regionName") String regionName);

    List<InstitutionArchiveGroupKey> selectPageGroups(InstitutionArchivePageRequest request);

    List<IndicatorDataDTO> selectPageIndicatorData(
            @Param("reportYear") String reportYear,
            @Param("indicatorCodes") List<String> indicatorCodes,
            @Param("groupKeys") List<InstitutionArchiveGroupKey> groupKeys);

    List<InstitutionArchiveOrgProfile> selectOrgProfiles(
            @Param("reportYear") String reportYear,
            @Param("orgCodes") List<String> orgCodes);
}
