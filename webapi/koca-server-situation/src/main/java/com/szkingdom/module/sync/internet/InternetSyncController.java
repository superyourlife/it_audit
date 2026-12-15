package com.szkingdom.module.sync.internet;

import com.szkingdom.module.sync.config.SyncProperties;
import com.szkingdom.module.sync.remote.SyncSigner;
import com.szkingdom.module.sync.support.SyncConditions;
import com.szkingdom.module.sync.support.SyncJson;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.InetAddress;
import java.util.Map;

/**
 * 互联网同步接口入口，只在 sync.enabled=true 且 sync.role=internet 时注册。
 *
 * <p>直接读写原始请求体和响应体，不经过框架的统一返回包装和请求体处理，保证签名校验的是原始字节。
 * 先校验来源 IP（配置了白名单时），再校验签名，最后分发到 {@link InternetSyncService}。</p>
 */
@Controller
@ConditionalOnExpression(SyncConditions.INTERNET)
public class InternetSyncController {

    private static final Logger log = LoggerFactory.getLogger(InternetSyncController.class);

    private final InternetSyncService service;
    private final SyncSigner signer;
    private final SyncProperties props;

    public InternetSyncController(InternetSyncService service, SyncSigner signer, SyncProperties props) {
        this.service = service;
        this.signer = signer;
        this.props = props;
    }

    @PostMapping("${sync.path-prefix:/internal/sync}/{action}")
    public void handle(@PathVariable("action") String action, HttpServletRequest request, HttpServletResponse response)
        throws IOException {
        String ip = clientIp(request);
        try {
            if (!ipAllowed(ip)) {
                throw new SecurityException("来源地址不在白名单");
            }
            byte[] body = readBody(request, maxBodyBytes());
            signer.verify(action, request.getHeader(SyncSigner.HEADER_TIMESTAMP), request.getHeader(SyncSigner.HEADER_NONCE),
                request.getHeader(SyncSigner.HEADER_SIGNATURE), body);
            Object result = service.handle(action, body);
            write(response, 200, SyncJson.write(result));
        } catch (SecurityException e) {
            log.warn("[sync] 拒绝同步请求 {}，来源 {}：{}", action, ip, e.getMessage());
            write(response, 403, SyncJson.write(Map.of("error", e.getMessage())));
        } catch (IllegalArgumentException e) {
            log.warn("[sync] 同步请求 {} 参数错误：{}", action, e.getMessage());
            write(response, 400, SyncJson.write(Map.of("error", String.valueOf(e.getMessage()))));
        } catch (RuntimeException e) {
            log.error("[sync] 处理同步请求 {} 失败", action, e);
            write(response, 500, SyncJson.write(Map.of("error", String.valueOf(e.getMessage()))));
        }
    }

    private long maxBodyBytes() {
        // 一页数据或一个附件分片（Base64 后约 4/3），留出余量
        return Math.max(props.getPageMaxBytes(), props.getFile().getChunkSize()) * 2L + 1024 * 1024;
    }

    private static byte[] readBody(HttpServletRequest request, long max) throws IOException {
        try (InputStream in = request.getInputStream()) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[64 * 1024];
            long total = 0;
            int n;
            while ((n = in.read(buf)) > 0) {
                total += n;
                if (total > max) {
                    throw new IllegalArgumentException("请求体过大");
                }
                out.write(buf, 0, n);
            }
            return out.toByteArray();
        }
    }

    private static void write(HttpServletResponse response, int status, byte[] body) throws IOException {
        response.setStatus(status);
        response.setContentType("application/json;charset=UTF-8");
        response.setContentLength(body.length);
        response.getOutputStream().write(body);
        response.flushBuffer();
    }

    private String clientIp(HttpServletRequest request) {
        if (props.isUseForwardedFor()) {
            String xff = request.getHeader("X-Forwarded-For");
            if (xff != null && !xff.isBlank()) {
                return xff.split(",")[0].trim();
            }
        }
        return request.getRemoteAddr();
    }

    boolean ipAllowed(String ip) {
        if (props.getAllowedIps().isEmpty()) {
            return true;
        }
        for (String rule : props.getAllowedIps()) {
            if (rule != null && matches(rule.trim(), ip)) {
                return true;
            }
        }
        return false;
    }

    /** 支持单个地址和 IPv4 网段（如 10.1.2.0/24）。 */
    static boolean matches(String rule, String ip) {
        if (rule.isEmpty() || ip == null) {
            return false;
        }
        int slash = rule.indexOf('/');
        if (slash < 0) {
            return rule.equals(ip);
        }
        try {
            byte[] net = InetAddress.getByName(rule.substring(0, slash)).getAddress();
            byte[] addr = InetAddress.getByName(ip).getAddress();
            int bits = Integer.parseInt(rule.substring(slash + 1));
            if (net.length != addr.length) {
                return false;
            }
            for (int i = 0; i < net.length && bits > 0; i++, bits -= 8) {
                int mask = bits >= 8 ? 0xFF : (0xFF << (8 - bits)) & 0xFF;
                if ((net[i] & mask) != (addr[i] & mask)) {
                    return false;
                }
            }
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
