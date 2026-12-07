package com.szkingdom.module.safeManage.service.impl;

import com.szkingdom.koca.idgenerator.IdGenerator;
import com.szkingdom.koca.admin.file.service.FileInfoService;
import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.safeManage.constant.AppSecurityConstants;
import com.szkingdom.module.safeManage.dao.*;
import com.szkingdom.module.safeManage.model.*;
import com.szkingdom.module.safeManage.service.AppSecurityService;
import com.szkingdom.module.safeManage.service.AppSecurityPermissionService;
import com.szkingdom.module.safeManage.util.AppSecurityExcel;
import com.szkingdom.module.safeManage.util.AppSecurityValidation;
import com.szkingdom.module.safeManage.util.AppSecurityFilingMerger;
import com.szkingdom.module.safeManage.vo.request.*;
import com.szkingdom.module.safeManage.vo.response.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.BeanUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.LinkedHashMap;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import org.apache.commons.lang3.StringUtils;

@Service
@RequiredArgsConstructor
public class AppSecurityServiceImpl implements AppSecurityService {
    private final AppSecurityNewsDao newsDao;
    private final AppSecurityFilingDao filingDao;
    private final AppSecurityCertificationDao certificationDao;
    private final AppSecurityDatasetDao datasetDao;
    private final IdGenerator idGenerator;
    private final FileInfoService fileInfoService;
    private final AppSecurityExcel excel;
    private final AppSecurityPermissionService permissions;

    @Override
    public List<AppSecurityNews> queryNews(AppSecurityNewsPageRequest request) {
        permissions.requireLogin();
        AppSecurityNewsPageRequest query = new AppSecurityNewsPageRequest();
        if (request != null) BeanUtils.copyProperties(request, query);
        query.setType(AppSecurityValidation.choice(query.getType(), "资讯类型", AppSecurityConstants.NEWS_TYPES));
        if (query.getDateFrom() != null && query.getDateTo() != null && query.getDateFrom().isAfter(query.getDateTo())) {
            throw AppSecurityValidation.error("发布日期开始不能晚于结束");
        }
        return newsDao.selectPage(query);
    }

    @Override
    public AppSecurityNewsDetail newsDetail(String id) {
        permissions.requireLogin();
        String key = AppSecurityValidation.id(id);
        AppSecurityNews row = newsDao.selectById(key);
        if (row == null) throw AppSecurityValidation.error("信息资讯不存在或已删除");
        AppSecurityNewsDetail detail = new AppSecurityNewsDetail();
        BeanUtils.copyProperties(row, detail);
        detail.setAttachments(newsDao.selectAttachments(key));
        return detail;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String saveNews(AppSecurityNewsSaveRequest request) {
        permissions.requireWrite();
        AppSecurityNews row = news(request);
        List<AppSecurityAttachment> attachments = AppSecurityValidation.attachments(request.getAttachments());
        AppSecurityValidation.audit(row, idGenerator.getId("TSGZ_APP_NEWS"),
                AppSecurityValidation.user(), AppSecurityValidation.now(), true);
        newsDao.insert(row);
        saveAttachments(row.getId(), attachments);
        return row.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String updateNews(AppSecurityNewsSaveRequest request) {
        permissions.requireWrite();
        AppSecurityNews row = news(request);
        List<AppSecurityAttachment> attachments = AppSecurityValidation.attachments(request.getAttachments());
        AppSecurityValidation.audit(row, AppSecurityValidation.id(request.getId()),
                AppSecurityValidation.user(), AppSecurityValidation.now(), false);
        if (newsDao.update(row) == 0) throw AppSecurityValidation.error("信息资讯不存在或已删除");
        saveAttachments(row.getId(), attachments);
        return row.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteNews(String id) {
        permissions.requireWrite();
        String key = AppSecurityValidation.id(id);
        if (newsDao.logicalDelete(key, AppSecurityValidation.user()) == 0) {
            throw AppSecurityValidation.error("信息资讯不存在或已删除");
        }
        List<String> fileIds = newsDao.selectAttachments(key).stream()
                .map(AppSecurityAttachment::getFileId)
                .filter(StringUtils::isNotBlank).collect(Collectors.toList());
        newsDao.deleteAttachments(key);
        if (!fileIds.isEmpty()) fileInfoService.batchDelete(fileIds);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppSecurityImportResult importNews(MultipartFile file) {
        permissions.requireWrite();
        List<AppSecurityNews> rows = excel.readNews(file);
        String user = AppSecurityValidation.user();
        LocalDateTime at = AppSecurityValidation.now();
        for (AppSecurityNews row : rows) {
            AppSecurityValidation.audit(row, idGenerator.getId("TSGZ_APP_NEWS"), user, at, true);
        }
        for (AppSecurityNews row : rows) newsDao.insert(row);
        return new AppSecurityImportResult(rows.size(), AppSecurityValidation.now());
    }

    @Override
    public DocUtil.DownloadFile exportNews(AppSecurityNewsPageRequest request) {
        permissions.requireLogin();
        AppSecurityNewsPageRequest query = request == null ? new AppSecurityNewsPageRequest() : request;
        return excel.exportNews(newsDao.selectForExport(query), false);
    }

    @Override
    public DocUtil.DownloadFile newsTemplate() {
        permissions.requireLogin();
        return excel.exportNews(List.of(), true);
    }

    private AppSecurityNews news(AppSecurityNewsSaveRequest request) {
        if (request == null) throw AppSecurityValidation.error("请求参数不能为空");
        AppSecurityNews row = new AppSecurityNews();
        row.setTitle(request.getTitle());
        row.setType(request.getType());
        row.setDate(AppSecurityValidation.date(request.getDate(), "发布日期"));
        row.setContent(request.getContent());
        AppSecurityValidation.news(row);
        return row;
    }

    private void saveAttachments(String newsId, List<AppSecurityAttachment> rows) {
        List<AppSecurityAttachment> existing = newsDao.selectAttachments(newsId);
        Set<String> oldIds = existing.stream().map(AppSecurityAttachment::getFileId)
                .filter(StringUtils::isNotBlank).collect(Collectors.toSet());
        Set<String> newIds = rows.stream().map(AppSecurityAttachment::getFileId)
                .filter(StringUtils::isNotBlank).collect(Collectors.toSet());
        Set<String> removed = new HashSet<>(oldIds);
        removed.removeAll(newIds);
        if (!removed.isEmpty()) fileInfoService.batchDelete(new ArrayList<>(removed));
        newsDao.deleteAttachments(newsId);
        for (AppSecurityAttachment row : rows) row.setAttachmentId(idGenerator.getId("TSGZ_APP_NEWS_ATTACHMENT"));
        if (!rows.isEmpty()) newsDao.insertAttachments(newsId, rows);
    }

    @Override
    public List<AppSecurityFiling> queryFiling(AppSecurityFilingPageRequest request) {
        permissions.requireLogin();
        AppSecurityFilingPageRequest query = normalizeFiling(request);
        return filingDao.selectPage(query);
    }

    @Override
    public AppSecurityFiling filingDetail(String id) {
        permissions.requireLogin();
        AppSecurityFiling row = filingDao.selectById(AppSecurityValidation.id(id));
        if (row == null) throw AppSecurityValidation.error("备案记录不存在、已删除或已被全量导入替换，请刷新列表");
        return row;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String updateFiling(AppSecurityFilingSaveRequest request) {
        permissions.requireWrite();
        if (request == null) throw AppSecurityValidation.error("请求参数不能为空");
        String id = AppSecurityValidation.id(request.getId());
        AppSecurityFiling row = new AppSecurityFiling();
        row.setAppName(request.getAppName());
        row.setAppCode(request.getAppCode());
        row.setOrg(request.getOrg());
        row.setUnifiedSocialCreditCode(request.getUnifiedSocialCreditCode());
        row.setOrgType(request.getOrgType());
        row.setRegProvinceCity(request.getRegProvinceCity());
        row.setRegCity(request.getRegCity());
        row.setBureau(request.getBureau());
        row.setPlatform(request.getPlatform());
        row.setOther(request.getOther());
        row.setCertified(request.getCertified());
        row.setCertNo(request.getCertNo());
        row.setPublicStatus(request.getPublicStatus());
        row.setPublicDate(AppSecurityValidation.date(request.getPublicDate(), "公示时间"));
        row.setHuaweiMarketDownload(request.getHuaweiMarketDownload());
        row.setIpv6TrafficRatio(request.getIpv6TrafficRatio());
        row.setDetectionDate(AppSecurityValidation.date(request.getDetectionDate(), "检测时间"));
        row.setRemark(request.getRemark());
        AppSecurityValidation.filing(row);
        if ("否".equals(row.getCertified())) row.setCertNo(null);
        lock(AppSecurityConstants.FILING);
        AppSecurityValidation.audit(row, id, AppSecurityValidation.user(), AppSecurityValidation.now(), false);
        if (filingDao.update(row) == 0) throw AppSecurityValidation.error("备案记录不存在、已删除或已被全量导入替换，请刷新列表");
        return id;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteFiling(String id) {
        permissions.requireWrite();
        String key = AppSecurityValidation.id(id);
        lock(AppSecurityConstants.FILING);
        if (filingDao.logicalDelete(key, AppSecurityValidation.user()) == 0) {
            throw AppSecurityValidation.error("备案记录不存在、已删除或已被全量导入替换，请刷新列表");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppSecurityImportResult importFiling(MultipartFile file) {
        permissions.requireWrite();
        // 整份文件解析、一致性校验和同名App的平台合并完成后，才锁定并替换旧名单。
        List<AppSecurityFiling> rows = AppSecurityFilingMerger.merge(excel.readFiling(file));
        lock(AppSecurityConstants.FILING);
        String user = AppSecurityValidation.user();
        LocalDateTime at = AppSecurityValidation.now();
        for (int i = 0; i < rows.size(); i++) {
            AppSecurityFiling row = rows.get(i);
            AppSecurityValidation.audit(row, idGenerator.getId("TSGZ_APP_FILING"), user, at, true);
            row.setSourceOrder(i + 1);
        }
        filingDao.deleteAll();
        for (int i = 0; i < rows.size(); i += 200) {
            filingDao.insertBatch(rows.subList(i, Math.min(i + 200, rows.size())));
        }
        LocalDateTime completed = AppSecurityValidation.now();
        if (datasetDao.markImported(AppSecurityConstants.FILING, completed, user) == 0) {
            throw AppSecurityValidation.error("数据集初始化记录不存在");
        }
        return new AppSecurityImportResult(rows.size(), completed);
    }

    @Override
    public DocUtil.DownloadFile exportFiling(AppSecurityFilingPageRequest request) {
        permissions.requireLogin();
        AppSecurityFilingPageRequest query = normalizeFiling(request);
        // PageAdvice会识别PageParam；导出只传筛选字段，绝不能带pageNum/pageSize。
        Map<String, Object> filters = new LinkedHashMap<>();
        filters.put("appName", query.getAppName());
        filters.put("org", query.getOrg());
        filters.put("unifiedSocialCreditCode", query.getUnifiedSocialCreditCode());
        filters.put("orgType", query.getOrgType());
        filters.put("bureau", query.getBureau());
        filters.put("platform", query.getPlatform());
        filters.put("certified", query.getCertified());
        return excel.exportFiling(filingDao.selectForExport(filters), false);
    }

    @Override
    public DocUtil.DownloadFile filingTemplate() {
        permissions.requireLogin();
        return excel.exportFiling(List.of(), true);
    }

    @Override
    public AppSecurityDatasetSummary filingSummary() {
        permissions.requireLogin();
        AppSecurityDatasetSummary summary = datasetDao.selectFilingSummary();
        if (summary == null) throw AppSecurityValidation.error("请先执行APP安全建表及数据集初始化脚本");
        return summary;
    }

    private AppSecurityFilingPageRequest normalizeFiling(AppSecurityFilingPageRequest request) {
        AppSecurityFilingPageRequest query = new AppSecurityFilingPageRequest();
        if (request != null) BeanUtils.copyProperties(request, query);
        query.setOrgType(AppSecurityValidation.choice(query.getOrgType(), "机构类型", AppSecurityConstants.ORG_TYPES));
        query.setPlatform(AppSecurityValidation.choice(query.getPlatform(), "平台类型", AppSecurityConstants.PLATFORMS));
        query.setCertified(AppSecurityValidation.choice(query.getCertified(), "是否通过认证", AppSecurityConstants.YES_NO));
        return query;
    }

    @Override
    public List<AppSecurityCertification> queryCertification(AppSecurityCertificationPageRequest request) {
        permissions.requireLogin();
        AppSecurityCertificationPageRequest query = normalizeCertification(request);
        return certificationDao.selectPage(query);
    }

    @Override
    public AppSecurityCertification certificationDetail(String id) {
        permissions.requireLogin();
        AppSecurityCertification row = certificationDao.selectById(AppSecurityValidation.id(id));
        if (row == null) throw AppSecurityValidation.error("认证记录不存在、已删除或已被全量导入替换，请刷新列表");
        return row;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String updateCertification(AppSecurityCertificationSaveRequest request) {
        permissions.requireWrite();
        if (request == null) throw AppSecurityValidation.error("请求参数不能为空");
        String id = AppSecurityValidation.id(request.getId());
        AppSecurityCertification row = new AppSecurityCertification();
        row.setAppName(request.getAppName());
        row.setAppCode(request.getAppCode());
        row.setPlatform(request.getPlatform());
        row.setOther(request.getOther());
        row.setVersion(request.getVersion());
        row.setCertNo(request.getCertNo());
        row.setOrg(request.getOrg());
        row.setInspector(request.getInspector());
        row.setOrgType(request.getOrgType());
        row.setBureau(request.getBureau());
        row.setStatus(request.getStatus());
        AppSecurityValidation.certification(row);
        lock(AppSecurityConstants.CERTIFICATION);
        AppSecurityValidation.audit(row, id, AppSecurityValidation.user(), AppSecurityValidation.now(), false);
        if (certificationDao.update(row) == 0) throw AppSecurityValidation.error("认证记录不存在、已删除或已被全量导入替换，请刷新列表");
        return id;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteCertification(String id) {
        permissions.requireWrite();
        String key = AppSecurityValidation.id(id);
        lock(AppSecurityConstants.CERTIFICATION);
        if (certificationDao.logicalDelete(key, AppSecurityValidation.user()) == 0) {
            throw AppSecurityValidation.error("认证记录不存在、已删除或已被全量导入替换，请刷新列表");
        }
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AppSecurityImportResult importCertification(MultipartFile file) {
        permissions.requireWrite();
        // 全部解析和校验完成后才触碰旧数据，序号不作为主键，也不做业务去重。
        List<AppSecurityCertification> rows = excel.readCertification(file);
        lock(AppSecurityConstants.CERTIFICATION);
        String user = AppSecurityValidation.user();
        LocalDateTime at = AppSecurityValidation.now();
        for (int i = 0; i < rows.size(); i++) {
            AppSecurityCertification row = rows.get(i);
            AppSecurityValidation.audit(row, idGenerator.getId("TSGZ_APP_CERTIFICATION"), user, at, true);
            row.setSourceOrder(i + 1);
        }
        certificationDao.deleteAll();
        for (int i = 0; i < rows.size(); i += 200) {
            certificationDao.insertBatch(rows.subList(i, Math.min(i + 200, rows.size())));
        }
        LocalDateTime completed = AppSecurityValidation.now();
        if (datasetDao.markImported(AppSecurityConstants.CERTIFICATION, completed, user) == 0) {
            throw AppSecurityValidation.error("数据集初始化记录不存在");
        }
        return new AppSecurityImportResult(rows.size(), completed);
    }

    @Override
    public DocUtil.DownloadFile exportCertification(AppSecurityCertificationPageRequest request) {
        permissions.requireLogin();
        AppSecurityCertificationPageRequest query = normalizeCertification(request);
        Map<String, Object> filters = new LinkedHashMap<>();
        filters.put("appName", query.getAppName());
        filters.put("platform", query.getPlatform());
        filters.put("org", query.getOrg());
        filters.put("inspector", query.getInspector());
        filters.put("orgType", query.getOrgType());
        filters.put("bureau", query.getBureau());
        filters.put("certNo", query.getCertNo());
        filters.put("status", query.getStatus());
        return excel.exportCertification(certificationDao.selectForExport(filters), false);
    }

    @Override
    public DocUtil.DownloadFile certificationTemplate() {
        permissions.requireLogin();
        return excel.exportCertification(List.of(), true);
    }

    @Override
    public AppSecurityDatasetSummary certificationSummary() {
        permissions.requireLogin();
        AppSecurityDatasetSummary summary = datasetDao.selectCertificationSummary();
        if (summary == null) throw AppSecurityValidation.error("请先执行APP安全建表及数据集初始化脚本");
        return summary;
    }

    private AppSecurityCertificationPageRequest normalizeCertification(AppSecurityCertificationPageRequest request) {
        AppSecurityCertificationPageRequest query = new AppSecurityCertificationPageRequest();
        if (request != null) BeanUtils.copyProperties(request, query);
        query.setOrgType(AppSecurityValidation.choice(query.getOrgType(), "机构类型", AppSecurityConstants.ORG_TYPES));
        query.setPlatform(AppSecurityValidation.choice(query.getPlatform(), "平台类型", AppSecurityConstants.PLATFORMS));
        query.setStatus(AppSecurityValidation.choice(query.getStatus(), "证书状态", AppSecurityConstants.CERT_STATUSES));
        return query;
    }

    @Override
    public List<String> filingBureaus() {
        permissions.requireLogin();
        return filingDao.selectBureaus(null);
    }

    @Override
    public List<String> certificationBureaus() {
        permissions.requireLogin();
        return certificationDao.selectBureaus();
    }

    @Override
    public Map<String, List<String>> filingSuggestions(String keyword) {
        permissions.requireLogin();
        String search = keyword;
        return Map.of("organizations", filingDao.selectOrganizations(search).stream().limit(50).toList(),
                "bureaus", filingDao.selectBureaus(search).stream().limit(50).toList());
    }

    @Override
    public Map<String, List<String>> dict() {
        permissions.requireLogin();
        return Map.of("platforms", AppSecurityConstants.PLATFORMS,
                "orgTypes", AppSecurityConstants.ORG_TYPES,
                "newsTypes", AppSecurityConstants.NEWS_TYPES,
                "certStatuses", AppSecurityConstants.CERT_STATUSES,
                "certified", AppSecurityConstants.YES_NO,
                "publicStatuses", AppSecurityConstants.PUBLIC_STATUSES);
    }

    private void lock(String dataset) {
        datasetDao.lockDataset(dataset);
        if (!dataset.equals(datasetDao.selectDataset(dataset))) {
            throw AppSecurityValidation.error("请先执行APP安全建表及数据集初始化脚本");
        }
    }
}
