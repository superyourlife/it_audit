package com.szkingdom.module.safeManage.util;

import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.safeManage.constant.AppSecurityConstants;
import com.szkingdom.module.safeManage.model.*;

import java.time.*;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.*;

public final class AppSecurityValidation {
    private static final ZoneId ZONE = ZoneId.of("Asia/Shanghai");
    private static final List<DateTimeFormatter> DATE_FORMATS = List.of(
            DateTimeFormatter.ofPattern("uuuu-M-d").withResolverStyle(ResolverStyle.STRICT),
            DateTimeFormatter.ofPattern("uuuu年M月d日").withResolverStyle(ResolverStyle.STRICT));
    private AppSecurityValidation() { }

    public static BizException error(String message) {
        return new BizException("200001", message);
    }

    public static String text(String value, String label, int max, boolean required) {
        String result = value == null ? null : value.trim();
        if (result != null && result.isEmpty()) result = null;
        if (required && result == null) throw error(label + "不能为空");
        if (result != null && result.length() > max) throw error(label + "不能超过" + max + "个字符");
        return result;
    }

    public static String choice(String value, String label, List<String> options) {
        String result = text(value, label, 100, false);
        if (result != null && !options.contains(result)) throw error(label + "仅支持：" + String.join("、", options));
        return result;
    }

    public static String id(String value) {
        return text(value, "记录ID", 64, true);
    }

    public static LocalDate date(String value, String label) {
        String result = text(value, label, 30, false);
        if (result == null) return null;
        for (DateTimeFormatter format : DATE_FORMATS) {
            try {
                return LocalDate.parse(result, format);
            } catch (DateTimeParseException ignored) {
                // 兼容原型中文日期及标准接口日期，不猜测不合法的日期。
            }
        }
        throw error(label + "格式须为yyyy-MM-dd或yyyy年M月d日，且必须为有效日期");
    }

    public static LocalDateTime now() {
        return LocalDateTime.now(ZONE);
    }

    public static String user() {
        try {
            TrustedPrincipal principal = AuthContextHolder.getPrincipal();
            if (principal != null) {
                for (String value : new String[]{principal.getUserNo(), principal.getUserCode(), principal.getLoginName()}) {
                    if (value != null && !value.isBlank()) return text(value, "操作人", 64, true);
                }
            }
        } catch (RuntimeException ignored) {
            // 只用于审计字段兜底；不关闭网关或框架的认证。
        }
        return "system";
    }

    public static void audit(AppSecurityRecord row, String id, String user, LocalDateTime at, boolean create) {
        row.setId(id);
        row.setUpdatedBy(user);
        row.setUpdatedAt(at);
        if (create) {
            row.setCreatedBy(user);
            row.setCreatedAt(at);
        }
    }

    public static void filing(AppSecurityFiling row) {
        row.setAppName(text(row.getAppName(), "App 名称", 200, true));
        row.setAppCode(text(row.getAppCode(), "APP编码", 100, false));
        row.setOrg(text(row.getOrg(), "机构名称", 500, true));
        row.setUnifiedSocialCreditCode(text(row.getUnifiedSocialCreditCode(), "统一社会信用代码", 32, true));
        row.setOrgType(choice(row.getOrgType(), "机构类型", AppSecurityConstants.ORG_TYPES));
        row.setRegProvinceCity(text(row.getRegProvinceCity(), "机构注册地（省/市）", 100, false));
        row.setRegCity(text(row.getRegCity(), "机构注册地（市）", 100, false));
        row.setBureau(text(row.getBureau(), "所属证监局", 100, false));
        row.setPlatform(AppSecurityFilingPlatforms.normalize(row.getPlatform()));
        row.setOther(AppSecurityFilingPlatforms.values(row.getPlatform()).contains("其它")
                ? text(row.getOther(), "其它平台具体内容", 200, true) : null);
        row.setCertified(choice(row.getCertified(), "是否通过认证", AppSecurityConstants.YES_NO));
        row.setCertNo(text(row.getCertNo(), "认证证书编号", 200, false));
        row.setPublicStatus(choice(row.getPublicStatus(), "公示状态", AppSecurityConstants.PUBLIC_STATUSES));
        row.setHuaweiMarketDownload(choice(row.getHuaweiMarketDownload(), "支持华为手机应用市场下载", AppSecurityConstants.YES_NO));
        row.setIpv6TrafficRatio(trafficRatio(row.getIpv6TrafficRatio()));
        row.setRemark(text(row.getRemark(), "备注", 2000, false));
    }

    private static String trafficRatio(String value) {
        String result = text(value, "检测支持IPV6访问的应用流量占比", 100, false);
        if (result == null) return null;
        try {
            BigDecimal number = new BigDecimal(result).stripTrailingZeros();
            if (number.compareTo(BigDecimal.ZERO) >= 0 && number.compareTo(BigDecimal.valueOf(100)) <= 0) {
                // 按数值比较合并：25.5与25.50表示同一占比；以文本保存避免数据库舍入。
                if (number.scale() > 98) throw error("检测支持IPV6访问的应用流量占比不能超过100个字符");
                return text(number.toPlainString(), "检测支持IPV6访问的应用流量占比", 100, false);
            }
        } catch (NumberFormatException ignored) {
            // 不接受百分号或非数值文本。
        }
        throw error("检测支持IPV6访问的应用流量占比须为0至100的数值，不带%号");
    }

    public static void certification(AppSecurityCertification row) {
        row.setAppName(text(row.getAppName(), "App 产品名称", 200, true));
        row.setAppCode(text(row.getAppCode(), "APP编码", 100, false));
        row.setPlatform(choice(row.getPlatform(), "平台类型", AppSecurityConstants.PLATFORMS));
        row.setOther(other(row.getPlatform(), row.getOther()));
        row.setVersion(text(row.getVersion(), "App 版本号", 100, false));
        row.setCertNo(text(row.getCertNo(), "证书编号", 200, false));
        row.setOrg(text(row.getOrg(), "单位名称", 500, false));
        row.setOrgType(choice(row.getOrgType(), "机构类型", AppSecurityConstants.ORG_TYPES));
        row.setBureau(text(row.getBureau(), "所属证监局", 100, false));
        row.setInspector(text(row.getInspector(), "检测机构", 500, false));
        row.setStatus(choice(row.getStatus(), "证书状态", AppSecurityConstants.CERT_STATUSES));
    }

    public static String other(String platform, String other) {
        return "其它".equals(platform) ? text(other, "其它平台具体内容", 200, true) : null;
    }

    public static void news(AppSecurityNews row) {
        row.setTitle(text(row.getTitle(), "标题", 300, true));
        row.setType(choice(row.getType() == null || row.getType().isBlank() ? "资讯" : row.getType(),
                "资讯类型", AppSecurityConstants.NEWS_TYPES));
        if (row.getDate() == null) row.setDate(LocalDate.now(ZONE));
        // 正文按原型提交内容原样保存；本期不引入HTML清洗依赖。
        if (row.getContent() != null && row.getContent().length() > 1_000_000) {
            throw error("正文不能超过1000000个字符");
        }
    }

    public static List<AppSecurityAttachment> attachments(List<AppSecurityAttachment> input) {
        if (input == null) return new ArrayList<>();
        List<AppSecurityAttachment> result = new ArrayList<>();
        for (AppSecurityAttachment source : input) {
            if (source == null) throw error("附件不能为空");
            AppSecurityAttachment row = new AppSecurityAttachment();
            row.setFileId(source.getFileId());
            row.setFileName(source.getFileName());
            row.setFileType(source.getFileType());
            row.setFileSize(source.getFileSize());
            result.add(row);
        }
        return result;
    }
}
