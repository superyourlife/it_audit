package com.szkingdom.module.ledger.service.impl;

import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.koca.idgenerator.IdGenerator;
import com.szkingdom.module.dataReport.dto.form.OrgBasicInfoDTO;
import com.szkingdom.module.dataReport.service.IndicatorDataService;
import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.dataReport.vo.response.DictItemInfo;
import com.szkingdom.module.ledger.dao.SecurityEventLedgerDao;
import com.szkingdom.module.ledger.model.SecurityEventLedger;
import com.szkingdom.module.ledger.service.SecurityEventLedgerService;
import com.szkingdom.module.ledger.vo.request.SecurityEventIdRequest;
import com.szkingdom.module.ledger.vo.request.SecurityEventPageRequest;
import com.szkingdom.module.ledger.vo.request.SecurityEventSaveRequest;
import com.szkingdom.module.ledger.vo.response.SecurityEventVo;
import com.szkingdom.module.warningnotice.util.WarningNoticeContext;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class SecurityEventLedgerServiceImpl implements SecurityEventLedgerService {

    private static final String ID_SECURITY_EVENT = "TSGZ_LEDGER_SECURITY_EVENT";
    private static final String DICT_SEC_EVENT_TYPE = "SEC_EVENT_TYPE";
    private static final String DICT_SEC_EVENT_LEVEL = "SEC_EVENT_LEVEL";
    private static final int TEXT_MAX_LENGTH = 500;
    private static final DateTimeFormatter EVENT_NO_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");
    private static final List<String> EXPORT_HEADERS = List.of(
            "事件记录编号",
            "机构名称",
            "机构代码",
            "机构类型",
            "所属证监局",
            "事件类型",
            "是否涉及人工智能大模型相关系统",
            "是否因变更引起",
            "事件简要描述",
            "事件原因",
            "事件处置",
            "事件发生时间",
            "故障持续时间",
            "事件报告时间",
            "总结报告时间",
            "事件级别",
            "事件影响系统",
            "投诉情况",
            "赔偿金额",
            "舆情情况",
            "监管措施形式",
            "监管措施对象",
            "具体处罚情况"
    );
    private static final List<DateTimeFormatter> DATE_TIME_FORMATTERS = List.of(
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ss"),
            DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm")
    );

    private final SecurityEventLedgerDao securityEventLedgerDao;
    private final IndicatorDataService indicatorDataService;
    private final IdGenerator idGenerator;

    @Override
    public List<SecurityEventVo> queryPage(SecurityEventPageRequest request) {
        SecurityEventPageRequest query = normalizePageRequest(request);
        return securityEventLedgerDao.selectPage(query);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String save(SecurityEventSaveRequest request) {
        SecurityEventLedger event = buildEvent(request, true);
        securityEventLedgerDao.insert(event);
        return event.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String update(SecurityEventSaveRequest request) {
        SecurityEventLedger event = buildEvent(request, false);
        int updated = securityEventLedgerDao.update(event);
        if (updated == 0) {
            throw new BizException("200001", "信息安全事件不存在或已删除");
        }
        return event.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(SecurityEventIdRequest request) {
        String id = requireId(request == null ? null : request.getId());
        int deleted = securityEventLedgerDao.logicalDelete(id, currentUserNo());
        if (deleted == 0) {
            throw new BizException("200001", "信息安全事件不存在或已删除");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void batchDelete(SecurityEventIdRequest request) {
        List<String> ids = normalizeIds(request == null ? null : request.getIds());
        if (CollectionUtils.isEmpty(ids)) {
            throw new BizException("200001", "请选择要删除的信息安全事件");
        }
        int deleted = securityEventLedgerDao.logicalDeleteBatch(ids, currentUserNo());
        if (deleted == 0) {
            throw new BizException("200001", "信息安全事件不存在或已删除");
        }
    }

    @Override
    public Map<String, List<DictItemInfo>> dict() {
        return loadDictMap();
    }

    @Override
    public DocUtil.DownloadFile export(SecurityEventPageRequest request) {
        SecurityEventPageRequest query = normalizePageRequest(request);
        List<SecurityEventVo> rows = securityEventLedgerDao.selectForExport(query);
        return DocUtil.buildXlsxDownloadFile("信息安全事件.xlsx",
                List.of(new DocUtil.SheetData("信息安全事件", EXPORT_HEADERS, buildExportRows(rows))));
    }

    private SecurityEventLedger buildEvent(SecurityEventSaveRequest request, boolean create) {
        if (request == null) {
            throw new BizException("200001", "请求参数不能为空");
        }
        validateSaveRequest(request, create);
        LocalDateTime now = LocalDateTime.now();
        String eventId = create ? nextId() : requireId(request.getId());
        SecurityEventLedger oldEvent = create ? null : requireExistingEvent(eventId);
        String orgCode = create
                ? request.getOrgCode()
                : StringUtils.defaultIfBlank(trimToNull(request.getOrgCode()), oldEvent.getOrgCode());
        OrgBasicInfoDTO org = resolveOrg(orgCode);
        SecurityEventLedger event = new SecurityEventLedger();
        event.setId(eventId);
        event.setEventNo(create ? buildEventNo(now, eventId) : keepEventNo(oldEvent, now));
        event.setOrgCode(org.getOrgCode());
        event.setCsrcRegionName(org.getRegionName());
        event.setEventType(resolveDictCode(DICT_SEC_EVENT_TYPE, request.getEventType(), "事件类型"));
        event.setAiModelRelated(normalizeYesNo(request.getAiModelRelated(), "是否涉及人工智能大模型相关系统"));
        event.setChangeRelated(normalizeYesNo(request.getChangeRelated(), "是否因变更引起"));
        event.setEventDesc(trimToNull(request.getEventDesc()));
        event.setEventReason(trimToNull(request.getEventReason()));
        event.setEventHandling(trimToNull(request.getEventHandling()));
        event.setOccurredAt(parseDateTime(request.getOccurredAt(), "事件发生时间"));
        event.setDurationText(trimToNull(request.getDurationText()));
        event.setReportAt(parseDateTime(request.getReportAt(), "事件报告时间"));
        event.setSummaryReportAt(parseDateTime(request.getSummaryReportAt(), "总结报告时间"));
        event.setEventLevel(resolveDictCode(DICT_SEC_EVENT_LEVEL, request.getEventLevel(), "事件级别"));
        event.setAffectedSystems(trimToNull(request.getAffectedSystems()));
        event.setComplaints(trimToNull(request.getComplaints()));
        event.setCompensationAmount(normalizeAmount(request.getCompensationAmount()));
        event.setPublicOpinion(trimToNull(request.getPublicOpinion()));
        event.setRegulatoryMeasureForm(trimToNull(request.getRegulatoryMeasureForm()));
        event.setRegulatoryMeasureTarget(trimToNull(request.getRegulatoryMeasureTarget()));
        event.setPenaltyDetail(trimToNull(request.getPenaltyDetail()));
        event.setUpdatedBy(currentUserNo());
        event.setUpdatedAt(now);
        if (create) {
            event.setCreatedBy(currentUserNo());
            event.setCreatedAt(now);
        }
        return event;
    }

    private void validateSaveRequest(SecurityEventSaveRequest request, boolean create) {
        if (!create) {
            requireId(request.getId());
        }
        requireText(request.getEventType(), "事件类型不能为空");
        requireText(request.getAiModelRelated(), "是否涉及人工智能大模型相关系统不能为空");
        requireText(request.getChangeRelated(), "是否因变更引起不能为空");
        requireText(request.getEventDesc(), "事件简要描述不能为空");
        requireText(request.getEventReason(), "事件原因不能为空");
        requireText(request.getEventHandling(), "事件处置不能为空");
        requireText(request.getOccurredAt(), "事件发生时间不能为空");
        requireText(request.getDurationText(), "故障持续时间不能为空");
        requireText(request.getReportAt(), "事件报告时间不能为空");
        requireText(request.getSummaryReportAt(), "总结报告时间不能为空");
        requireText(request.getEventLevel(), "事件级别不能为空");
        requireText(request.getAffectedSystems(), "事件影响系统不能为空");
        requireText(request.getComplaints(), "投诉情况不能为空");
        requireText(request.getPublicOpinion(), "舆情情况不能为空");
        validateLength(request.getEventDesc(), "事件简要描述");
        validateLength(request.getEventReason(), "事件原因");
        validateLength(request.getEventHandling(), "事件处置");
        validateLength(request.getDurationText(), "故障持续时间");
        validateLength(request.getAffectedSystems(), "事件影响系统");
        validateLength(request.getComplaints(), "投诉情况");
        validateLength(request.getPublicOpinion(), "舆情情况");
        validateLength(request.getRegulatoryMeasureForm(), "监管措施形式");
        validateLength(request.getRegulatoryMeasureTarget(), "监管措施对象");
        validateLength(request.getPenaltyDetail(), "具体处罚情况");
        if (request.getCompensationAmount() != null
                && request.getCompensationAmount().compareTo(BigDecimal.ZERO) < 0) {
            throw new BizException("200001", "赔偿金额不能小于0");
        }
    }

    private SecurityEventPageRequest normalizePageRequest(SecurityEventPageRequest request) {
        SecurityEventPageRequest query = request == null ? new SecurityEventPageRequest() : request;
        query.setOrgCode(trimToNull(query.getOrgCode()));
        query.setOrgNameOrCode(like(trimToNull(query.getOrgNameOrCode())));
        query.setOrgType(trimToNull(query.getOrgType()));
        query.setCsrcRegionName(trimToNull(query.getCsrcRegionName()));
        query.setEventType(resolveOptionalDictCode(DICT_SEC_EVENT_TYPE, query.getEventType()));
        query.setEventLevel(resolveOptionalDictCode(DICT_SEC_EVENT_LEVEL, query.getEventLevel()));
        query.setAiModelRelated(normalizeOptionalYesNo(query.getAiModelRelated(), "是否涉及人工智能大模型相关系统"));
        query.setChangeRelated(normalizeOptionalYesNo(query.getChangeRelated(), "是否因变更引起"));
        query.setOccurredStartTime(parseDateTime(query.getOccurredStart(), "事件发生开始时间"));
        query.setOccurredEndTime(parseDateTimeEnd(query.getOccurredEnd(), "事件发生结束时间"));
        query.setKeyword(like(trimToNull(query.getKeyword())));
        return query;
    }

    private OrgBasicInfoDTO resolveOrg(String orgCode) {
        String targetOrgCode = trimToNull(orgCode);
        if (targetOrgCode == null) {
            targetOrgCode = WarningNoticeContext.currentOrgCode();
        }
        OrgBasicInfoDTO org = indicatorDataService.getOwnerOrg(targetOrgCode);
        if (org == null || StringUtils.isBlank(org.getOrgCode())) {
            throw new BizException("200001", "机构信息不存在");
        }
        return org;
    }

    private String resolveDictCode(String dictCode, String value, String fieldName) {
        String normalizedValue = trimToNull(value);
        Map<String, DictItemInfo> itemMap = loadDictItemMap(dictCode);
        DictItemInfo item = itemMap.get(normalizedValue);
        if (item == null) {
            throw new BizException("200001", fieldName + "不在系统字典中");
        }
        return item.getItemCode();
    }

    private String resolveOptionalDictCode(String dictCode, String value) {
        String normalizedValue = trimToNull(value);
        if (normalizedValue == null) {
            return null;
        }
        return resolveDictCode(dictCode, normalizedValue, "字典项");
    }

    private Map<String, DictItemInfo> loadDictItemMap(String dictCode) {
        List<DictItemInfo> items = loadDictMap().get(dictCode);
        if (CollectionUtils.isEmpty(items)) {
            throw new BizException("200001", "系统字典" + dictCode + "未配置");
        }
        Map<String, DictItemInfo> result = new LinkedHashMap<>();
        for (DictItemInfo item : items) {
            result.put(item.getItemCode(), item);
            result.put(item.getItemName(), item);
        }
        return result;
    }

    private Map<String, List<DictItemInfo>> loadDictMap() {
        List<DictItemInfo> items = securityEventLedgerDao.selectDictItems(
                List.of(DICT_SEC_EVENT_TYPE, DICT_SEC_EVENT_LEVEL));
        if (CollectionUtils.isEmpty(items)) {
            return Map.of();
        }
        return items.stream().collect(Collectors.groupingBy(
                DictItemInfo::getDictCode,
                LinkedHashMap::new,
                Collectors.mapping(Function.identity(), Collectors.toList())
        ));
    }

    private List<List<String>> buildExportRows(List<SecurityEventVo> rows) {
        List<List<String>> result = new ArrayList<>();
        if (CollectionUtils.isEmpty(rows)) {
            return result;
        }
        for (SecurityEventVo row : rows) {
            result.add(List.of(
                    text(row.getEventNo()),
                    text(row.getOrgName()),
                    text(row.getOrgCode()),
                    text(StringUtils.defaultIfBlank(row.getOrgTypeName(), row.getOrgType())),
                    text(row.getCsrcRegionName()),
                    text(StringUtils.defaultIfBlank(row.getEventTypeName(), row.getEventType())),
                    text(row.getAiModelRelatedName()),
                    text(row.getChangeRelatedName()),
                    text(row.getEventDesc()),
                    text(row.getEventReason()),
                    text(row.getEventHandling()),
                    formatDateTime(row.getOccurredAt()),
                    text(row.getDurationText()),
                    formatDateTime(row.getReportAt()),
                    formatDateTime(row.getSummaryReportAt()),
                    text(StringUtils.defaultIfBlank(row.getEventLevelName(), row.getEventLevel())),
                    text(row.getAffectedSystems()),
                    text(row.getComplaints()),
                    row.getCompensationAmount() == null ? "" : row.getCompensationAmount().toPlainString(),
                    text(row.getPublicOpinion()),
                    text(row.getRegulatoryMeasureForm()),
                    text(row.getRegulatoryMeasureTarget()),
                    text(row.getPenaltyDetail())
            ));
        }
        return result;
    }

    private String normalizeYesNo(String value, String fieldName) {
        String result = normalizeOptionalYesNo(value, fieldName);
        if (result == null) {
            throw new BizException("200001", fieldName + "不能为空");
        }
        return result;
    }

    private String normalizeOptionalYesNo(String value, String fieldName) {
        String text = trimToNull(value);
        if (text == null) {
            return null;
        }
        String upper = text.toUpperCase(Locale.ROOT);
        if (Objects.equals(text, "是") || Objects.equals(upper, "Y") || Objects.equals(upper, "YES")) {
            return "Y";
        }
        if (Objects.equals(text, "否") || Objects.equals(upper, "N") || Objects.equals(upper, "NO")) {
            return "N";
        }
        throw new BizException("200001", fieldName + "只能填写是或否");
    }

    private LocalDateTime parseDateTime(String value, String fieldName) {
        String text = trimToNull(value);
        if (text == null) {
            return null;
        }
        for (DateTimeFormatter formatter : DATE_TIME_FORMATTERS) {
            try {
                return LocalDateTime.parse(text, formatter);
            } catch (DateTimeParseException ignored) {
            }
        }
        try {
            return LocalDate.parse(text, DateTimeFormatter.ISO_LOCAL_DATE).atStartOfDay();
        } catch (DateTimeParseException ignored) {
            throw new BizException("200001", fieldName + "格式不符合要求");
        }
    }

    private LocalDateTime parseDateTimeEnd(String value, String fieldName) {
        String text = trimToNull(value);
        if (text == null) {
            return null;
        }
        LocalDateTime parsed = parseDateTime(text, fieldName);
        if (text.length() == 10) {
            return LocalDate.parse(text, DateTimeFormatter.ISO_LOCAL_DATE).atTime(LocalTime.MAX);
        }
        return parsed;
    }

    private String formatDateTime(LocalDateTime value) {
        return value == null ? "" : value.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    private BigDecimal normalizeAmount(BigDecimal amount) {
        return amount == null ? BigDecimal.ZERO : amount;
    }

    private SecurityEventLedger requireExistingEvent(String id) {
        SecurityEventLedger old = securityEventLedgerDao.selectById(id);
        if (old == null) {
            throw new BizException("200001", "信息安全事件不存在或已删除");
        }
        return old;
    }

    private String keepEventNo(SecurityEventLedger old, LocalDateTime now) {
        return StringUtils.defaultIfBlank(old.getEventNo(), buildEventNo(now, old.getId()));
    }

    private String buildEventNo(LocalDateTime now, String id) {
        return "ISE-" + now.format(EVENT_NO_FORMAT) + "-" + id;
    }

    private List<String> normalizeIds(List<String> ids) {
        if (CollectionUtils.isEmpty(ids)) {
            return List.of();
        }
        return ids.stream()
                .map(this::trimToNull)
                .filter(Objects::nonNull)
                .distinct()
                .collect(Collectors.toList());
    }

    private String requireId(String id) {
        String result = trimToNull(id);
        if (result == null) {
            throw new BizException("200001", "信息安全事件ID不能为空");
        }
        return result;
    }

    private void requireText(String value, String message) {
        if (StringUtils.isBlank(value)) {
            throw new BizException("200001", message);
        }
    }

    private void validateLength(String value, String fieldName) {
        if (StringUtils.isNotBlank(value) && value.length() > TEXT_MAX_LENGTH) {
            throw new BizException("200001", fieldName + "长度不能超过" + TEXT_MAX_LENGTH);
        }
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

    private String currentUserNo() {
        return WarningNoticeContext.currentUserNo();
    }

    private String nextId() {
        return idGenerator.getId(ID_SECURITY_EVENT);
    }
}
