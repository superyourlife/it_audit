package com.szkingdom.module.safeManage.util;

import com.szkingdom.module.safeManage.constant.AppSecurityConstants;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/** 备案多平台沿用字符串接口，以/分隔；认证仍按单平台处理。 */
public final class AppSecurityFilingPlatforms {
    private AppSecurityFilingPlatforms() { }

    public static List<String> values(String value) {
        if (value == null || value.isBlank()) return List.of();
        return Arrays.stream(value.split("/"))
                .map(String::trim).filter(item -> !item.isEmpty()).distinct().toList();
    }

    public static String normalize(String value) {
        List<String> values = values(value);
        if (values.isEmpty()) return null;
        for (String platform : values) {
            AppSecurityValidation.choice(platform, "平台类型", AppSecurityConstants.PLATFORMS);
        }
        // 用字典顺序统一展示，避免相同平台集合因导入顺序不同产生不同结果。
        return AppSecurityConstants.PLATFORMS.stream().filter(values::contains).collect(Collectors.joining("/"));
    }
}
