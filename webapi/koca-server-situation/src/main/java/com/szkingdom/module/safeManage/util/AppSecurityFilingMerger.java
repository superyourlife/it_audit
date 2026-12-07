package com.szkingdom.module.safeManage.util;

import com.szkingdom.module.safeManage.model.AppSecurityFiling;
import org.springframework.beans.BeanUtils;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** 校验整份备案文件的公共字段一致性后，按App名称合并平台；不访问数据库。 */
public final class AppSecurityFilingMerger {
    private AppSecurityFilingMerger() { }

    public static List<AppSecurityFiling> merge(List<AppSecurityFiling> rows) {
        var byName = new LinkedHashMap<String, AppSecurityFiling>();
        for (AppSecurityFiling row : rows) {
            AppSecurityFiling existing = byName.get(row.getAppName());
            if (existing == null) {
                var copy = new AppSecurityFiling();
                BeanUtils.copyProperties(row, copy);
                byName.put(row.getAppName(), copy);
                continue;
            }
            if (!fields(existing).equals(fields(row))
                    || (existing.getOther() != null && row.getOther() != null
                    && !Objects.equals(existing.getOther(), row.getOther()))) {
                String name = row.getAppName();
                if (!name.toUpperCase(Locale.ROOT).endsWith("APP")) name += "APP";
                throw AppSecurityValidation.error(name + "存在业务字段不一致，请重新录入");
            }
            var platforms = new LinkedHashSet<>(AppSecurityFilingPlatforms.values(existing.getPlatform()));
            platforms.addAll(AppSecurityFilingPlatforms.values(row.getPlatform()));
            existing.setPlatform(AppSecurityFilingPlatforms.normalize(String.join("/", platforms)));
            if (existing.getOther() == null) existing.setOther(row.getOther());
        }
        // certNo在一致性比较完成后才按原业务规则清空，避免“未认证”掩盖原始证书编号冲突。
        List<AppSecurityFiling> result = new ArrayList<>(byName.values());
        for (AppSecurityFiling row : result) {
            if ("否".equals(row.getCertified())) row.setCertNo(null);
        }
        return result;
    }

    private static BusinessFields fields(AppSecurityFiling row) {
        return new BusinessFields(row.getAppCode(), row.getOrg(), row.getUnifiedSocialCreditCode(), row.getOrgType(),
                row.getRegProvinceCity(), row.getRegCity(), row.getBureau(), row.getCertified(),
                row.getCertNo(), row.getPublicStatus(), row.getPublicDate(), row.getHuaweiMarketDownload(),
                row.getIpv6TrafficRatio(), row.getDetectionDate(), row.getRemark());
    }

    // 显式列出全部公共业务字段；平台/其它平台说明及ID、审计字段、导入序号不参与比较。
    private record BusinessFields(String appCode, String org, String creditCode, String orgType, String provinceCity,
                                  String city, String bureau, String certified, String certNo,
                                  String publicStatus, LocalDate publicDate, String huaweiMarketDownload,
                                  String ipv6TrafficRatio, LocalDate detectionDate, String remark) { }
}
