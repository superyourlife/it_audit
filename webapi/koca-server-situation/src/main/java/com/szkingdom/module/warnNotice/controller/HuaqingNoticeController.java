package com.szkingdom.module.warnNotice.controller;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONException;
import com.szkingdom.koca.core.exception.BizException;
import com.szkingdom.module.sync.remote.SyncSigner;
import com.szkingdom.module.warnNotice.dto.HuaqingNoticeDto;
import com.szkingdom.module.warnNotice.model.WarnNotice;
import com.szkingdom.module.warnNotice.service.impl.WarnNoticeFlow;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 华清推送预警信息，保存为中证技术的草稿。
 *
 * <p>只在配置了 warn-notice.huaqing.sign-key 的环境（证联网）开放。不用登录态，靠签名识别调用方；
 * 签名算法和双网同步接口相同，接口名固定为 warn-notice。直接读写原始报文，保证验签的是原始字节。</p>
 */
@Slf4j
@Controller
@ConditionalOnExpression("'${warn-notice.huaqing.sign-key:}' != ''")
public class HuaqingNoticeController {

    static final String ACTION = "warn-notice";
    private static final int MAX_BODY = 5 * 1024 * 1024;

    private final WarnNoticeFlow flow;
    private final SyncSigner signer;

    public HuaqingNoticeController(WarnNoticeFlow flow, @Value("${warn-notice.huaqing.sign-key}") String signKey,
                                   @Value("${warn-notice.huaqing.max-skew-seconds:300}") int maxSkewSeconds) {
        if (signKey.trim().length() < 16) throw new IllegalStateException("warn-notice.huaqing.sign-key 少于 16 个字符");
        this.flow = flow;
        this.signer = new SyncSigner(signKey, maxSkewSeconds);
    }

    @PostMapping("${warn-notice.huaqing.path:/internal/huaqing/warn-notice}")
    public void receive(HttpServletRequest request, HttpServletResponse response) throws IOException {
        try {
            byte[] body = request.getInputStream().readNBytes(MAX_BODY + 1);
            if (body.length > MAX_BODY) throw new IllegalArgumentException("请求体超过 5MB");
            signer.verify(ACTION, request.getHeader(SyncSigner.HEADER_TIMESTAMP), request.getHeader(SyncSigner.HEADER_NONCE),
                request.getHeader(SyncSigner.HEADER_SIGNATURE), body);
            WarnNotice n = flow.receiveHuaqing(JSON.parseObject(new String(body, StandardCharsets.UTF_8), HuaqingNoticeDto.class));
            write(response, 200, "0", "成功", n.getNoticeNo());
        } catch (SecurityException e) {
            log.warn("拒绝华清推送请求，来源 {}：{}", request.getRemoteAddr(), e.getMessage());
            write(response, 403, "403", e.getMessage(), null);
        } catch (JSONException e) {
            write(response, 400, "400", "请求体不是有效的 JSON", null);
        } catch (IllegalArgumentException | BizException e) {
            write(response, 400, "400", e.getMessage(), null);
        } catch (RuntimeException e) {
            log.error("处理华清推送失败", e);
            write(response, 500, "500", "系统内部错误", null);
        }
    }

    private static void write(HttpServletResponse response, int status, String code, String message, String noticeNo) throws IOException {
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("code", code);
        result.put("message", message);
        if (noticeNo != null) result.put("noticeNo", noticeNo);
        byte[] bytes = JSON.toJSONBytes(result);
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.setContentLength(bytes.length);
        response.getOutputStream().write(bytes);
        response.flushBuffer();
    }
}
