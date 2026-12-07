package com.szkingdom.module.ledger.service;

import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.dataReport.vo.response.DictItemInfo;
import com.szkingdom.module.ledger.vo.request.SecurityEventIdRequest;
import com.szkingdom.module.ledger.vo.request.SecurityEventPageRequest;
import com.szkingdom.module.ledger.vo.request.SecurityEventSaveRequest;
import com.szkingdom.module.ledger.vo.response.SecurityEventVo;

import java.util.List;
import java.util.Map;

public interface SecurityEventLedgerService {

    List<SecurityEventVo> queryPage(SecurityEventPageRequest request);

    String save(SecurityEventSaveRequest request);

    String update(SecurityEventSaveRequest request);

    void delete(SecurityEventIdRequest request);

    void batchDelete(SecurityEventIdRequest request);

    Map<String, List<DictItemInfo>> dict();

    DocUtil.DownloadFile export(SecurityEventPageRequest request);
}
