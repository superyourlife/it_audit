package com.szkingdom.module.safeManage.util;

import com.szkingdom.module.dataReport.util.DocUtil;
import com.szkingdom.module.safeManage.constant.AppSecurityConstants;
import com.szkingdom.module.safeManage.model.AppSecurityCertification;
import com.szkingdom.module.safeManage.model.AppSecurityFiling;
import com.szkingdom.module.safeManage.model.AppSecurityNews;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;

/** APP安全Excel适配：只负责原型表头、业务字段映射和校验。 */
@Component
public class AppSecurityExcel {
    private static final DateTimeFormatter DETECTION_DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy年MM月dd日");

    public List<AppSecurityFiling> readFiling(MultipartFile file) {
        return ExcelImportReader.read(file, schema(AppSecurityConstants.FILING_HEADERS), values -> {
            AppSecurityFiling row = new AppSecurityFiling();
            row.setAppName(values.text("App 名称"));
            row.setAppCode(values.text("APP编码"));
            row.setOrg(values.text("机构名称"));
            row.setUnifiedSocialCreditCode(values.text("统一社会信用代码"));
            row.setOrgType(values.text("机构类型"));
            row.setRegProvinceCity(values.text("机构注册地（省/市）"));
            row.setRegCity(values.text("机构注册地（市）"));
            row.setBureau(values.text("所属证监局"));
            String[] platform = platform(values.text("适用移动平台类型"));
            row.setPlatform(platform[0]);
            row.setOther(platform[1]);
            row.setCertified(values.text("是否通过证券期货业 App 安全认证"));
            row.setCertNo(values.text("认证证书编号"));
            row.setPublicStatus(values.text("公示状态"));
            row.setPublicDate(AppSecurityValidation.date(values.dateText("公示时间"), "公示时间"));
            row.setHuaweiMarketDownload(values.text("支持华为手机应用市场下载"));
            row.setIpv6TrafficRatio(values.text("检测支持IPV6访问的应用流量占比"));
            row.setDetectionDate(AppSecurityValidation.date(values.dateText("检测时间"), "检测时间"));
            row.setRemark(values.text("备注"));
            AppSecurityValidation.filing(row);
            return row;
        });
    }

    public List<AppSecurityCertification> readCertification(MultipartFile file) {
        return ExcelImportReader.read(file, schema(AppSecurityConstants.CERT_HEADERS), values -> {
            AppSecurityCertification row = new AppSecurityCertification();
            row.setAppName(values.text("App 产品名称"));
            row.setAppCode(values.text("APP编码"));
            String[] platform = platform(values.text("适用移动平台类型"));
            row.setPlatform(platform[0]);
            row.setOther(platform[1]);
            row.setVersion(values.text("App 版本号"));
            row.setCertNo(values.text("证书编号"));
            row.setOrg(values.text("单位名称"));
            row.setOrgType(values.text("机构类型"));
            row.setBureau(values.text("所属证监局"));
            row.setInspector(values.text("检测机构"));
            row.setStatus(values.text("证书状态"));
            AppSecurityValidation.certification(row);
            return row;
        });
    }

    public List<AppSecurityNews> readNews(MultipartFile file) {
        return ExcelImportReader.read(file, schema(AppSecurityConstants.NEWS_HEADERS), values -> {
            AppSecurityNews row = new AppSecurityNews();
            row.setTitle(values.text("标题"));
            row.setType(values.text("资讯类型"));
            row.setDate(AppSecurityValidation.date(values.dateText("发布日期"), "发布日期"));
            row.setContent(values.text("正文"));
            return row;
        });
    }

    private ExcelImportReader.Schema schema(List<String> headers) {
        // 序号不是业务字段，不作为必需表头，也不参与公式校验。
        return new ExcelImportReader.Schema(headers.subList(1, headers.size()),
                AppSecurityConstants.MAX_IMPORT_BYTES, AppSecurityConstants.MAX_IMPORT_ROWS);
    }

    private static String[] platform(String value) {
        if (value == null || value.isBlank()) return new String[]{null, null};
        String raw = value.trim();
        // 模板可直接选择“其它”；保留原文字段，兼容既有其它平台导入/导出约定。
        return AppSecurityConstants.PLATFORMS.contains(raw) && !"其它".equals(raw)
                ? new String[]{raw, null} : new String[]{"其它", raw};
    }

    public DocUtil.DownloadFile exportFiling(List<AppSecurityFiling> input, boolean template) {
        List<List<String>> rows = new ArrayList<>();
        for (AppSecurityFiling row : input) {
            List<String> platforms = AppSecurityFilingPlatforms.values(row.getPlatform());
            // 导出拆成单平台行，保持与单选导入模板兼容；平台为空的记录仍保留一行。
            for (String platform : platforms.isEmpty() ? List.of("") : platforms) {
                rows.add(Arrays.asList(String.valueOf(rows.size() + 1), row.getAppName(), row.getAppCode(), row.getOrg(), row.getUnifiedSocialCreditCode(),
                        row.getOrgType(), row.getRegProvinceCity(), row.getRegCity(), row.getBureau(), platformText(platform, row.getOther()),
                        row.getCertified(), row.getCertNo(), row.getPublicStatus(), dateText(row.getPublicDate()),
                        row.getHuaweiMarketDownload(), row.getIpv6TrafficRatio(),
                        row.getDetectionDate() == null ? "" : row.getDetectionDate().format(DETECTION_DATE_FORMAT),
                        row.getRemark()));
            }
        }
        return write("证券期货业移动应用软件备案名单", "备案数据", AppSecurityConstants.FILING_HEADERS, rows, template);
    }

    public DocUtil.DownloadFile exportCertification(List<AppSecurityCertification> input, boolean template) {
        List<List<String>> rows = new ArrayList<>();
        for (AppSecurityCertification row : input) {
            rows.add(Arrays.asList(String.valueOf(rows.size() + 1), row.getAppName(), row.getAppCode(), platformText(row.getPlatform(), row.getOther()),
                    row.getVersion(), row.getCertNo(), row.getOrg(), row.getOrgType(), row.getBureau(), row.getInspector(), row.getStatus()));
        }
        return write("证券期货业 App 安全认证获证产品目录", "认证数据", AppSecurityConstants.CERT_HEADERS, rows, template);
    }

    public DocUtil.DownloadFile exportNews(List<AppSecurityNews> input, boolean template) {
        List<List<String>> rows = new ArrayList<>();
        for (AppSecurityNews row : input) {
            rows.add(Arrays.asList(String.valueOf(rows.size() + 1), row.getTitle(), row.getType(),
                    dateText(row.getDate()), row.getContent()));
        }
        return write("APP安全信息资讯", "资讯数据", AppSecurityConstants.NEWS_HEADERS, rows, template);
    }

    private DocUtil.DownloadFile write(String title, String sheetName, List<String> headers,
                                       List<List<String>> rows, boolean template) {
        if (template) {
            return AppSecurityTemplateWriter.write(title, sheetName, headers, Map.of(
                    "机构类型", AppSecurityConstants.ORG_TYPES,
                    "资讯类型", AppSecurityConstants.NEWS_TYPES,
                    "适用移动平台类型", AppSecurityConstants.PLATFORMS,
                    "是否通过证券期货业 App 安全认证", AppSecurityConstants.YES_NO,
                    "支持华为手机应用市场下载", AppSecurityConstants.YES_NO,
                    "公示状态", AppSecurityConstants.PUBLIC_STATUSES,
                    "证书状态", AppSecurityConstants.CERT_STATUSES));
        }
        return DocUtil.buildXlsxDownloadFile(sheetName + ".xlsx",
                List.of(new DocUtil.SheetData(sheetName, headers, rows, title, 2)));
    }

    private String platformText(String platform, String other) {
        return "其它".equals(platform) ? other : platform;
    }

    private String dateText(LocalDate date) {
        return date == null ? "" : date.toString();
    }
}
