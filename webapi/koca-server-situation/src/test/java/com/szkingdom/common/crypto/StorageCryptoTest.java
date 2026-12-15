package com.szkingdom.common.crypto;

import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** 落库加解密：往返、容忍明文、篡改检测、密钥轮换、开关关闭。 */
class StorageCryptoTest {

    private static final String KEY1 = "0123456789abcdef0123456789abcdef";
    private static final String KEY2 = "fedcba9876543210fedcba9876543210";

    @Test
    void encryptsAndDecryptsChineseText() {
        StorageCrypto crypto = new StorageCrypto(true, "v1", Map.of("v1", KEY1));
        String plain = "机构信息：上海某证券公司，IT 投入 1,234.56 万元";
        String cipher = crypto.encrypt(plain);
        assertTrue(cipher.startsWith("v1:"));
        assertNotEquals(plain, cipher);
        assertNotEquals(cipher, crypto.encrypt(plain), "每次加密的 IV 不同，密文也不同");
        assertEquals(plain, crypto.decrypt(cipher));
        assertEquals(cipher, crypto.encrypt(cipher), "已是密文不重复加密");
    }

    @Test
    void decryptToleratesPlaintextAndNulls() {
        StorageCrypto crypto = new StorageCrypto(true, "v1", Map.of("v1", KEY1));
        assertEquals("普通文本", crypto.decrypt("普通文本"));
        assertEquals("v1:不是密文", crypto.decrypt("v1:不是密文"));
        assertEquals("", crypto.decrypt(""));
        assertEquals(null, crypto.decrypt(null));
        assertEquals("", crypto.encrypt(""));
    }

    @Test
    void detectsTampering() {
        StorageCrypto crypto = new StorageCrypto(true, "v1", Map.of("v1", KEY1));
        String cipher = crypto.encrypt("重要数据");
        String[] parts = cipher.split(":");
        char[] body = parts[2].toCharArray();
        body[0] = body[0] == 'A' ? 'B' : 'A';
        String tampered = parts[0] + ":" + parts[1] + ":" + new String(body) + ":" + parts[3];
        assertThrows(RuntimeException.class, () -> crypto.decrypt(tampered));
    }

    @Test
    void oldKeyVersionStillDecryptsAfterRotation() {
        StorageCrypto v1 = new StorageCrypto(true, "v1", Map.of("v1", KEY1));
        String old = v1.encrypt("旧数据");
        StorageCrypto v2 = new StorageCrypto(true, "v2", Map.of("v1", KEY1, "v2", KEY2));
        assertEquals("旧数据", v2.decrypt(old));
        assertTrue(v2.encrypt("新数据").startsWith("v2:"));
        StorageCrypto withoutOldKey = new StorageCrypto(true, "v2", Map.of("v2", KEY2));
        assertThrows(IllegalStateException.class, () -> withoutOldKey.decrypt(old));
    }

    @Test
    void disabledDoesNotEncryptButStillDecrypts() {
        String cipher = new StorageCrypto(true, "v1", Map.of("v1", KEY1)).encrypt("内容");
        StorageCrypto off = new StorageCrypto(false, "v1", Map.of("v1", KEY1));
        assertFalse(off.isEnabled());
        assertEquals("内容", off.encrypt("内容"));
        assertEquals("内容", off.decrypt(cipher));
    }

    @Test
    void enabledWithoutKeyFailsFast() {
        assertThrows(IllegalStateException.class, () -> new StorageCrypto(true, "v1", Map.of()));
    }
}
