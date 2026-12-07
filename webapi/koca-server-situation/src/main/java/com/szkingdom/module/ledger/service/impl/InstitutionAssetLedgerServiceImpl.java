package com.szkingdom.module.ledger.service.impl;

import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.ledger.dao.InstitutionAssetLedgerDao;
import com.szkingdom.module.ledger.model.LedgerAccessScope;
import com.szkingdom.module.ledger.service.InstitutionAssetLedgerService;
import com.szkingdom.module.ledger.service.LedgerAccessScopeService;
import com.szkingdom.module.ledger.vo.request.InstitutionAssetLedgerPageRequest;
import com.szkingdom.module.ledger.vo.request.InstitutionAssetLedgerQueryRequest;
import com.szkingdom.module.ledger.vo.response.InstitutionAssetLedgerVo;
import com.szkingdom.module.ledger.vo.response.LedgerFilterOptionsVo;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class InstitutionAssetLedgerServiceImpl implements InstitutionAssetLedgerService {

    private static final List<String> EXPORT_HEADERS = List.of(
            "最近更新时间",
            "机构名称",
            "所属证监局",
            "科技子公司名称",
            "分管信息技术的公司领导姓名",
            "分管信息技术的公司领导工作电话",
            "信息科技人员总数（人）",
            "年度信息技术投入（万元）",
            "重要信息系统数",
            "机房数",
            "云平台数",
            "人工智能模型数",
            "重要及核心数据总量（GB）"
    );
    private static final DateTimeFormatter EXPORT_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final InstitutionAssetLedgerDao institutionAssetLedgerDao;
    private final LedgerAccessScopeService ledgerAccessScopeService;

    @Override
    public List<InstitutionAssetLedgerVo> queryPage(InstitutionAssetLedgerPageRequest request) {
        normalizePageRequest(request);
        applyPageAccessScope(request);
        return institutionAssetLedgerDao.selectPage(request);
    }

    @Override
    public DocUtil.DownloadFile export(InstitutionAssetLedgerQueryRequest request) {
        normalizeQueryRequest(request);
        LedgerAccessScope scope = ledgerAccessScopeService.currentScope();
        if (scope.isRegulatorBureau()) {
            request.setCsrcRegionName(scope.getRegionName());
        }
        List<InstitutionAssetLedgerVo> rows = institutionAssetLedgerDao.selectForExport(request);
        return DocUtil.buildXlsxDownloadFile("机构资产台账.xlsx",
                List.of(new DocUtil.SheetData("机构资产台账", EXPORT_HEADERS, buildExportRows(rows))));
    }

    @Override
    public LedgerFilterOptionsVo filterOptions() {
        LedgerAccessScope scope = ledgerAccessScopeService.currentScope();
        String regionName = scope.isRegulatorBureau() ? scope.getRegionName() : null;
        LedgerFilterOptionsVo result = new LedgerFilterOptionsVo();
        result.setReportYears(institutionAssetLedgerDao.selectLedgerReportYears(regionName));
        result.setCsrcRegionNames(institutionAssetLedgerDao.selectLedgerCsrcRegionNames(regionName));
        result.setOrgTypes(institutionAssetLedgerDao.selectLedgerOrgTypes(regionName));
        return result;
    }

    private void applyPageAccessScope(InstitutionAssetLedgerPageRequest request) {
        LedgerAccessScope scope = ledgerAccessScopeService.currentScope();
        if (scope.isRegulatorBureau()) {
            request.setCsrcRegionName(scope.getRegionName());
        }
    }

    private void normalizePageRequest(InstitutionAssetLedgerPageRequest request) {
        if (request == null) {
            throw new BizException("200001", "请求参数不能为空");
        }
        InstitutionAssetLedgerQueryRequest query = new InstitutionAssetLedgerQueryRequest();
        BeanUtils.copyProperties(request, query);
        normalizeQueryRequest(query);
        BeanUtils.copyProperties(query, request);
    }

    private void normalizeQueryRequest(InstitutionAssetLedgerQueryRequest request) {
        if (request == null) {
            throw new BizException("200001", "请求参数不能为空");
        }
        request.setReportYear(trimToNull(request.getReportYear()));
        request.setOrgCode(trimToNull(request.getOrgCode()));
        request.setOrgNameOrCode(like(trimToNull(request.getOrgNameOrCode())));
        request.setCsrcRegionName(trimToNull(request.getCsrcRegionName()));
        request.setOrgType(trimToNull(request.getOrgType()));
        request.setKeyword(trimToNull(request.getKeyword()));
        if (request.getUpdatedStart() != null && request.getUpdatedEnd() != null
                && request.getUpdatedStart().isAfter(request.getUpdatedEnd())) {
            throw new BizException("200001", "最近更新时间起始日期不能晚于结束日期");
        }
    }

    private List<List<String>> buildExportRows(List<InstitutionAssetLedgerVo> rows) {
        List<List<String>> result = new ArrayList<>();
        if (CollectionUtils.isEmpty(rows)) {
            return result;
        }
        for (InstitutionAssetLedgerVo row : rows) {
            result.add(List.of(
                    row.getUpdateTime() == null ? "" : row.getUpdateTime().format(EXPORT_TIME_FORMAT),
                    text(row.getOrgName()),
                    text(row.getCsrcRegionName()),
                    text(row.getSubsidiaryName()),
                    text(row.getItLeaderName()),
                    text(row.getItLeaderPhone()),
                    integerText(row.getItStaffTotal()),
                    decimalText(row.getAnnualItInvestment()),
                    integerText(row.getImportantSystemCount()),
                    integerText(row.getMachineRoomCount()),
                    integerText(row.getCloudPlatformCount()),
                    integerText(row.getAiModelCount()),
                    decimalText(row.getImportantCoreDataTotal())
            ));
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

    private String integerText(Integer value) {
        return value == null ? "" : value.toString();
    }

    private String decimalText(BigDecimal value) {
        return value == null ? "" : value.stripTrailingZeros().toPlainString();
    }
}
