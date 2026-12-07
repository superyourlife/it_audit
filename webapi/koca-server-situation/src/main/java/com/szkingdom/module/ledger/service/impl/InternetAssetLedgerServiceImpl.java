package com.szkingdom.module.ledger.service.impl;

import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.ledger.dao.InternetAssetLedgerDao;
import com.szkingdom.module.ledger.model.LedgerAccessScope;
import com.szkingdom.module.ledger.service.InternetAssetLedgerService;
import com.szkingdom.module.ledger.service.LedgerAccessScopeService;
import com.szkingdom.module.ledger.vo.request.InternetAssetLedgerPageRequest;
import com.szkingdom.module.ledger.vo.request.InternetAssetLedgerQueryRequest;
import com.szkingdom.module.ledger.vo.response.InternetAssetLedgerVo;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InternetAssetLedgerServiceImpl implements InternetAssetLedgerService {

    private static final List<String> EXPORT_HEADERS = List.of(
            "机构名称",
            "所属证监局",
            "机构类型",
            "互联网出口地址",
            "互联网主域名"
    );

    private final InternetAssetLedgerDao internetAssetLedgerDao;
    private final LedgerAccessScopeService ledgerAccessScopeService;

    @Override
    public List<InternetAssetLedgerVo> queryPage(InternetAssetLedgerPageRequest request) {
        normalizePageRequest(request);
        applyPageAccessScope(request);
        return internetAssetLedgerDao.selectPage(request);
    }

    @Override
    public InternetAssetLedgerVo detail(InternetAssetLedgerQueryRequest request) {
        normalizeQueryRequest(request);
        request.setOrgCode(requireText(request.getOrgCode(), "机构代码不能为空"));
        if (request.getRecordId() == null || request.getRecordId() <= 0) {
            throw new BizException("200001", "互联网资源记录标识不能为空且必须为正数");
        }
        applyExportAccessScope(request);
        List<InternetAssetLedgerVo> rows = internetAssetLedgerDao.selectForExport(request);
        if (CollectionUtils.isEmpty(rows)) throw new BizException("200001", "机构互联网资产不存在或无权访问");
        return rows.get(0);
    }

    @Override
    public DocUtil.DownloadFile export(InternetAssetLedgerQueryRequest request) {
        normalizeQueryRequest(request);
        applyExportAccessScope(request);
        List<InternetAssetLedgerVo> rows = internetAssetLedgerDao.selectForExport(request);
        return DocUtil.buildXlsxDownloadFile("机构互联网资产台账.xlsx",
                List.of(new DocUtil.SheetData("机构互联网资产台账", EXPORT_HEADERS, buildExportRows(rows))));
    }

    private void normalizePageRequest(InternetAssetLedgerPageRequest request) {
        if (request == null) {
            throw new BizException("200001", "请求参数不能为空");
        }
        normalizeFields(request);
    }

    private void normalizeQueryRequest(InternetAssetLedgerQueryRequest request) {
        if (request == null) {
            throw new BizException("200001", "请求参数不能为空");
        }
        normalizeFields(request);
    }

    private void normalizeFields(InternetAssetLedgerPageRequest request) {
        request.setReportYear(requireText(request.getReportYear(), "报送年度不能为空"));
        request.setOrgCode(trimToNull(request.getOrgCode()));
        request.setOrgNameOrCode(like(trimToNull(request.getOrgNameOrCode())));
        request.setCsrcRegionName(trimToNull(request.getCsrcRegionName()));
        request.setOrgType(trimToNull(request.getOrgType()));
        request.setKeyword(like(trimToNull(request.getKeyword())));
    }

    private void normalizeFields(InternetAssetLedgerQueryRequest request) {
        request.setReportYear(requireText(request.getReportYear(), "报送年度不能为空"));
        request.setOrgCode(trimToNull(request.getOrgCode()));
        request.setOrgNameOrCode(like(trimToNull(request.getOrgNameOrCode())));
        request.setCsrcRegionName(trimToNull(request.getCsrcRegionName()));
        request.setOrgType(trimToNull(request.getOrgType()));
        request.setKeyword(like(trimToNull(request.getKeyword())));
    }

    private void applyPageAccessScope(InternetAssetLedgerPageRequest request) {
        LedgerAccessScope scope = ledgerAccessScopeService.currentScope();
        if (scope.isRegulatorBureau()) {
            request.setCsrcRegionName(scope.getRegionName());
        }
    }

    private void applyExportAccessScope(InternetAssetLedgerQueryRequest request) {
        LedgerAccessScope scope = ledgerAccessScopeService.currentScope();
        if (scope.isRegulatorBureau()) {
            request.setCsrcRegionName(scope.getRegionName());
        }
    }

    private List<List<String>> buildExportRows(List<InternetAssetLedgerVo> rows) {
        List<List<String>> result = new ArrayList<>();
        if (CollectionUtils.isEmpty(rows)) {
            return result;
        }
        for (InternetAssetLedgerVo row : rows) {
            result.add(List.of(
                    text(row.getOrgName()),
                    text(row.getCsrcRegionName()),
                    text(row.getOrgType()),
                    text(row.getInternetAddressSegment()),
                    text(row.getInternetDomain())
            ));
        }
        return result;
    }

    private String requireText(String value, String message) {
        String result = trimToNull(value);
        if (result == null) {
            throw new BizException("200001", message);
        }
        return result;
    }

    private String like(String value) {
        return value == null ? null : "%" + value + "%";
    }

    private String trimToNull(String value) {
        return StringUtils.trimToNull(value);
    }

    private String text(String value) {
        return StringUtils.defaultString(value);
    }
}
