package com.szkingdom.module.ledger.service;

import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.ledger.vo.request.InstitutionAssetLedgerPageRequest;
import com.szkingdom.module.ledger.vo.request.InstitutionAssetLedgerQueryRequest;
import com.szkingdom.module.ledger.vo.response.InstitutionAssetLedgerVo;
import com.szkingdom.module.ledger.vo.response.LedgerFilterOptionsVo;

import java.util.List;

public interface InstitutionAssetLedgerService {

    List<InstitutionAssetLedgerVo> queryPage(InstitutionAssetLedgerPageRequest request);

    DocUtil.DownloadFile export(InstitutionAssetLedgerQueryRequest request);

    LedgerFilterOptionsVo filterOptions();
}
