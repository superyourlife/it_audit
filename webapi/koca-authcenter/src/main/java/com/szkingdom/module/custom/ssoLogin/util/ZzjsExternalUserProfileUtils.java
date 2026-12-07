package com.szkingdom.module.custom.ssoLogin.util;

import com.szkingdom.module.custom.ssoLogin.model.ZzjsExternalUserProfile;
import org.apache.commons.lang3.StringUtils;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Locale;

/**
 * 第三方用户资料清洗和自动开户姓名生成工具。
 */
public final class ZzjsExternalUserProfileUtils {

    private static final int USER_NAME_MAX_LENGTH = 32;

    private static final int GENERATED_NAME_SOURCE_MAX_LENGTH = 20;

    private static final int MOBILE_MAX_LENGTH = 11;

    private static final int EMAIL_MAX_LENGTH = 32;

    private ZzjsExternalUserProfileUtils() {
    }

    /**
     * 生成自动开户用户姓名。
     *
     * @param externalUserId 外部用户标识
     * @param profile 第三方用户资料
     * @param fallbackNamePrefix 占位姓名前缀
     * @return 不超过 32 个码点的用户姓名
     */
    public static String resolveNewUserName(
            String externalUserId,
            ZzjsExternalUserProfile profile,
            String fallbackNamePrefix) {
        String sourceName = profile == null ? null : profile.getName();
        String validName = resolveValidUserName(sourceName);
        if (validName != null) {
            return validName;
        }

        String hash = shortHash(externalUserId);
        String trimmed = StringUtils.trimToNull(sourceName);
        if (trimmed == null) {
            return fallbackNamePrefix + "_" + hash;
        }
        return truncateByCodePoints(trimmed, GENERATED_NAME_SOURCE_MAX_LENGTH) + "_" + hash;
    }

    /**
     * 清洗手机号。
     *
     * @param sourceMobile 原始手机号
     * @return 合法手机号；非法时返回 null
     */
    public static String resolveMobile(String sourceMobile) {
        String mobile = StringUtils.trimToNull(sourceMobile);
        if (mobile == null) {
            return null;
        }
        mobile = mobile.replaceAll("\\s+", "");
        if (mobile.startsWith("+86")) {
            mobile = mobile.substring(3);
        }
        if (mobile.length() > MOBILE_MAX_LENGTH || !mobile.matches("\\d+")) {
            return null;
        }
        return mobile;
    }

    /**
     * 清洗邮箱。
     *
     * @param sourceEmail 原始邮箱
     * @return 合法邮箱；非法时返回 null
     */
    public static String resolveEmail(String sourceEmail) {
        String email = StringUtils.trimToNull(sourceEmail);
        if (email == null || email.length() > EMAIL_MAX_LENGTH || !email.contains("@")) {
            return null;
        }
        return email;
    }

    /**
     * 判断是否为第三方远程头像地址。
     *
     * @param value 用户头像字段
     * @return 是否为 http/https 地址
     */
    public static boolean isRemoteUrl(String value) {
        String candidate = StringUtils.trimToNull(value);
        return candidate != null
                && (StringUtils.startsWithIgnoreCase(candidate, "http://")
                || StringUtils.startsWithIgnoreCase(candidate, "https://"));
    }

    /**
     * 获取合法的用户姓名。
     *
     * @param sourceName 原始姓名
     * @return 去除首尾空白后的姓名；为空或超过 32 个码点时返回 null
     */
    public static String resolveValidUserName(String sourceName) {
        String name = StringUtils.trimToNull(sourceName);
        if (name == null || name.codePointCount(0, name.length()) > USER_NAME_MAX_LENGTH) {
            return null;
        }
        return name;
    }

    private static String truncateByCodePoints(String value, int maxCodePoints) {
        int codePoints = value.codePointCount(0, value.length());
        if (codePoints <= maxCodePoints) {
            return value;
        }
        int end = value.offsetByCodePoints(0, maxCodePoints);
        return value.substring(0, end);
    }

    private static String shortHash(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest)
                    .substring(0, 8)
                    .toUpperCase(Locale.ROOT);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("当前JDK不支持SHA-256", e);
        }
    }
}
