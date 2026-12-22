package com.szkingdom.module.dataReport.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.dataReport.constant.DataReportCategoryConstants;
import com.szkingdom.module.dataReport.dao.HttpReportDao;
import com.szkingdom.module.dataReport.dao.HttpReportDao.Task;
import com.szkingdom.module.dataReport.dao.IndicatorDataDao;
import com.szkingdom.module.dataReport.dao.IndicatorReportRecordDao;
import com.szkingdom.module.dataReport.dto.form.OrgBasicInfoDTO;
import com.szkingdom.module.dataReport.http.ReportDictionaries;
import com.szkingdom.module.dataReport.http.vo.HttpReport.*;
import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.dataReport.util.RegexValidateUtils;
import com.szkingdom.module.dataReport.vo.request.DownloadFormDataQuery;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

import static com.szkingdom.module.dataReport.constant.DataReportCategoryConstants.*;

/** HTTP 接入与原填报服务共用机构锁、任务锁、底稿及版本生成逻辑。 */
@Service
@RequiredArgsConstructor
public class HttpReportService {
    private final HttpReportDao dao;
    private final IndicatorDataDao data;
    private final IndicatorReportRecordDao records;
    private final IndicatorReportRecordServiceImpl reports;
    private final ReportDictionaries dictionaries;
    private final HttpFormValidator validator;

    private OrgBasicInfoDTO owner(String mobileTel) {
        String phone = StringUtils.trimToNull(mobileTel);
        if (phone == null) throw error("手机号不能为空");
        if (!RegexValidateUtils.validate(phone, RegexValidateUtils.TYPE_MOBILE_CN)) throw error("手机号格式不正确");
        var users = dao.usersByMobile(phone);
        if (users.isEmpty()) throw error("该手机号对应的用户不存在");
        if (users.size() > 1) throw error("手机号关联多个用户");
        var user = users.get(0);
        if (!"0".equals(user.getUserStatus()) || StringUtils.isBlank(user.getUserNo())) throw error("用户状态异常");
        if (user.getOrgCount() > 1) throw error("用户关联多个机构");
        OrgBasicInfoDTO org = data.selectOrgInfoByUserNo(user.getUserNo());
        if (org == null || StringUtils.isBlank(org.getOrgCode())) throw error("用户未配置有效机构");
        return org;
    }

    public List<Option> dictionaries(DictionaryQuery request) {
        var org = owner(request.mobileTel());
        return dictionaries.options(org.getOrgCode(), StringUtils.trim(request.categoryCode()));
    }

    private List<String> selected(Task task) {
        if ("REALTIME".equals(task.getVersionType())) return REALTIME_FORM_CODES;
        return Arrays.stream(StringUtils.defaultString(task.getSelectedForm()).split(";"))
                .map(String::trim).filter(StringUtils::isNotBlank).distinct().toList();
    }

    private List<String> applicable(OrgBasicInfoDTO org, List<String> codes) {
        return codes.stream().filter(code -> !CATEGORY_CUSTOM_FORM.equals(code) && reports.isApplicable(org, code)).toList();
    }

    private boolean writable(String status) {
        return "NON_SUBMITTED".equals(status) || "REJECT".equals(status);
    }

    public List<Reportable> reportable(String mobileTel) {
        var org = owner(mobileTel);
        boolean blocked = records.getRealtimeSubmittedCount(org.getOrgCode()) > 0;
        List<Reportable> result = new ArrayList<>();
        for (Task task : dao.tasks(org.getOrgCode(), null)) {
            if (!validId(task.getNoticeId()) || !writable(task.getStatus())) continue;
            List<String> selected = selected(task);
            List<String> editable = applicable(org, selected);
            if (editable.isEmpty() || (blocked && editable.stream().anyMatch(REALTIME_FORM_CODES::contains))) continue;
            String names = selected.stream().map(DataReportCategoryConstants::categoryName).collect(Collectors.joining(";"));
            result.add(new Reportable(task.getNoticeId(), task.getVersionType(), task.getTitle(),
                    String.join(";", selected), names, editable));
        }
        return result;
    }

    public List<Downloadable> downloadable(String mobileTel) {
        var org = owner(mobileTel);
        return dao.tasks(org.getOrgCode(), null).stream()
                .filter(t -> validId(t.getNoticeId()) && StringUtils.isNotBlank(t.getVersion()))
                .filter(t -> complete(t, applicable(org, selected(t))))
                .map(t -> new Downloadable(t.getNoticeId(), t.getVersionType(), t.getTitle(), t.getVersion()))
                .toList();
    }

    /** 只检查最新版本，混合通知缺一侧快照时不能回退到旧版本。 */
    private boolean complete(Task task, List<String> codes) {
        return !codes.isEmpty()
                && (task.isAnnualPresent() || codes.stream().noneMatch(ANNUAL_FORM_CODES::contains))
                && (task.isRealtimePresent() || codes.stream().noneMatch(REALTIME_FORM_CODES::contains));
    }

    private static boolean validId(String id) {
        return StringUtils.isNotBlank(id) && !"LAST".equalsIgnoreCase(id);
    }

    private Task ownedTask(String orgCode, String id) {
        if (!validId(id)) throw error("请选择有效的报送任务");
        List<Task> tasks = dao.tasks(orgCode, id);
        if (tasks.size() != 1 || !id.equals(tasks.get(0).getNoticeId())) throw error("任务不存在或无权访问");
        return tasks.get(0);
    }

    @Transactional(readOnly = true, isolation = Isolation.REPEATABLE_READ)
    public DocUtil.DownloadFile download(Download request) throws Exception {
        var org = owner(request.mobileTel());
        if (StringUtils.isBlank(request.version())) throw error("版本号不能为空");
        Task task = ownedTask(org.getOrgCode(), StringUtils.trimToNull(request.noticeId()));
        if (!request.version().equals(task.getVersion())) throw error("版本已更新，请重新查询可下载任务");
        var codes = applicable(org, selected(task));
        if (codes.isEmpty()) throw error("当前任务没有可下载的表单");
        if (!complete(task, codes)) throw error("当前任务版本快照不完整");
        var query = new DownloadFormDataQuery();
        query.setNoticeId(task.getNoticeId());
        query.setVersion(task.getVersion());
        query.setOrgCode(org.getOrgCode());
        query.setQueryType("select");
        return reports.downloadFormData(query, codes);
    }

    @Transactional(rollbackFor = Exception.class, isolation = Isolation.READ_COMMITTED)
    public Draft saveDraft(Save request) throws JsonProcessingException {
        var org = owner(request.mobileTel());
        String orgCode = org.getOrgCode();
        String id = StringUtils.trimToNull(request.noticeId());
        String type = request.versionType();
        boolean annual = "NOTICE".equals(type);
        if (!annual && !"REALTIME".equals(type)) throw error("报送任务类型不正确");
        if ((id == null && annual) || (id != null && !validId(id))) throw error("请选择有效的报送任务");
        if (request.forms() == null || request.forms().isEmpty()) throw error("报送表单不能为空");

        reports.lockReportOrganization(orgCode);
        Task current = null;
        if (id != null) {
            reports.lockReportTask(orgCode, id, annual);
            current = ownedTask(orgCode, id);
            if (!type.equals(current.getVersionType()) || !writable(current.getStatus())) {
                throw error("任务类型或状态不允许报送");
            }
        } else if (StringUtils.isAnyBlank(request.title(), request.reportYear())) {
            throw error("新建主动任务请填写标题和报送年度");
        }
        var task = reports.resolveReportTask(org, id, type, request.title(), request.reportYear(), true);
        if (!Objects.equals(id, task.noticeId()) || !writable(task.status())) throw error("当前任务状态不允许报送");
        reports.requireWritable(task);
        var base = reports.loadReportBase(task);
        var changes = validator.validate(request.forms(), org, task.forms(), base.forms());
        if (current != null && "NON_SUBMITTED".equals(current.getSnapshotStatus())
                && (!annual || current.isAnnualPresent()) && (!task.realtimeSnapshot() || current.isRealtimePresent())
                && Objects.equals(base.currentVersion(), current.getVersion())
                && changes.entrySet().stream().allMatch(e -> ReportImportService.comparable(e.getValue())
                    .equals(ReportImportService.comparable(base.forms().get(e.getKey()))))) {
            return new Draft(id, type, current.getVersion(), "NON_SUBMITTED", false);
        }
        var saved = reports.writeDraft(task, base, changes);
        return new Draft(saved.noticeId(), type, saved.reportVersion(), "NON_SUBMITTED", true);
    }

    private static BizException error(String message) {
        return new BizException("200001", message);
    }
}
