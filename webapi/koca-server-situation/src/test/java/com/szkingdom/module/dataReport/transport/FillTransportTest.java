package com.szkingdom.module.dataReport.transport;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.szkingdom.koca.auth.bean.TrustedPrincipal;
import com.szkingdom.koca.auth.context.AuthContextHolder;
import jakarta.servlet.http.HttpServletRequest;
import org.bouncycastle.jce.provider.BouncyCastleProvider;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import javax.crypto.Cipher;
import javax.crypto.spec.GCMParameterSpec;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

class FillTransportTest {
    // sm-crypto-v2 生成的跨端样本；测试标量为 1，与部署密钥无关。
    private static final String KEY = "0".repeat(63) + "1";
    private static final String JSON = "{\"value\":\"测试-314\"}";
    private static final String PACKET = """
        {"wrappedKey":"04e067e1576c40d45fb082f6e8f24ddef19ab1f3c39f2b9586c3eaacc3b0643d2d64cb953eeb8e25c968502992d4d418d87419e40db0a7e6b7a94592a27eb752bb21c858fb31321f72eac7560f794e7c1391a6c8af1dbdeeaee6a40ee403426d9310421ff313064e35690688c1b11a1516",
         "iv":"222222222222222222222222","output":"4ce03219b468894d14923c3727ce8c66692cbae0c161","tag":"0c6b8c5556eed4607452afeeacacbc0c"}
        """;
    private final ObjectMapper json = new ObjectMapper();

    @RestController
    static class Echo {
        boolean fail;

        @FillPayload
        @PostMapping("/save")
        public Map<String, String> save(@RequestBody(required = false) Map<String, String> input) {
            if (fail) throw new IllegalArgumentException(input.get("value"));
            return input;
        }

        @ExceptionHandler(IllegalArgumentException.class)
        public Map<String, String> error(IllegalArgumentException e) {
            return Map.of("msg", e.getMessage());
        }
    }

    private MockMvc mvc(Echo echo, boolean enabled) {
        var transport = spy(new FillTransport(enabled, enabled ? KEY : ""));
        doReturn(new FillTransport.Policy(enabled, null)).when(transport).policy();
        HttpServletRequest request = mock(HttpServletRequest.class, invocation -> {
            var current = (ServletRequestAttributes) RequestContextHolder.currentRequestAttributes();
            return invocation.getMethod().invoke(current.getRequest(), invocation.getArguments());
        });
        return MockMvcBuilders.standaloneSetup(echo)
                .setControllerAdvice(new FillBodyAdvice(transport, json, request)).build();
    }

    private byte[] send(MockMvc mvc, String body, int status) throws Exception {
        var response = mvc.perform(post("/save").contentType(MediaType.APPLICATION_JSON).content(body))
                .andReturn().getResponse();
        assertEquals(status, response.getStatus());
        return response.getContentAsByteArray();
    }

    @Test
    void encryptedSuccessAndBusinessError() throws Exception {
        Echo echo = new Echo();
        MockMvc mvc = mvc(echo, true);
        for (boolean fail : new boolean[]{false, true}) {
            echo.fail = fail;
            byte[] wire = send(mvc, PACKET, 200);
            assertFalse(new String(wire, StandardCharsets.UTF_8).contains("测试-314"));
            var packet = json.readValue(wire, FillTransport.Envelope.class);
            var hex = HexFormat.of();
            var cipher = Cipher.getInstance("SM4/GCM/NoPadding", new BouncyCastleProvider());
            cipher.init(Cipher.DECRYPT_MODE, new SecretKeySpec(hex.parseHex("11".repeat(16)), "SM4"),
                    new GCMParameterSpec(128, hex.parseHex(packet.iv())));
            cipher.updateAAD("fill/1/response/save".getBytes(StandardCharsets.UTF_8));
            byte[] body = cipher.doFinal(hex.parseHex(packet.output() + packet.tag()));
            assertEquals("测试-314", json.readTree(body).get(fail ? "msg" : "value").asText());
        }
    }

    @Test
    void rejectsPlaintextOrTamperingBeforeBusinessMethod() throws Exception {
        Echo echo = spy(new Echo());
        MockMvc mvc = mvc(echo, true);
        send(mvc, "", 400);
        send(mvc, JSON, 400);
        send(mvc, PACKET.replace("0c6b8c", "1c6b8c"), 400);
        verify(echo, never()).save(anyMap());
    }

    @Test
    void rolePolicyProtectsInstitutionsAndOnlyExemptsRecognizedRegulators() {
        var transport = new FillTransport(true, KEY);
        try (var auth = mockStatic(AuthContextHolder.class)) {
            var principal = mock(TrustedPrincipal.class);
            auth.when(AuthContextHolder::getPrincipal).thenReturn(principal);
            assertTrue(transport.policy().enabled());
            when(principal.getOthers()).thenReturn(Map.of("roleInfos", List.of(Map.of("roleName", "科技司"))));
            assertFalse(transport.policy().enabled());
            when(principal.getOthers()).thenReturn(Map.of("roleInfos", List.of(
                    Map.of("roleName", "科技司"), Map.of("roleName", "核心机构人员"))));
            assertTrue(transport.policy().enabled());
            assertTrue(transport.policy().publicKey().startsWith("04"));
        }
    }

    @Test
    void disabledKeepsOriginalContractAndEnabledRequiresKey() throws Exception {
        assertEquals(json.readTree(JSON), json.readTree(send(mvc(new Echo(), false), JSON, 200)));
        assertFalse(new FillTransport(false, "").policy().enabled());
        assertThrows(IllegalStateException.class, () -> new FillTransport(true, ""));
    }
}
