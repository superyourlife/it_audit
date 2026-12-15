package com.szkingdom.common.crypto;

import org.bouncycastle.crypto.InvalidCipherTextException;
import org.bouncycastle.crypto.engines.SM4Engine;
import org.bouncycastle.crypto.modes.GCMBlockCipher;
import org.bouncycastle.crypto.modes.GCMModeCipher;
import org.bouncycastle.crypto.params.AEADParameters;
import org.bouncycastle.crypto.params.KeyParameter;

import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.Arrays;
import java.util.Base64;

/**
 * SM4-GCM 字段加解密，不依赖 Spring，便于单元测试和脚本复用。
 *
 * <p>密文格式：{@code 版本:IV:密文:校验值}，三段都是 Base64，例如 {@code v1:xxxx:yyyy:zzzz}。
 * 版本号用来找密钥，以后轮换密钥时旧数据仍能解密。</p>
 */
public final class Sm4GcmCipher {

    /** GCM 推荐 12 字节 IV。 */
    private static final int IV_BYTES = 12;
    /** 校验值 16 字节（128 位）。 */
    private static final int TAG_BYTES = 16;
    private static final SecureRandom RANDOM = new SecureRandom();

    private Sm4GcmCipher() {
    }

    /**
     * 加密明文。
     *
     * @param plaintext 明文，不能为空
     * @param version   密钥版本，例如 v1，不能含冒号
     * @param key       16 字节 SM4 密钥
     */
    public static String encrypt(String plaintext, String version, byte[] key) {
        checkKey(key);
        byte[] iv = new byte[IV_BYTES];
        RANDOM.nextBytes(iv);
        byte[] input = plaintext.getBytes(StandardCharsets.UTF_8);
        GCMModeCipher cipher = GCMBlockCipher.newInstance(new SM4Engine());
        cipher.init(true, new AEADParameters(new KeyParameter(key), TAG_BYTES * 8, iv));
        byte[] out = new byte[cipher.getOutputSize(input.length)];
        int len = cipher.processBytes(input, 0, input.length, out, 0);
        try {
            len += cipher.doFinal(out, len);
        } catch (InvalidCipherTextException e) {
            throw new IllegalStateException("SM4-GCM 加密失败", e);
        }
        byte[] body = Arrays.copyOfRange(out, 0, len - TAG_BYTES);
        byte[] tag = Arrays.copyOfRange(out, len - TAG_BYTES, len);
        Base64.Encoder b64 = Base64.getEncoder();
        return version + ":" + b64.encodeToString(iv) + ":" + b64.encodeToString(body) + ":" + b64.encodeToString(tag);
    }

    /**
     * 解密 {@link #encrypt} 生成的密文。校验值不对时抛异常，说明密文被改过或密钥不对。
     */
    public static String decrypt(ParsedCiphertext parsed, byte[] key) {
        checkKey(key);
        byte[] input = new byte[parsed.body().length + parsed.tag().length];
        System.arraycopy(parsed.body(), 0, input, 0, parsed.body().length);
        System.arraycopy(parsed.tag(), 0, input, parsed.body().length, parsed.tag().length);
        GCMModeCipher cipher = GCMBlockCipher.newInstance(new SM4Engine());
        cipher.init(false, new AEADParameters(new KeyParameter(key), TAG_BYTES * 8, parsed.iv()));
        byte[] out = new byte[cipher.getOutputSize(input.length)];
        int len = cipher.processBytes(input, 0, input.length, out, 0);
        try {
            len += cipher.doFinal(out, len);
        } catch (InvalidCipherTextException e) {
            throw new IllegalStateException("SM4-GCM 校验失败：密文被修改或密钥不匹配", e);
        }
        return new String(out, 0, len, StandardCharsets.UTF_8);
    }

    /**
     * 解析密文；不是本组件生成的格式时返回 null（按明文处理）。
     * 判断规则：4 段、版本形如 v+数字、IV 12 字节、校验值 16 字节，误判普通文本的概率可以忽略。
     */
    public static ParsedCiphertext parse(String value) {
        if (value == null || value.length() < 2 || value.charAt(0) != 'v') {
            return null;
        }
        String[] parts = value.split(":", -1);
        if (parts.length != 4 || !parts[0].matches("v\\d{1,4}")) {
            return null;
        }
        try {
            Base64.Decoder b64 = Base64.getDecoder();
            byte[] iv = b64.decode(parts[1]);
            byte[] body = b64.decode(parts[2]);
            byte[] tag = b64.decode(parts[3]);
            if (iv.length != IV_BYTES || tag.length != TAG_BYTES) {
                return null;
            }
            return new ParsedCiphertext(parts[0], iv, body, tag);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /** 把十六进制密钥转成字节，要求正好 16 字节。 */
    public static byte[] hexKey(String hex) {
        if (hex == null) {
            throw new IllegalArgumentException("SM4 密钥未配置");
        }
        String h = hex.trim();
        if (h.length() != 32 || !h.matches("[0-9a-fA-F]+")) {
            throw new IllegalArgumentException("SM4 密钥必须是 32 位十六进制（16 字节）");
        }
        byte[] key = new byte[16];
        for (int i = 0; i < 16; i++) {
            key[i] = (byte) Integer.parseInt(h.substring(i * 2, i * 2 + 2), 16);
        }
        return key;
    }

    private static void checkKey(byte[] key) {
        if (key == null || key.length != 16) {
            throw new IllegalArgumentException("SM4 密钥必须是 16 字节");
        }
    }

    /** 解析后的密文各部分。 */
    public record ParsedCiphertext(String version, byte[] iv, byte[] body, byte[] tag) {
    }
}
