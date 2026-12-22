package com.szkingdom.module.ledger.dao;

import com.szkingdom.module.ledger.vo.request.InternetAssetLedgerPageRequest;
import com.szkingdom.module.ledger.vo.request.InternetAssetLedgerQueryRequest;
import com.szkingdom.module.ledger.vo.response.InternetAssetLedgerVo;

import java.util.List;

public interface InternetAssetLedgerDao {

    List<InternetAssetLedgerVo> selectPage(InternetAssetLedgerPageRequest request);

    List<InternetAssetLedgerVo> selectDetails(InternetAssetLedgerQueryRequest request);

    List<InternetAssetLedgerVo> selectForExport(InternetAssetLedgerQueryRequest request);
}
