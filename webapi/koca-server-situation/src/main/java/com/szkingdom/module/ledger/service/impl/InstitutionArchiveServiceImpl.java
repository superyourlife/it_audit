package com.szkingdom.module.ledger.service.impl;

import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.koca.core.protocol.PageListResult;
import com.szkingdom.module.dataReport.dto.IndicatorDataDTO;
import com.szkingdom.module.ledger.constant.InstitutionArchiveConstants;
import com.szkingdom.module.ledger.dao.InstitutionArchiveDao;
import com.szkingdom.module.ledger.model.InstitutionArchiveGroupKey;
import com.szkingdom.module.ledger.model.InstitutionArchiveOrgProfile;
import com.szkingdom.module.ledger.model.InstitutionArchiveScope;
import com.szkingdom.module.ledger.model.LedgerAccessScope;
import com.szkingdom.module.ledger.service.InstitutionArchiveService;
import com.szkingdom.module.ledger.service.LedgerAccessScopeService;
import com.szkingdom.module.ledger.vo.request.InstitutionArchivePageRequest;
import com.szkingdom.module.ledger.vo.request.InstitutionArchiveFilterCondition;
import com.szkingdom.module.ledger.vo.response.InstitutionArchiveFilterItemVo;
import com.szkingdom.module.ledger.vo.response.InstitutionArchiveFilterOptionVo;
import com.szkingdom.module.ledger.vo.response.InstitutionArchiveIndicatorVo;
import com.szkingdom.module.ledger.vo.response.InstitutionArchiveIndicatorResultVo;
import com.szkingdom.module.ledger.vo.response.InstitutionArchivePageVo;
import com.szkingdom.module.ledger.vo.response.InstitutionArchiveRowVo;
import lombok.RequiredArgsConstructor;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class InstitutionArchiveServiceImpl implements InstitutionArchiveService {

    private final InstitutionArchiveDao institutionArchiveDao;
    private final LedgerAccessScopeService ledgerAccessScopeService;

    @Override
    public List<InstitutionArchivePageVo> queryPages() {
        ledgerAccessScopeService.currentScope();
        Map<String, InstitutionArchivePageVo> sourcePages = new LinkedHashMap<>();
        for (InstitutionArchivePageVo page : institutionArchiveDao.selectTopPages()) {
            if (page != null) {
                sourcePages.put(page.getPageCode(), page);
            }
        }
        Map<String, InstitutionArchivePageVo> pagesByCode = new LinkedHashMap<>();
        for (String pageCode : InstitutionArchiveConstants.pageOrder()) {
            InstitutionArchivePageVo source = sourcePages.get(InstitutionArchiveConstants.sourcePageCode(pageCode));
            if (source != null) {
                InstitutionArchivePageVo page = new InstitutionArchivePageVo();
                page.setPageCode(pageCode);
                page.setPageName(InstitutionArchiveConstants.displayPageName(pageCode, source.getPageName()));
                page.setIndicatorLevel("1");
                pagesByCode.put(pageCode, page);
            }
        }
        upsertPage(pagesByCode, "1060600", "压力测试");
        upsertPage(pagesByCode, InstitutionArchiveConstants.PAGE_2060000, "重大变更");
        List<InstitutionArchivePageVo> pages = new ArrayList<>();
        for (String pageCode : InstitutionArchiveConstants.pageOrder()) {
            InstitutionArchivePageVo page = pagesByCode.get(pageCode);
            if (page == null) {
                continue;
            }
            page.setSortNo(pages.size() + 1);
            pages.add(page);
        }
        return pages;
    }

    @Override
    public InstitutionArchiveIndicatorResultVo queryIndicators(InstitutionArchivePageRequest request) {
        InstitutionArchivePageRequest effectiveRequest = prepareRequest(request);
        List<InstitutionArchiveIndicatorVo> pageIndicators =
                institutionArchiveDao.selectIndicators(toScope(effectiveRequest));
        Set<String> displayCodes = new LinkedHashSet<>(InstitutionArchiveConstants.commonIndicatorCodes());
        displayCodes.addAll(indicatorCodes(pageIndicators));
        displayCodes.addAll(InstitutionArchiveConstants.displayIndicatorCodes(
                effectiveRequest.getPageCode(),
                effectiveRequest.getTabCode(),
                effectiveRequest.getIndicatorPrefix()));

        List<InstitutionArchiveConstants.FilterDefinition> definitions =
                InstitutionArchiveConstants.filterDefinitions(
                        effectiveRequest.getPageCode(), effectiveRequest.getTabCode(),
                        effectiveRequest.getIndicatorPrefix());
        Set<String> metadataCodes = new LinkedHashSet<>(displayCodes);
        definitions.forEach(definition -> metadataCodes.add(definition.indicatorCode()));
        // 展示字段与筛选字段共用一次元数据查询，但仍分别保留原有字段范围和顺序。
        List<InstitutionArchiveIndicatorVo> metadata =
                institutionArchiveDao.selectIndicatorsByCodes(new ArrayList<>(metadataCodes));

        InstitutionArchiveIndicatorResultVo result = new InstitutionArchiveIndicatorResultVo();
        result.setIndicators(metadata.stream()
                .filter(indicator -> displayCodes.contains(indicator.getIndicatorCode()))
                .toList());
        result.setFilterItems(buildFilterItems(definitions, metadata));
        return result;
    }

    @Override
    public List<InstitutionArchiveFilterOptionVo> queryFilterOptions(
            InstitutionArchivePageRequest request) {
        InstitutionArchivePageRequest effectiveRequest = prepareRequest(request);
        String filterIndicatorCode = StringUtils.trimToNull(effectiveRequest.getFilterIndicatorCode());
        if (filterIndicatorCode == null) {
            throw new BizException("200001", "筛选指标编码不能为空");
        }
        Map<String, InstitutionArchiveConstants.FilterDefinition> definitions =
                filterDefinitions(effectiveRequest);
        if (!definitions.containsKey(filterIndicatorCode)) {
            throw new BizException("200001", "筛选指标编码与当前页面不匹配: " + filterIndicatorCode);
        }

        InstitutionArchiveScope scope = toScope(effectiveRequest);
        List<InstitutionArchiveIndicatorVo> indicators = institutionArchiveDao.selectIndicators(scope);
        if (CollectionUtils.isEmpty(indicators)) {
            return Collections.emptyList();
        }
        scope.setIndicatorCodes(indicatorCodes(indicators));
        String reportYear = institutionArchiveDao.selectLatestReportYear(scope);
        if (StringUtils.isBlank(reportYear)) {
            return Collections.emptyList();
        }
        return institutionArchiveDao.selectFilterOptions(
                reportYear,
                filterIndicatorCode,
                scope.getRegionName());
    }

    @Override
    public String queryLatestReportYear(InstitutionArchivePageRequest request) {
        InstitutionArchivePageRequest effectiveRequest = prepareRequest(request);
        InstitutionArchiveScope scope = toScope(effectiveRequest);
        List<InstitutionArchiveIndicatorVo> indicators = institutionArchiveDao.selectIndicators(scope);
        if (CollectionUtils.isEmpty(indicators)) {
            return null;
        }
        scope.setIndicatorCodes(indicatorCodes(indicators));
        return institutionArchiveDao.selectLatestReportYear(scope);
    }

    @Override
    public PageListResult<InstitutionArchiveRowVo> queryPage(InstitutionArchivePageRequest request) {
        InstitutionArchivePageRequest effectiveRequest = prepareRequest(request);
        InstitutionArchiveScope scope = toScope(effectiveRequest);
        List<InstitutionArchiveIndicatorVo> indicators = institutionArchiveDao.selectIndicators(scope);
        if (CollectionUtils.isEmpty(indicators)) {
            return emptyPageResult();
        }

        List<String> indicatorCodes = indicatorCodes(indicators);
        scope.setIndicatorCodes(indicatorCodes);
        effectiveRequest.setIndicatorCodes(indicatorCodes);

        String reportYear = institutionArchiveDao.selectLatestReportYear(scope);
        if (StringUtils.isBlank(reportYear)) {
            return emptyPageResult();
        }

        effectiveRequest.setReportYear(reportYear);
        effectiveRequest.setFilterConditions(
                normalizeFilterConditions(effectiveRequest, filterDefinitions(effectiveRequest)));
        List<InstitutionArchiveGroupKey> groupKeys = institutionArchiveDao.selectPageGroups(effectiveRequest);
        PageListResult<InstitutionArchiveGroupKey> groupPageResult = new PageListResult<>(groupKeys);
        if (CollectionUtils.isEmpty(groupKeys)) {
            PageListResult<InstitutionArchiveRowVo> result = emptyPageResult();
            result.getBody().setTotal(groupPageResult.getBody().getTotal());
            return result;
        }

        List<String> dataIndicatorCodes = new ArrayList<>(indicatorCodes);
        dataIndicatorCodes.addAll(InstitutionArchiveConstants.displayIndicatorCodes(
                effectiveRequest.getPageCode(),
                effectiveRequest.getTabCode(),
                effectiveRequest.getIndicatorPrefix()));
        List<IndicatorDataDTO> dataList = institutionArchiveDao.selectPageIndicatorData(
                reportYear, dataIndicatorCodes, groupKeys);
        Map<GroupIdentity, List<IndicatorDataDTO>> dataByGroup = groupData(dataList);

        Set<String> orgCodes = groupKeys.stream()
                .map(InstitutionArchiveGroupKey::getOrgCode)
                .filter(StringUtils::isNotBlank)
                .collect(LinkedHashSet::new, Set::add, Set::addAll);
        Map<String, InstitutionArchiveOrgProfile> orgProfiles = institutionArchiveDao.selectOrgProfiles(
                        reportYear, new ArrayList<>(orgCodes))
                .stream()
                .collect(LinkedHashMap::new, (map, item) -> map.putIfAbsent(item.getOrgCode(), item),
                        Map::putAll);

        List<InstitutionArchiveRowVo> rows = new ArrayList<>(groupKeys.size());
        for (InstitutionArchiveGroupKey groupKey : groupKeys) {
            InstitutionArchiveRowVo row = new InstitutionArchiveRowVo();
            row.setPageCode(effectiveRequest.getPageCode());
            row.setOrgCode(groupKey.getOrgCode());
            InstitutionArchiveOrgProfile orgProfile = orgProfiles.get(groupKey.getOrgCode());
            if (orgProfile != null) {
                row.setOrgName(orgProfile.getOrgName());
                row.setOrgType(orgProfile.getOrgType());
                row.setCsrcRegionName(orgProfile.getCsrcRegionName());
            }
            row.setReportYear(reportYear);
            row.setParentId(groupKey.getParentId());
            row.setIndicatorDataList(dataByGroup.getOrDefault(
                    new GroupIdentity(groupKey.getOrgCode(), reportYear, groupKey.getParentId()),
                    Collections.emptyList()));
            rows.add(row);
        }

        PageListResult<InstitutionArchiveRowVo> result = emptyPageResult();
        result.getBody().setTotal(groupPageResult.getBody().getTotal());
        result.getBody().setData(rows);
        return result;
    }

    private InstitutionArchivePageRequest prepareRequest(InstitutionArchivePageRequest request) {
        if (request == null) {
            throw new BizException("200001", "请求参数不能为空");
        }
        InstitutionArchiveConstants.PageDefinition definition =
                InstitutionArchiveConstants.resolve(
                        request.getPageCode(), request.getTabCode(), request.getIndicatorPrefix());
        LedgerAccessScope scope = ledgerAccessScopeService.currentScope();
        request.setIndicatorPrefixes(definition.indicatorPrefixes());
        request.setExcludedIndicatorPrefixes(definition.excludedIndicatorPrefixes());
        request.setIncludedIndicatorCodes(definition.includedIndicatorCodes());
        request.setAccessRegionName(scope.isRegulatorBureau() ? scope.getRegionName() : null);
        return request;
    }

    private InstitutionArchiveScope toScope(InstitutionArchivePageRequest request) {
        InstitutionArchiveScope scope = new InstitutionArchiveScope();
        scope.setPageCode(request.getPageCode());
        scope.setIndicatorPrefixes(request.getIndicatorPrefixes());
        scope.setExcludedIndicatorPrefixes(request.getExcludedIndicatorPrefixes());
        scope.setIncludedIndicatorCodes(request.getIncludedIndicatorCodes());
        scope.setIndicatorCodes(request.getIndicatorCodes());
        scope.setRegionName(request.getAccessRegionName());
        return scope;
    }

    private List<String> indicatorCodes(List<InstitutionArchiveIndicatorVo> indicators) {
        return indicators.stream()
                .map(InstitutionArchiveIndicatorVo::getIndicatorCode)
                .filter(StringUtils::isNotBlank)
                .distinct()
                .toList();
    }

    private List<InstitutionArchiveFilterItemVo> buildFilterItems(
            List<InstitutionArchiveConstants.FilterDefinition> definitions,
            List<InstitutionArchiveIndicatorVo> metadata) {
        Map<String, InstitutionArchiveIndicatorVo> indicatorsByCode =
                metadata.stream()
                        .collect(LinkedHashMap::new,
                                (map, item) -> map.put(item.getIndicatorCode(), item),
                                Map::putAll);

        List<InstitutionArchiveFilterItemVo> result = new ArrayList<>(definitions.size());
        for (InstitutionArchiveConstants.FilterDefinition definition : definitions) {
            InstitutionArchiveIndicatorVo indicator = indicatorsByCode.get(definition.indicatorCode());
            if (indicator == null) {
                continue;
            }
            InstitutionArchiveFilterItemVo item = new InstitutionArchiveFilterItemVo();
            item.setIndicatorCode(indicator.getIndicatorCode());
            item.setIndicatorName(indicator.getIndicatorName());
            item.setControlType(definition.controlType());
            item.setMatchType(definition.matchType());
            result.add(item);
        }
        return result;
    }

    private Map<String, InstitutionArchiveConstants.FilterDefinition> filterDefinitions(
            InstitutionArchivePageRequest request) {
        return InstitutionArchiveConstants.filterDefinitions(
                        request.getPageCode(), request.getTabCode(), request.getIndicatorPrefix())
                .stream()
                .collect(LinkedHashMap::new,
                        (map, item) -> map.put(item.indicatorCode(), item),
                        Map::putAll);
    }

    private List<InstitutionArchiveFilterCondition> normalizeFilterConditions(
            InstitutionArchivePageRequest request,
            Map<String, InstitutionArchiveConstants.FilterDefinition> definitions) {
        Map<String, InstitutionArchiveFilterCondition> normalized = new LinkedHashMap<>();
        if (CollectionUtils.isNotEmpty(request.getFilterConditions())) {
            for (InstitutionArchiveFilterCondition condition : request.getFilterConditions()) {
                if (condition == null) {
                    continue;
                }
                String indicatorCode = StringUtils.trimToNull(condition.getIndicatorCode());
                String indicatorValue = StringUtils.trimToNull(condition.getIndicatorValue());
                if (indicatorCode == null || indicatorValue == null) {
                    continue;
                }
                InstitutionArchiveConstants.FilterDefinition definition = definitions.get(indicatorCode);
                if (definition == null) {
                    throw new BizException("200001", "筛选指标编码与当前页面不匹配: " + indicatorCode);
                }
                condition.setIndicatorCode(indicatorCode);
                condition.setIndicatorValue(indicatorValue);
                condition.setMatchType(definition.matchType());
                condition.setOrgLevel(InstitutionArchiveConstants.isOrgLevelFilter(indicatorCode));
                normalized.put(indicatorCode, condition);
            }
        }

        if (StringUtils.isNotBlank(request.getAccessRegionName())) {
            InstitutionArchiveFilterCondition regionCondition = new InstitutionArchiveFilterCondition();
            regionCondition.setIndicatorCode("1010107");
            regionCondition.setIndicatorValue(request.getAccessRegionName());
            regionCondition.setMatchType("EQUAL");
            regionCondition.setOrgLevel(true);
            normalized.put("1010107", regionCondition);
        }
        return new ArrayList<>(normalized.values());
    }

    private void upsertPage(
            Map<String, InstitutionArchivePageVo> pagesByCode,
            String pageCode,
            String pageName) {
        InstitutionArchivePageVo page = pagesByCode.computeIfAbsent(pageCode,
                key -> new InstitutionArchivePageVo());
        page.setPageCode(pageCode);
        page.setPageName(pageName);
        page.setIndicatorLevel("1");
    }

    private Map<GroupIdentity, List<IndicatorDataDTO>> groupData(List<IndicatorDataDTO> dataList) {
        Map<GroupIdentity, List<IndicatorDataDTO>> result = new LinkedHashMap<>();
        if (CollectionUtils.isEmpty(dataList)) {
            return result;
        }
        for (IndicatorDataDTO data : dataList) {
            if (data == null) {
                continue;
            }
            GroupIdentity identity = new GroupIdentity(
                    data.getOrgCode(), data.getReportYear(), data.getParentId());
            result.computeIfAbsent(identity, key -> new ArrayList<>()).add(data);
        }
        return result;
    }

    private <T> PageListResult<T> emptyPageResult() {
        PageListResult<T> result = new PageListResult<>();
        result.getBody().setTotal(0);
        result.getBody().setData(Collections.emptyList());
        return result;
    }

    private record GroupIdentity(String orgCode, String reportYear, String parentId) {
    }
}
