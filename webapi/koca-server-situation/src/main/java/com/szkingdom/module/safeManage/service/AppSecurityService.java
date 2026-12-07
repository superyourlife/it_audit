package com.szkingdom.module.safeManage.service;

import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.safeManage.model.*;
import com.szkingdom.module.safeManage.vo.request.*;
import com.szkingdom.module.safeManage.vo.response.*;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;
import java.util.Map;

public interface AppSecurityService {
    List<AppSecurityNews> queryNews(AppSecurityNewsPageRequest request);
    AppSecurityNewsDetail newsDetail(String id);
    String saveNews(AppSecurityNewsSaveRequest request);
    String updateNews(AppSecurityNewsSaveRequest request);
    void deleteNews(String id);
    AppSecurityImportResult importNews(MultipartFile file);
    DocUtil.DownloadFile exportNews(AppSecurityNewsPageRequest request);
    DocUtil.DownloadFile newsTemplate();

    List<AppSecurityFiling> queryFiling(AppSecurityFilingPageRequest request);
    AppSecurityFiling filingDetail(String id);
    String updateFiling(AppSecurityFilingSaveRequest request);
    void deleteFiling(String id);
    AppSecurityImportResult importFiling(MultipartFile file);
    DocUtil.DownloadFile exportFiling(AppSecurityFilingPageRequest request);
    DocUtil.DownloadFile filingTemplate();
    AppSecurityDatasetSummary filingSummary();
    List<String> filingBureaus();
    Map<String, List<String>> filingSuggestions(String keyword);

    List<AppSecurityCertification> queryCertification(AppSecurityCertificationPageRequest request);
    AppSecurityCertification certificationDetail(String id);
    String updateCertification(AppSecurityCertificationSaveRequest request);
    void deleteCertification(String id);
    AppSecurityImportResult importCertification(MultipartFile file);
    DocUtil.DownloadFile exportCertification(AppSecurityCertificationPageRequest request);
    DocUtil.DownloadFile certificationTemplate();
    AppSecurityDatasetSummary certificationSummary();
    List<String> certificationBureaus();
    Map<String, List<String>> dict();
}
