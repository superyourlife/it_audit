package com.szkingdom.module.dataReport.transport;

import com.szkingdom.koca.auth.context.AuthContextHolder;
import com.szkingdom.module.softwarevulnerability.constant.VulnRoleConstants;
import com.szkingdom.module.softwarevulnerability.util.VulnContext;
import org.bouncycastle.asn1.gm.GMNamedCurves;
import org.bouncycastle.crypto.engines.SM2Engine;
import org.bouncycastle.crypto.params.ECDomainParameters;
import org.bouncycastle.crypto.params.ECPrivateKeyParameters;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.math.BigInteger;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.SecureRandom;
import java.util.HexFormat;

@Component
public class FillTransport {
    private static final HexFormat HEX = HexFormat.of();
    private static final SecureRandom RANDOM = new SecureRandom();
    private static final BouncyCastleProvider PROVIDER = new BouncyCastleProvider();
    private final ECPrivateKeyParameters privateKey;
    private final String publicKey;

    public FillTransport(@Value("${data-report.transport.enabled:false}") boolean enabled,
                         @Value("${data-report.transport.sm2-private-key:}") String secret) {
        if (!enabled) {
            privateKey = null;
            publicKey = null;
            return;
        }
        if (!secret.matches("[0-9a-fA-F]{64}")) {
            throw new IllegalStateException("启用填报加密需要配置 32 字节 SM2 私钥");
        }
        var curve = GMNamedCurves.getByName("sm2p256v1");
        var domain = new ECDomainParameters(curve.getCurve(), curve.getG(), curve.getN(), curve.getH());
        privateKey = new ECPrivateKeyParameters(new BigInteger(secret, 16), domain);
        publicKey = HEX.formatHex(domain.getG().multiply(privateKey.getD()).normalize().getEncoded(false));
    }

    public record Policy(boolean enabled, String publicKey) {}
    public record Envelope(String wrappedKey, String iv, String output, String tag) {}
    public record Opened(byte[] plaintext, byte[] key) {}

    public Policy policy() {
        if (privateKey == null) return new Policy(false, null);
        var principal = VulnContext.requirePrincipal();
        boolean institution = VulnContext.hasAnyRole(principal, VulnRoleConstants.INSTITUTION,
                VulnRoleConstants.CORE_INSTITUTION);
        boolean regulator = AuthContextHolder.isCurrentAdmin(principal) ||
                VulnContext.hasAnyRole(principal, VulnRoleConstants.TECH_DEPT, VulnRoleConstants.CSRC_REGION,
                        VulnRoleConstants.CSTC);
        return institution || !regulator ? new Policy(true, publicKey) : new Policy(false, null);
    }

    public Opened open(Envelope envelope, String operation) throws Exception {
        byte[] wrapped = HEX.parseHex(envelope.wrappedKey());
        if (wrapped.length != 113 || wrapped[0] != 4 || envelope.tag().length() != 32) {
            throw new GeneralSecurityException();
        }
        var engine = new SM2Engine(SM2Engine.Mode.C1C3C2);
        engine.init(false, privateKey);
        byte[] key = engine.processBlock(wrapped, 0, wrapped.length);
        byte[] iv = HEX.parseHex(envelope.iv());
        Cipher cipher = cipher(Cipher.DECRYPT_MODE, key, iv, "request", operation);
        return new Opened(cipher.doFinal(HEX.parseHex(envelope.output() + envelope.tag())), key);
    }

    public Envelope seal(byte[] plain, byte[] key, String operation) throws GeneralSecurityException {
        byte[] iv = new byte[12];
        RANDOM.nextBytes(iv);
        byte[] result = cipher(Cipher.ENCRYPT_MODE, key, iv, "response", operation).doFinal(plain);
        int tagStart = result.length - 16;
        return new Envelope(null, HEX.formatHex(iv), HEX.formatHex(result, 0, tagStart),
                HEX.formatHex(result, tagStart, result.length));
    }

    private Cipher cipher(int mode, byte[] key, byte[] iv, String direction, String operation)
            throws GeneralSecurityException {
        if (key.length != 16 || iv.length != 12) throw new GeneralSecurityException();
        Cipher cipher = Cipher.getInstance("SM4/GCM/NoPadding", PROVIDER);
        cipher.init(mode, new SecretKeySpec(key, "SM4"), new GCMParameterSpec(128, iv));
        cipher.updateAAD(("fill/1/" + direction + "/" + operation).getBytes(StandardCharsets.UTF_8));
        return cipher;
    }
}
