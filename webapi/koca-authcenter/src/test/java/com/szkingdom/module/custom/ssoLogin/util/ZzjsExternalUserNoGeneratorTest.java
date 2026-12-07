package com.szkingdom.module.custom.ssoLogin.util;

import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ZzjsExternalUserNoGeneratorTest {

    private final ZzjsExternalUserNoGenerator generator = new ZzjsExternalUserNoGenerator();

    @Test
    void shouldGenerateWeChatUserNo() {
        String userNo = generator.nextUserNo("WX_");

        assertTrue(userNo.startsWith("WX_"));
        assertEquals(29, userNo.length());
        assertTrue(userNo.substring(3).matches("[0-9A-HJKMNP-TV-Z]{26}"));
    }

    @Test
    void shouldGenerateCasUserNo() {
        String userNo = generator.nextUserNo("CAS_");

        assertTrue(userNo.startsWith("CAS_"));
        assertEquals(30, userNo.length());
        assertTrue(userNo.substring(4).matches("[0-9A-HJKMNP-TV-Z]{26}"));
    }

    @Test
    void shouldRejectBlankPrefix() {
        assertThrows(IllegalArgumentException.class, () -> generator.nextUserNo("  "));
    }

    @Test
    void shouldGenerateDistinctUserNos() {
        Set<String> userNos = new HashSet<>();
        for (int i = 0; i < 1000; i++) {
            userNos.add(generator.nextUserNo("WX_"));
        }
        assertEquals(1000, userNos.size());
    }
}
