package com.szkingdom.module.ledger.dao;

import com.szkingdom.module.dataReport.vo.response.DictItemInfo;
import com.szkingdom.module.ledger.model.SecurityEventLedger;
import com.szkingdom.module.ledger.vo.request.SecurityEventPageRequest;
import com.szkingdom.module.ledger.vo.response.SecurityEventVo;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface SecurityEventLedgerDao {

    List<SecurityEventVo> selectPage(SecurityEventPageRequest request);

    List<SecurityEventVo> selectForExport(SecurityEventPageRequest request);

    SecurityEventLedger selectById(@Param("id") String id);

    int insert(SecurityEventLedger event);

    int update(SecurityEventLedger event);

    int logicalDelete(@Param("id") String id, @Param("updatedBy") String updatedBy);

    int logicalDeleteBatch(@Param("ids") List<String> ids, @Param("updatedBy") String updatedBy);

    List<DictItemInfo> selectDictItems(@Param("dictCodes") List<String> dictCodes);
}
