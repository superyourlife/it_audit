package com.szkingdom.module.dataReport.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.dataReport.dao.IndicatorDataDao;
import com.szkingdom.module.dataReport.dao.ReportImportDao;
import com.szkingdom.module.dataReport.dto.form.OrgBasicInfoDTO;
import com.szkingdom.module.dataReport.model.ReportImportBatch;
import com.szkingdom.module.dataReport.service.IndicatorDataService;
import com.szkingdom.module.dataReport.vo.response.ReportImportPreview;
import com.szkingdom.module.dataReport.vo.response.ReportImportPreview.Draft;
import com.szkingdom.module.dataReport.vo.response.ReportImportPreview.Problem;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.apache.poi.POIXMLException;
import org.apache.poi.openxml4j.exceptions.InvalidOperationException;
import org.apache.poi.openxml4j.exceptions.NotOfficeXmlFileException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.*;

import static com.szkingdom.module.dataReport.constant.DataReportCategoryConstants.CATEGORY_CUSTOM_FORM;

/** 组织数据报送的 Excel 预检与确认，管理批次有效期、底稿版本复核和确认日志。 */
@Service
@RequiredArgsConstructor
public class ReportImportService {
    private static final String STALE = "任务状态、表单范围或底稿已变化，请重新上传并预检";
    private final IndicatorReportRecordServiceImpl reports;
    private final IndicatorDataService indicatorData;
    private final IndicatorDataDao indicatorDao;
    private final ReportImportDao batches;
    private final ObjectMapper mapper = new ObjectMapper();

    @Value("${data-report.import.pending-minutes:30}")
    private long pendingMinutes;

    @Value("${data-report.import.confirmed-hours:24}")
    private long confirmedHours;

    /** 按登录机构解析任务并解析单份工作簿。预检通过且草稿需要更新时，只保存待确认批次。 */
    @Transactional(rollbackFor = Exception.class)
    public ReportImportPreview validate(MultipartFile file, String noticeId, String versionType, String title, String year)
            throws JsonProcessingException {
        String user = account();
        OrgBasicInfoDTO org = indicatorData.getOwnerOrg(null);
        ReportImportPreview result = new ReportImportPreview();
        IndicatorReportRecordServiceImpl.ReportTask task;
        try {
            if (StringUtils.isNotBlank(noticeId) && StringUtils.isBlank(versionType)) {
                throw new BizException("200001", "请选择报送任务类型");
            }
            task = reports.resolveReportTask(org, noticeId, StringUtils.trimToNull(versionType), title, year, true);
            reports.requireWritable(task);
            requireBusinessForms(task);
        } catch (BizException e) {
            result.getErrors().add(new Problem(null, null, null, null, "TASK", e.getMessage()));
            return result;
        }
        String filename = file == null ? null : file.getOriginalFilename();
        if (file == null || file.isEmpty() || filename == null || !filename.toLowerCase(Locale.ROOT).endsWith(".xlsx")) {
            result.getErrors().add(new Problem(null, null, null, null, "FILE", "请上传一份 .xlsx 文件"));
            return result;
        }
        var scope = importScope(task);
        Map<ReportImportSheets.Spec, List<ReportImportSheets.ExcelRow>> sheets;
        try (var input = file.getInputStream()) {
            sheets = ReportImportSheets.read(input, scope, result);
        } catch (IOException | InvalidOperationException | NotOfficeXmlFileException | POIXMLException e) {
            result.getErrors().add(new Problem(null, null, null, null, "FILE", "工作簿无法读取，请上传有效的 .xlsx 文件"));
            return result;
        }
        if (result.getErrors().stream().anyMatch(problem ->
                Set.of("UNKNOWN_SHEET", "MISSING_RELATED_SHEET", "HEADER").contains(problem.type()))) return result;
        var base = reports.loadReportBase(task);
        Set<String> dictionaryCodes = ReportImportSheets.dictionaryCodes(scope);
        var dictionary = new ReportImportSheets.Dictionary(dictionaryCodes.isEmpty() ? List.of()
                : indicatorDao.selectImportDictionaries(task.orgCode(), dictionaryCodes));
        Map<String, JsonNode> changes = new ReportImportConversion(mapper, indicatorData, reports, org,
                scope, base.forms(), dictionary, sheets, result).convert();
        if (!result.getErrors().isEmpty()) return result;
        if (changes.isEmpty()) {
            result.setMessage("数据无变化");
            return result;
        }
        boolean initialized = task.annual() ? base.annualVersion() != null && (!task.realtimeSnapshot() || base.realtimeVersion() != null)
                : base.realtimeVersion() != null;
        if (initialized && changes.entrySet().stream().allMatch(entry ->
                comparable(entry.getValue()).equals(comparable(base.forms().get(entry.getKey()))))) {
            result.setMessage("数据无变化");
            result.setNoticeId(task.noticeId());
            result.setReportVersion(base.currentVersion());
            return result;
        }

        LocalDateTime now = LocalDateTime.now();
        ReportImportBatch batch = new ReportImportBatch();
        batch.setImportId(UUID.randomUUID().toString());
        batch.setOrgCode(task.orgCode());
        batch.setNoticeId(task.noticeId());
        batch.setVersionType(task.versionType());
        batch.setReportYear(task.year());
        batch.setTitle(task.title());
        batch.setCreatedBy(user);
        batch.setCreatedAt(now);
        batch.setExpiresAt(now.plusMinutes(pendingMinutes));
        batch.setPayloadJson(mapper.writeValueAsString(changes));
        batch.setCheckContextJson(mapper.writeValueAsString(context(task, base, org)));
        batches.insertBatch(batch);
        result.setImportId(batch.getImportId());
        return result;
    }

    /**
     * 锁定当前机构的批次，按机构、任务顺序加锁并复核底稿。
     * 首次确认在同一事务中写入草稿、批次结果和日志。在结果有效期内重复确认时返回首次结果。
     */
    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public Draft confirm(String importId) throws JsonProcessingException {
        String user = account();
        OrgBasicInfoDTO org = indicatorData.getOwnerOrg(null);
        if (StringUtils.isAnyBlank(org.getOrgCode(), importId) || importId.length() > 64) {
            throw new BizException("200001", "导入批次无效");
        }
        ReportImportBatch batch = batches.lockBatch(importId, org.getOrgCode());
        if (batch == null) throw new BizException("200001", "导入批次不存在或无权确认");
        LocalDateTime now = LocalDateTime.now();
        if ("CONFIRMED".equals(batch.getStatus())) {
            reports.resolveReportTask(org, batch.getNoticeId(), batch.getVersionType(), null, null, false);
            if (!now.isBefore(batch.getExpiresAt())) throw new BizException("200001", "该批次已确认，首次结果返回期限已到");
            return new Draft(batch.getNoticeId(), batch.getReportVersion());
        }
        if (!"PENDING".equals(batch.getStatus()) || !now.isBefore(batch.getExpiresAt())) {
            throw new BizException("200001", "预检结果已过期，请重新上传并预检");
        }

        reports.lockReportOrganization(org.getOrgCode());
        IndicatorReportRecordServiceImpl.ReportTask task;
        try {
            task = reports.resolveReportTask(org, batch.getNoticeId(), batch.getVersionType(),
                    batch.getNoticeId() == null ? batch.getTitle() : null,
                    batch.getNoticeId() == null ? batch.getReportYear() : null, true);
            reports.lockReportTask(task);
            task = reports.resolveReportTask(org, batch.getNoticeId(), batch.getVersionType(),
                    batch.getNoticeId() == null ? batch.getTitle() : null,
                    batch.getNoticeId() == null ? batch.getReportYear() : null, true);
            reports.requireWritable(task);
            requireBusinessForms(task);
        } catch (BizException e) {
            throw new BizException("200001", STALE + "（" + e.getMessage() + "）");
        }
        var base = reports.loadReportBase(task);
        if (!mapper.readTree(batch.getCheckContextJson()).equals(mapper.valueToTree(context(task, base, org)))) {
            throw new BizException("200001", STALE);
        }
        now = LocalDateTime.now();
        if (!now.isBefore(batch.getExpiresAt())) {
            throw new BizException("200001", "预检结果已过期，请重新上传并预检");
        }
        Map<String, JsonNode> changes = mapper.readValue(batch.getPayloadJson(), new TypeReference<>() {});
        Draft draft = reports.writeDraft(task, base, changes);
        LocalDateTime confirmedAt = LocalDateTime.now();
        batch.setNoticeId(draft.noticeId());
        batch.setReportVersion(draft.reportVersion());
        batch.setConfirmedBy(user);
        batch.setConfirmedAt(confirmedAt);
        batch.setExpiresAt(confirmedAt.plusHours(confirmedHours));
        batches.confirmBatch(batch);
        batches.insertConfirmation(batch);
        return draft;
    }

    /** 从任务可编辑表单中取出 Excel 业务范围，自定义附件由现有入口处理。 */
    private static Set<String> importScope(IndicatorReportRecordServiceImpl.ReportTask task) {
        Set<String> scope = new TreeSet<>(task.forms());
        scope.remove(CATEGORY_CUSTOM_FORM);
        return scope;
    }

    /** 确保任务至少有一个适用且可编辑的 Excel 业务表单。 */
    private static void requireBusinessForms(IndicatorReportRecordServiceImpl.ReportTask task) {
        if (importScope(task).isEmpty()) throw new BizException("200001", "当前任务没有适用且可编辑的业务表单");
    }

    /** 比较草稿前移除对象中的空值属性，避免空值的序列化形式造成误判。数组顺序和业务值照常参与比较。 */
    static JsonNode comparable(JsonNode node) {
        if (node == null || node.isNull()) return JsonNodeFactory.instance.nullNode();
        if (node.isArray()) {
            var array = JsonNodeFactory.instance.arrayNode();
            node.forEach(value -> array.add(comparable(value)));
            return array;
        }
        if (node.isObject()) {
            var object = JsonNodeFactory.instance.objectNode();
            node.fields().forEachRemaining(field -> {
                JsonNode value = field.getValue();
                if (!value.isNull() && !(value.isTextual() && value.textValue().isBlank())
                        && !(value.isContainerNode() && value.isEmpty())) {
                    object.set(field.getKey(), comparable(value));
                }
            });
            return object;
        }
        return node;
    }

    /** 保存预检所依据的任务属性、年度及实时快照版本和各表单来源版本。 */
    private record CheckContext(String noticeId, String title, String year, String status, Set<String> forms,
                                String orgType, String annualVersion, String realtimeVersion, Map<String, String> sources) {}

    /** 构造预检与确认共用的版本复核上下文。 */
    private CheckContext context(IndicatorReportRecordServiceImpl.ReportTask task,
                                 IndicatorReportRecordServiceImpl.ReportBase base, OrgBasicInfoDTO org) {
        return new CheckContext(task.noticeId(), task.title(), task.year(), task.status(), task.forms(),
                org.getOrgType(), base.annualVersion(), base.realtimeVersion(), base.sourceVersions());
    }

    /** 从登录信息取得当前账号，用于记录预检发起人或确认人。 */
    private static String account() {
        var principal = AuthContextHolder.getPrincipal();
        if (principal == null || StringUtils.isBlank(principal.getUserNo())) {
            throw new BizException("200001", "获取用户信息失败");
        }
        return principal.getUserNo();
    }
}

