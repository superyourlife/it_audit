package com.szkingdom.module.sync.remote;

import com.szkingdom.module.sync.core.Digests;
import org.bouncycastle.crypto.digests.SM3Digest;
import org.bouncycastle.crypto.macs.HMac;
import org.bouncycastle.crypto.params.KeyParameter;
import org.bouncycastle.util.encoders.Hex;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 同步接口签名（SM3-HMAC）。
 *
 * <p>待签串：{@code 接口名 \n 时间戳(毫秒) \n 随机串 \n SM3(请求体)十六进制}。只签接口名、不签完整路径，
 * 这样 nginx 改写路径前缀不影响验签。请求头：X-Sync-Timestamp、X-Sync-Nonce、X-Sync-Signature。</p>
 *
 * <p>校验：时间戳偏差不超过配置秒数；随机串在有效期内不能重复（单节点内存记录，多节点时靠 HTTPS 和 IP 白名单兜底）。</p>
 */
public class SyncSigner {

    public static final String HEADER_TIMESTAMP = "X-Sync-Timestamp";
    public static final String HEADER_NONCE = "X-Sync-Nonce";
    public static final String HEADER_SIGNATURE = "X-Sync-Signature";

    private static final SecureRandom RANDOM = new SecureRandom();

    private final byte[] key;
    private final long maxSkewMillis;
    private final Map<String, Long> seenNonces = new ConcurrentHashMap<>();

    public SyncSigner(String signKey, int maxSkewSeconds) {
        if (signKey == null || signKey.trim().length() < 16) {
            throw new IllegalStateException("sync.sign-key 未配置或少于 16 个字符");
        }
        this.key = signKey.trim().getBytes(StandardCharsets.UTF_8);
        this.maxSkewMillis = Math.max(30, maxSkewSeconds) * 1000L;
    }

    /** 生成请求头的三个值：时间戳、随机串、签名。 */
    public String[] sign(String action, byte[] body) {
        String ts = String.valueOf(System.currentTimeMillis());
        byte[] nonceBytes = new byte[16];
        RANDOM.nextBytes(nonceBytes);
        String nonce = Hex.toHexString(nonceBytes);
        return new String[]{ts, nonce, signature(action, ts, nonce, body)};
    }

    /** 校验签名，失败抛 {@link SecurityException}。 */
    public void verify(String action, String ts, String nonce, String signature, byte[] body) {
        if (ts == null || nonce == null || signature == null || nonce.length() > 64) {
            throw new SecurityException("缺少签名头");
        }
        long t;
        try {
            t = Long.parseLong(ts);
        } catch (NumberFormatException e) {
            throw new SecurityException("时间戳格式不对");
        }
        long now = System.currentTimeMillis();
        if (Math.abs(now - t) > maxSkewMillis) {
            throw new SecurityException("时间戳超出允许偏差");
        }
        String expected = signature(action, ts, nonce, body);
        if (!MessageDigest.isEqual(expected.getBytes(StandardCharsets.US_ASCII),
            signature.trim().toLowerCase().getBytes(StandardCharsets.US_ASCII))) {
            throw new SecurityException("签名不正确");
        }
        purgeNonces(now);
        if (seenNonces.putIfAbsent(nonce, t) != null) {
            throw new SecurityException("重复请求");
        }
    }

    String signature(String action, String ts, String nonce, byte[] body) {
        String text = action + "\n" + ts + "\n" + nonce + "\n" + Digests.sm3Hex(body == null ? new byte[0] : body);
        HMac mac = new HMac(new SM3Digest());
        mac.init(new KeyParameter(key));
        byte[] in = text.getBytes(StandardCharsets.UTF_8);
        mac.update(in, 0, in.length);
        byte[] out = new byte[mac.getMacSize()];
        mac.doFinal(out, 0);
        return Hex.toHexString(out);
    }

    private void purgeNonces(long now) {
        if (seenNonces.size() < 1000) {
            return;
        }
        for (Iterator<Map.Entry<String, Long>> it = seenNonces.entrySet().iterator(); it.hasNext(); ) {
            if (Math.abs(now - it.next().getValue()) > maxSkewMillis * 2) {
                it.remove();
            }
        }
    }
}
