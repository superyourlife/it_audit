package com.szkingdom.module.custom.ssoLogin.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.szkingdom.module.custom.ssoLogin.config.ZzjsHttpSsoLoginProperties;
import com.szkingdom.module.custom.ssoLogin.exception.ZzjsHttpSsoErrorCode;
import com.szkingdom.module.custom.ssoLogin.exception.ZzjsHttpSsoLoginException;
import com.szkingdom.module.custom.ssoLogin.model.ZzjsHttpCasResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;

/**
 * 中证技术证网 CAS HTTP 客户端。
 *
 * <p>该类只负责与证网 CAS serviceValidate 接口通信，不参与本地用户查询、
 * 用户状态判断或 Token 生成。调用流程为：</p>
 *
 * <ol>
 *     <li>读取 Nacos 配置的完整校验地址；</li>
 *     <li>对前端传入的 ticket 做 URL 编码并追加到地址末尾；</li>
 *     <li>使用 JDK 17 {@link HttpClient} 发起 GET 请求；</li>
 *     <li>检查 HTTP 状态码和响应体；</li>
 *     <li>使用 Jackson 将 JSON 响应转换为 {@code ZzjsHttpCasResponse}。</li>
 * </ol>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ZzjsHttpCasClient {

    /** 建立到证网服务的连接超时时间。 */
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(10);

    /** 单次 CAS ticket 校验请求的超时时间。 */
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(10);

    /**
     * JDK HTTP 客户端实例。
     *
     * <p>HttpClient 本身可复用且线程安全，因此使用单例实例避免每次登录重复创建
     * 网络客户端。</p>
     */
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(CONNECT_TIMEOUT)
            .version(HttpClient.Version.HTTP_1_1)
            .build();

    /** Jackson JSON 转换器，由 Spring Boot 自动配置。 */
    private final ObjectMapper objectMapper;

    /** 中证技术 HTTP SSO 登录配置。 */
    private final ZzjsHttpSsoLoginProperties properties;

    /**
     * 调用证网 CAS serviceValidate 接口校验 ticket。
     *
     * <p>只有 HTTP 状态码为 2xx 且响应体非空时才进行 JSON 转换。网络异常、
     * 非 2xx 响应、空响应和 JSON 结构错误都会转换为本模块的业务异常，避免将
     * JDK 底层异常直接暴露给上层。</p>
     *
     * @param ticket 前端从证网认证回调地址获取的 CAS ticket
     * @return 证网 CAS 返回的 Java 对象
     * @throws ZzjsHttpSsoLoginException ticket 为空、配置缺失、请求失败或响应格式错误时抛出
     */
    public ZzjsHttpCasResponse validateTicket(String ticket) {
        String requestUrl = buildValidateUrl(ticket);
        HttpRequest request = buildRequest(requestUrl);

        HttpResponse<String> response;
        try {
            log.info("中证技术证网 CAS ticket 校验开始");
            response = HTTP_CLIENT.send(
                    request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("中证技术证网 CAS ticket 校验线程被中断", e);
            throw new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.CAS_CONNECT_ERROR,
                    "中证技术证网 CAS 校验请求被中断");
        } catch (Exception e) {
            log.warn("中证技术证网 CAS ticket 校验请求失败", e);
            throw new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.CAS_CONNECT_ERROR,
                    "中证技术证网 CAS 校验请求失败");
        }

        if (response.statusCode() < 200
                || response.statusCode() >= 300
                || StringUtils.isBlank(response.body())) {
            log.warn("中证技术证网 CAS ticket 校验失败，HTTP状态码={}", response.statusCode());
            throw new ZzjsHttpSsoLoginException(ZzjsHttpSsoErrorCode.TICKET_CHECK_FAILED);
        }

        try {
            return objectMapper.readValue(response.body(), ZzjsHttpCasResponse.class);
        } catch (Exception e) {
            log.warn("中证技术证网 CAS 返回 JSON 转换为 Java 对象失败", e);
            throw new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.TICKET_CHECK_FAILED,
                    "证网票据返回内容格式错误");
        }
    }

    /**
     * 生成 ticket 校验请求地址。
     *
     * <p>配置中已经包含协议、域名、端口、路径以及 {@code ticket=} 参数，
     * 因此这里不再重复拼接 CAS 路径或 service 参数，只追加经过 UTF-8 URL 编码的
     * ticket 值。</p>
     *
     * @param ticket 前端传入的 CAS ticket
     * @return 可直接发起 HTTP 请求的完整地址
     */
    private String buildValidateUrl(String ticket) {
        if (StringUtils.isBlank(ticket)) {
            throw new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.INVALID_PARAMETER,
                    "证网 CAS ticket 不能为空");
        }

        String serviceValidateUrl = properties.getServiceValidateUrl();
        if (StringUtils.isBlank(serviceValidateUrl)) {
            throw new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.INVALID_PARAMETER,
                    "未配置中证技术证网 CAS serviceValidate 地址");
        }
        return serviceValidateUrl + URLEncoder.encode(ticket, StandardCharsets.UTF_8);
    }

    /**
     * 创建 CAS GET 请求。
     *
     * @param requestUrl 完整的 CAS serviceValidate 请求地址
     * @return JDK HTTP 请求对象
     * @throws ZzjsHttpSsoLoginException 请求地址不符合 URI 格式时抛出
     */
    private HttpRequest buildRequest(String requestUrl) {
        try {
            return HttpRequest.newBuilder()
                    .uri(URI.create(requestUrl))
                    .timeout(REQUEST_TIMEOUT)
                    .header("Accept", "application/json")
                    .GET()
                    .build();
        } catch (IllegalArgumentException e) {
            log.warn("中证技术证网 CAS 校验地址非法", e);
            throw new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.INVALID_PARAMETER,
                    "中证技术证网 CAS 校验地址非法");
        }
    }
}
