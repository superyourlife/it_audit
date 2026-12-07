package com.szkingdom.module.ledger.service;

import com.szkingdom.koca.core.protocol.PageListResult;
import com.szkingdom.module.ledger.vo.request.InstitutionArchivePageRequest;
import com.szkingdom.module.ledger.vo.response.InstitutionArchiveFilterOptionVo;
import com.szkingdom.module.ledger.vo.response.InstitutionArchiveIndicatorResultVo;
import com.szkingdom.module.ledger.vo.response.InstitutionArchivePageVo;
import com.szkingdom.module.ledger.vo.response.InstitutionArchiveRowVo;

import java.util.List;

public interface InstitutionArchiveService {

    List<InstitutionArchivePageVo> queryPages();

    InstitutionArchiveIndicatorResultVo queryIndicators(InstitutionArchivePageRequest request);

    List<InstitutionArchiveFilterOptionVo> queryFilterOptions(InstitutionArchivePageRequest request);

    String queryLatestReportYear(InstitutionArchivePageRequest request);

    PageListResult<InstitutionArchiveRowVo> queryPage(InstitutionArchivePageRequest request);
}
