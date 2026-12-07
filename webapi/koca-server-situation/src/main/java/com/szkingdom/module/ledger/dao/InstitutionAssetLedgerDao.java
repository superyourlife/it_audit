package com.szkingdom.module.ledger.dao;

import com.szkingdom.module.ledger.vo.request.InstitutionAssetLedgerPageRequest;
import com.szkingdom.module.ledger.vo.request.InstitutionAssetLedgerQueryRequest;
import com.szkingdom.module.ledger.vo.response.InstitutionAssetLedgerVo;

import java.util.List;

public interface InstitutionAssetLedgerDao {

    List<InstitutionAssetLedgerVo> selectPage(InstitutionAssetLedgerPageRequest request);

    List<InstitutionAssetLedgerVo> selectForExport(InstitutionAssetLedgerQueryRequest request);

    List<String> selectLedgerReportYears(@org.apache.ibatis.annotations.Param("regionName") String regionName);

    List<String> selectLedgerCsrcRegionNames(@org.apache.ibatis.annotations.Param("regionName") String regionName);

    List<String> selectLedgerOrgTypes(@org.apache.ibatis.annotations.Param("regionName") String regionName);
}
