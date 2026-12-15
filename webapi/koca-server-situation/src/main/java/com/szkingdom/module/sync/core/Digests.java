package com.szkingdom.module.sync.core;

import org.bouncycastle.crypto.digests.SM3Digest;
import org.bouncycastle.util.encoders.Hex;

import java.nio.charset.StandardCharsets;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * 同步用的摘要（SM3）。都按明文计算：互联网的加密字段先解密再算，否则同样的内容每次加密结果都不同。
 */
public final class Digests {

    /** 列摘要长度（十六进制字符数）。只用于判断一列有没有变，48 位足够。 */
    private static final int COLUMN_HASH_HEX = 12;

    private Digests() {
    }

    public static String sm3Hex(byte[] data) {
        SM3Digest d = new SM3Digest();
        d.update(data, 0, data.length);
        byte[] out = new byte[d.getDigestSize()];
        d.doFinal(out, 0);
        return Hex.toHexString(out);
    }

    public static String sm3Hex(String text) {
        return sm3Hex(text.getBytes(StandardCharsets.UTF_8));
    }

    /** 一列值的摘要，null 和空串区分开。 */
    public static String columnHash(String value) {
        String marked = value == null ? "\u0000" : "\u0001" + value;
        return sm3Hex(marked).substring(0, COLUMN_HASH_HEX);
    }

    /** 指定列的列摘要（合并基准）。 */
    public static Map<String, String> columnHashes(Map<String, String> row, Collection<String> columns) {
        Map<String, String> hashes = new LinkedHashMap<>();
        for (String c : columns) {
            hashes.put(c, columnHash(row.get(c)));
        }
        return hashes;
    }

    /**
     * 整行摘要：对行里的全部列（按列名排序）计算。两边读出的行包含同样的列时结果相同，
     * 用于全表比对和写入前的“行没被改过”校验。
     */
    public static String rowDigest(Map<String, String> row) {
        if (row == null) {
            return null;
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : new TreeMap<>(row).entrySet()) {
            sb.append(e.getKey()).append('=').append(columnHash(e.getValue())).append('\n');
        }
        return sm3Hex(sb.toString()).substring(0, 32);
    }

    /** 整表摘要：主键文本 → 行摘要 的有序集合再算一次。 */
    public static String tableDigest(Map<String, String> rowDigests) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, String> e : new TreeMap<>(rowDigests).entrySet()) {
            sb.append(e.getKey()).append('=').append(e.getValue()).append('\n');
        }
        return sm3Hex(sb.toString()).substring(0, 32);
    }
}
