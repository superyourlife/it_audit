package com.szkingdom.module.ledger.service;

import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.ledger.vo.request.InternetAssetLedgerPageRequest;
import com.szkingdom.module.ledger.vo.request.InternetAssetLedgerQueryRequest;
import com.szkingdom.module.ledger.vo.response.InternetAssetLedgerVo;

import java.util.List;

public interface InternetAssetLedgerService {

    List<InternetAssetLedgerVo> queryPage(InternetAssetLedgerPageRequest request);

    InternetAssetLedgerVo detail(InternetAssetLedgerQueryRequest request);

    DocUtil.DownloadFile export(InternetAssetLedgerQueryRequest request);
}
