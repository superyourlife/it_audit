package com.szkingdom.module.warnNotice;

import com.szkingdom.module.sync.remote.SyncSigner;
import com.szkingdom.module.warnNotice.controller.HuaqingNoticeController;
import com.szkingdom.module.warnNotice.dto.HuaqingNoticeDto;
import com.szkingdom.module.warnNotice.model.WarnNotice;
import com.szkingdom.module.warnNotice.service.impl.WarnNoticeFlow;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.WriteListener;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

/** 华清推送接口：验签、防重放、错误返回。 */
class WarnNoticeHuaqingApiTest {

    private static final String KEY = "0123456789abcdef0123456789abcdef";
    private static final String BODY = "{\"title\":\"标题\",\"noticeType\":\"威胁情报\",\"content\":\"正文\"}";

    private final WarnNoticeFlow flow = mock(WarnNoticeFlow.class);
    private final HuaqingNoticeController controller = new HuaqingNoticeController(flow, KEY, 300);
    private int status;

    @Test
    void 签名正确存为草稿并返回编号_重复请求和错误签名被拒绝() throws IOException {
        WarnNotice saved = new WarnNotice();
        saved.setNoticeNo("YJTB-1");
        when(flow.receiveHuaqing(any())).thenReturn(saved);
        String[] headers = sign(KEY, BODY);

        assertTrue(call(headers, BODY).contains("\"noticeNo\":\"YJTB-1\""));
        assertEquals(200, status);
        ArgumentCaptor<HuaqingNoticeDto> dto = ArgumentCaptor.forClass(HuaqingNoticeDto.class);
        verify(flow).receiveHuaqing(dto.capture());
        assertEquals("威胁情报", dto.getValue().getNoticeType());

        assertTrue(call(headers, BODY).contains("重复请求"));
        assertEquals(403, status);
        call(sign("ffffffffffffffffffffffffffffffff", BODY), BODY);
        assertEquals(403, status);
        call(sign(KEY, BODY), BODY.replace("正文", "改过"));
        assertEquals(403, status);
        call(new String[]{null, null, null}, BODY);
        assertEquals(403, status);
        verify(flow, times(1)).receiveHuaqing(any());
    }

    @Test
    void 报文格式不对或内容不合规时返回400() throws IOException {
        call(sign(KEY, "{"), "{");
        assertEquals(400, status);
        when(flow.receiveHuaqing(any())).thenThrow(new IllegalArgumentException("title 不能为空"));
        assertTrue(call(sign(KEY, "{}"), "{}").contains("title 不能为空"));
        assertEquals(400, status);
    }

    private static String[] sign(String key, String body) {
        return new SyncSigner(key, 300).sign("warn-notice", body.getBytes(StandardCharsets.UTF_8));
    }

    private String call(String[] headers, String body) throws IOException {
        HttpServletRequest request = mock(HttpServletRequest.class);
        ByteArrayInputStream in = new ByteArrayInputStream(body.getBytes(StandardCharsets.UTF_8));
        when(request.getInputStream()).thenReturn(new ServletInputStream() {
            @Override public int read() { return in.read(); }
            @Override public boolean isFinished() { return in.available() == 0; }
            @Override public boolean isReady() { return true; }
            @Override public void setReadListener(ReadListener listener) { }
        });
        when(request.getHeader(SyncSigner.HEADER_TIMESTAMP)).thenReturn(headers[0]);
        when(request.getHeader(SyncSigner.HEADER_NONCE)).thenReturn(headers[1]);
        when(request.getHeader(SyncSigner.HEADER_SIGNATURE)).thenReturn(headers[2]);
        HttpServletResponse response = mock(HttpServletResponse.class);
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        when(response.getOutputStream()).thenReturn(new ServletOutputStream() {
            @Override public void write(int b) { out.write(b); }
            @Override public boolean isReady() { return true; }
            @Override public void setWriteListener(WriteListener listener) { }
        });
        doAnswer(call -> status = call.getArgument(0)).when(response).setStatus(anyInt());
        controller.receive(request, response);
        return out.toString(StandardCharsets.UTF_8);
    }
}
