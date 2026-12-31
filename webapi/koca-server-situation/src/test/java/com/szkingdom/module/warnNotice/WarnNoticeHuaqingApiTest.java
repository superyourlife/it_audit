package com.szkingdom.module.warnNotice;

import com.szkingdom.module.warnNotice.controller.HuaqingNoticeController;
import com.szkingdom.module.warnNotice.dto.HuaqingNoticeDto;
import com.szkingdom.module.warnNotice.model.NoticeForm;
import com.szkingdom.module.warnNotice.model.WarnNotice;
import com.szkingdom.module.warnNotice.service.impl.WarnNoticeFlow;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

/** 开放给华清的推送接口：不带任何身份信息即可调用，错误按固定格式返回。 */
class WarnNoticeHuaqingApiTest {

    private static final String BODY = "{\"title\":\"标题\",\"noticeType\":\"威胁情报\",\"content\":\"正文\"}";

    private final WarnNoticeFlow flow = mock(WarnNoticeFlow.class);
    private final MockMvc mvc = MockMvcBuilders.standaloneSetup(new HuaqingNoticeController(flow)).build();

    @Test
    void 直接调用即存为草稿并返回编号_重复推送各生成一条() throws Exception {
        WarnNotice first = new WarnNotice(), second = new WarnNotice();
        first.setNoticeNo("YJTB-1");
        second.setNoticeNo("YJTB-2");
        when(flow.receiveHuaqing(any())).thenReturn(first, second);

        assertReply(200, "\"noticeNo\":\"YJTB-1\"", BODY);
        assertReply(200, "\"noticeNo\":\"YJTB-2\"", BODY);
        ArgumentCaptor<HuaqingNoticeDto> dto = ArgumentCaptor.forClass(HuaqingNoticeDto.class);
        verify(flow, times(2)).receiveHuaqing(dto.capture());
        assertEquals("标题", dto.getValue().getTitle());
        assertEquals("威胁情报", dto.getValue().getNoticeType());
        assertEquals("正文", dto.getValue().getContent());
    }

    @Test
    void 报文或内容不对返回400_内部错误返回500且不带细节() throws Exception {
        assertReply(400, "请求体不是有效的 JSON", "{");
        assertReply(400, "请求体不是有效的 JSON", "");
        when(flow.receiveHuaqing(any())).thenThrow(NoticeForm.error("title 不能为空")).thenThrow(new IllegalStateException("连接串"));
        assertReply(400, "title 不能为空", "{}");
        assertFalse(assertReply(500, "系统内部错误", BODY).contains("连接串"));
    }

    private String assertReply(int status, String part, String body) throws Exception {
        MockHttpServletResponse response = mvc.perform(post("/api/warn-notice/huaqing/push")
            .contentType(MediaType.APPLICATION_JSON).content(body.getBytes(StandardCharsets.UTF_8))).andReturn().getResponse();
        String text = response.getContentAsString(StandardCharsets.UTF_8);
        assertEquals(status, response.getStatus(), text);
        assertTrue(text.contains(part), text);
        return text;
    }
}
