package com.szkingdom.module.custom.ssoLogin.util;

import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.security.SecureRandom;

/**
 * 外部身份自动开户使用的内部用户编号生成器。
 *
 * <p>生成格式为前缀加 26 位 ULID；调用方必须确保前缀不为空且总长度满足
 * {@code user_no varchar(32)} 约束。</p>
 */
@Component
public class ZzjsExternalUserNoGenerator {

    private static final char[] ENCODING =
            "0123456789ABCDEFGHJKMNPQRSTVWXYZ".toCharArray();

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    /**
     * 生成一个新的内部用户编号。
     *
     * @param prefix 用户编号前缀，例如 {@code WX_}、{@code CAS_}
     * @return 前缀加 26 位 ULID
     */
    public String nextUserNo(String prefix) {
        String normalizedPrefix = StringUtils.trimToNull(prefix);
        if (normalizedPrefix == null) {
            throw new IllegalArgumentException("用户编号前缀不能为空");
        }
        byte[] randomness = new byte[10];
        SECURE_RANDOM.nextBytes(randomness);
        return normalizedPrefix + encode(System.currentTimeMillis(), randomness);
    }

    private String encode(long timestamp, byte[] randomness) {
        char[] result = new char[26];
        for (int i = 0; i < 10; i++) {
            int shift = 45 - i * 5;
            result[i] = ENCODING[(int) ((timestamp >>> shift) & 0x1F)];
        }
        for (int i = 10; i < 26; i++) {
            int bitOffset = (i - 10) * 5;
            int value = 0;
            for (int bit = 0; bit < 5; bit++) {
                int absoluteBit = bitOffset + bit;
                int byteIndex = absoluteBit / 8;
                int bitInByte = 7 - absoluteBit % 8;
                value = (value << 1) | ((randomness[byteIndex] >>> bitInByte) & 1);
            }
            result[i] = ENCODING[value];
        }
        return new String(result);
    }
}
