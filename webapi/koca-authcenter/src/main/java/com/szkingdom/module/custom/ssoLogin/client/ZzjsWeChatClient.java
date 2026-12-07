package com.szkingdom.module.custom.ssoLogin.client;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.szkingdom.module.custom.ssoLogin.config.ZzjsWeChatSsoLoginProperties;
import com.szkingdom.module.custom.ssoLogin.exception.ZzjsHttpSsoErrorCode;
import com.szkingdom.module.custom.ssoLogin.exception.ZzjsHttpSsoLoginException;
import com.szkingdom.module.custom.ssoLogin.model.ZzjsWeChatAccessTokenResponse;
import com.szkingdom.module.custom.ssoLogin.model.ZzjsWeChatUserDetailResponse;
import com.szkingdom.module.custom.ssoLogin.model.ZzjsWeChatUserInfoResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.concurrent.TimeUnit;

/**
 * 中证技术企业微信 H5 HTTP 客户端。
 *
 * <p>该类只负责企业微信接口调用和 access_token 缓存，不负责本地用户查询、
 * 用户状态校验或系统 Token 生成。</p>
 *
 * <p>企业微信 H5 登录需要先使用 CorpId 和 CorpSecret 获取 access_token，
 * 再使用 access_token 和前端传入的 OAuth code 获取企业成员 UserId。access_token
 * 只保存在 Redis 中，不返回给前端。</p>
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class ZzjsWeChatClient {

    /** Redis 中企业微信 access_token 的固定缓存键。 */
    private static final String ACCESS_TOKEN_CACHE_KEY = "system:zzjs:access_token";

    /** 建立到企业微信服务的连接超时时间。 */
    private static final Duration CONNECT_TIMEOUT = Duration.ofSeconds(10);

    /** 企业微信接口单次请求超时时间。 */
    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(10);

    /**
     * 可复用的 JDK 17 HTTP 客户端。
     */
    private static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .connectTimeout(CONNECT_TIMEOUT)
            .version(HttpClient.Version.HTTP_1_1)
            .build();

    /** Jackson JSON 转换器。 */
    private final ObjectMapper objectMapper;

    /** 企业微信登录配置。 */
    private final ZzjsWeChatSsoLoginProperties properties;

    /** 用于缓存企业微信 access_token 的 Redis 模板。 */
    private final StringRedisTemplate stringRedisTemplate;

    /**
     * 根据企业微信 H5 code 获取企业成员信息。
     *
     * @param code 前端从企业微信 H5 OAuth 回调地址获取的临时 code
     * @return 企业微信用户信息，包含 UserId
     * @throws ZzjsHttpSsoLoginException code 无效、接口请求失败、接口返回错误或
     *                                   JSON 格式错误时抛出
     */
    public ZzjsWeChatUserInfoResponse getUserInfo(String code) {
        String accessToken = getAccessToken();
        String requestUrl = buildUserInfoUrl(accessToken, code);
        ZzjsWeChatUserInfoResponse response = execute(
                requestUrl,
                ZzjsWeChatUserInfoResponse.class,
                "中证技术企业微信 H5 获取用户信息");

        if (response == null) {
            log.warn("中证技术企业微信 H5 获取用户信息返回对象为空");
            throw new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.WE_CHAT_TOKEN_CHECK_FAILED,
                    "中证技术企业微信 H5 用户信息为空");
        }
        if (hasError(response.getErrcode())) {
            log.warn("中证技术企业微信 H5 code 校验失败，errcode={}, errmsg={}",
                    response.getErrcode(), response.getErrmsg());
            throw new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.WE_CHAT_TOKEN_CHECK_FAILED,
                    "中证技术企业微信 H5 code 校验失败");
        }
        if (StringUtils.isBlank(response.getUserId())) {
            log.warn("中证技术企业微信 H5 用户信息中 UserId 为空");
            throw new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.WE_CHAT_TOKEN_CHECK_FAILED,
                    "中证技术企业微信 H5 用户信息为空");
        }
        return response;
    }

    /**
     * 根据成员 UserId 获取企业微信成员详情和激活状态。
     *
     * @param userId 企业微信成员 UserId
     * @return 企业微信成员详情
     * @throws ZzjsHttpSsoLoginException 配置缺失、接口请求失败或成员信息为空时抛出
     */
    public ZzjsWeChatUserDetailResponse getUserDetail(String userId) {
        String accessToken = getAccessToken();
        String requestUrl = buildUserDetailUrl(accessToken, userId);
        ZzjsWeChatUserDetailResponse response = execute(
                requestUrl,
                ZzjsWeChatUserDetailResponse.class,
                "中证技术企业微信获取成员详情",
                ZzjsHttpSsoErrorCode.WE_CHAT_USER_DETAIL_FAILED);

        if (response == null) {
            log.warn("中证技术企业微信获取成员详情返回对象为空");
            throw new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.WE_CHAT_USER_DETAIL_FAILED,
                    "中证技术企业微信成员详情为空");
        }
        if (hasError(response.getErrcode())) {
            log.warn("中证技术企业微信获取成员详情失败，errcode={}, errmsg={}",
                    response.getErrcode(), response.getErrmsg());
            throw new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.WE_CHAT_USER_DETAIL_FAILED,
                    "中证技术企业微信成员详情获取失败");
        }
        if (StringUtils.isBlank(response.getUserId())) {
            log.warn("中证技术企业微信成员详情中 UserId 为空");
            throw new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.WE_CHAT_USER_DETAIL_FAILED,
                    "中证技术企业微信成员详情中 UserId 为空");
        }
        return response;
    }

    /**
     * 获取企业微信 access_token。
     *
     * <p>优先读取 Redis 缓存。缓存不存在时调用企业微信接口，并按照接口返回
     * 的 expires_in 缩短 300 秒后写入缓存，避免使用临近过期的 access_token。</p>
     *
     * @return 可用于调用企业微信用户信息接口的 access_token
     * @throws ZzjsHttpSsoLoginException 企业微信配置缺失、接口请求失败、接口返回错误
     *                                   或 access_token 为空时抛出
     */
    private String getAccessToken() {
        String cachedAccessToken = stringRedisTemplate.opsForValue()
                .get(ACCESS_TOKEN_CACHE_KEY);
        if (StringUtils.isNotBlank(cachedAccessToken)) {
            return cachedAccessToken;
        }

        validateAccessTokenConfig();
        String requestUrl = properties.getAccessTokenUrl()
                + "?corpid=" + encode(properties.getCorpId())
                + "&corpsecret=" + encode(properties.getCorpSecret());
        ZzjsWeChatAccessTokenResponse response = execute(
                requestUrl,
                ZzjsWeChatAccessTokenResponse.class,
                "中证技术企业微信获取 access_token");

        if (response == null) {
            log.warn("中证技术企业微信获取 access_token 返回对象为空");
            throw new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.WE_CHAT_TOKEN_CHECK_FAILED,
                    "中证技术企业微信 access_token 返回为空");
        }
        if (hasError(response.getErrcode())) {
            log.warn("中证技术企业微信获取 access_token 失败，errcode={}, errmsg={}",
                    response.getErrcode(), response.getErrmsg());
            throw new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.WE_CHAT_TOKEN_CHECK_FAILED,
                    "中证技术企业微信获取 access_token 失败");
        }
        if (StringUtils.isBlank(response.getAccessToken())) {
            log.warn("中证技术企业微信获取 access_token 成功，但返回 access_token 为空");
            throw new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.WE_CHAT_TOKEN_CHECK_FAILED,
                    "中证技术企业微信 access_token 为空");
        }

        cacheAccessToken(response);
        return response.getAccessToken();
    }

    /**
     * 调用企业微信用户信息接口前检查配置和 code。
     */
    private String buildUserInfoUrl(String accessToken, String code) {
        if (StringUtils.isBlank(code)) {
            throw new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.INVALID_PARAMETER,
                    "中证技术企业微信 H5 code 不能为空");
        }
        if (StringUtils.isBlank(properties.getUserInformationUrl())) {
            throw new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.INVALID_PARAMETER,
                    "未配置中证技术企业微信用户信息地址");
        }
        return properties.getUserInformationUrl()
                + "?access_token=" + encode(accessToken)
                + "&code=" + encode(code);
    }

    /**
     * 构建企业微信成员详情请求地址。
     */
    private String buildUserDetailUrl(String accessToken, String userId) {
        if (StringUtils.isBlank(userId)) {
            throw new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.INVALID_PARAMETER,
                    "中证技术企业微信 UserId 不能为空");
        }
        String detailUrl = resolveUserDetailUrl();
        return detailUrl
                + "?access_token=" + encode(accessToken)
                + "&userid=" + encode(userId);
    }

    /**
     * 解析成员详情地址。未单独配置时，兼容地从 getuserinfo 地址推导 user/get。
     */
    private String resolveUserDetailUrl() {
        if (StringUtils.isNotBlank(properties.getUserDetailUrl())) {
            return properties.getUserDetailUrl();
        }
        String userInformationUrl = properties.getUserInformationUrl();
        if (StringUtils.isNotBlank(userInformationUrl)
                && userInformationUrl.endsWith("/cgi-bin/user/getuserinfo")) {
            return userInformationUrl.substring(
                    0,
                    userInformationUrl.length() - "/cgi-bin/user/getuserinfo".length())
                    + "/cgi-bin/user/get";
        }
        throw new ZzjsHttpSsoLoginException(
                ZzjsHttpSsoErrorCode.INVALID_PARAMETER,
                "未配置中证技术企业微信成员详情地址");
    }

    /**
     * 校验获取 access_token 所需的企业微信配置。
     */
    private void validateAccessTokenConfig() {
        if (StringUtils.isBlank(properties.getCorpId())
                || StringUtils.isBlank(properties.getCorpSecret())
                || StringUtils.isBlank(properties.getAccessTokenUrl())) {
            throw new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.INVALID_PARAMETER,
                    "中证技术企业微信 access_token 配置不完整");
        }
    }

    /**
     * 将 access_token 写入 Redis。
     */
    private void cacheAccessToken(ZzjsWeChatAccessTokenResponse response) {
        long expiresIn = response.getExpiresIn() == null
                ? 0L
                : response.getExpiresIn();
        long cacheSeconds = expiresIn > 300 ? expiresIn - 300 : expiresIn;
        if (cacheSeconds > 0) {
            stringRedisTemplate.opsForValue().set(
                    ACCESS_TOKEN_CACHE_KEY,
                    response.getAccessToken(),
                    cacheSeconds,
                    TimeUnit.SECONDS);
        }
    }

    /**
     * 发起 GET 请求并将 JSON 响应转换为指定 Java 对象。
     */
    private <T> T execute(String requestUrl, Class<T> responseType, String operation) {
        return execute(requestUrl, responseType, operation, ZzjsHttpSsoErrorCode.WE_CHAT_TOKEN_CHECK_FAILED);
    }

    private <T> T execute(
            String requestUrl,
            Class<T> responseType,
            String operation,
            ZzjsHttpSsoErrorCode failureCode) {
        HttpRequest request;
        try {
            request = HttpRequest.newBuilder()
                    .uri(URI.create(requestUrl))
                    .timeout(REQUEST_TIMEOUT)
                    .header("Accept", "application/json")
                    .GET()
                    .build();
        } catch (IllegalArgumentException e) {
            log.warn("{}请求地址非法", operation, e);
            throw new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.INVALID_PARAMETER,
                    operation + "请求地址非法");
        }

        HttpResponse<String> response;
        try {
            log.info("{}开始", operation);
            response = HTTP_CLIENT.send(
                    request,
                    HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
            log.info("{}请求完成", operation);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            log.warn("{}线程被中断", operation, e);
            throw new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.CAS_CONNECT_ERROR,
                    operation + "请求被中断");
        } catch (Exception e) {
            log.warn("{}请求失败", operation, e);
            throw new ZzjsHttpSsoLoginException(
                    ZzjsHttpSsoErrorCode.CAS_CONNECT_ERROR,
                    operation + "请求失败");
        }

        if (response.statusCode() < 200
                || response.statusCode() >= 300
                || StringUtils.isBlank(response.body())) {
            log.warn("{}返回异常，HTTP状态码={}", operation, response.statusCode());
            throw new ZzjsHttpSsoLoginException(
                    failureCode,
                    operation + "返回内容为空或 HTTP 状态异常");
        }

        try {
            return objectMapper.readValue(response.body(), responseType);
        } catch (Exception e) {
            log.warn("{}返回 JSON 转换为 Java 对象失败", operation, e);
            throw new ZzjsHttpSsoLoginException(
                    failureCode,
                    operation + "返回内容格式错误");
        }
    }

    private boolean hasError(Integer errorCode) {
        return errorCode != null && errorCode != 0;
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
