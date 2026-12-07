package com.szkingdom.audit.config.interceptor;

import com.szkingdom.audit.config.constants.HeaderConstants;
import feign.RequestInterceptor;
import feign.RequestTemplate;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.Arrays;
import java.util.List;

/**
 * Feign Header 透传拦截器
 *
 * 设计原则：
 * 1. 只透传白名单 Header（安全）
 * 2. Web / 非 Web 场景兼容
 * 3. 支持统一扩展
 * @author: Liangbaohua
 * @date: 2026-01-08 10:50
 */
@Component
public class FeignHeaderInterceptor implements RequestInterceptor {

    /**
     * 允许透传的 Header 白名单
     */
    private static final List<String> HEADER_WHITE_LIST = Arrays.asList(
            HeaderConstants.AUTHORIZATION,
            HeaderConstants.TENANT_ID
    );

    @Override
    public void apply(RequestTemplate template) {

        RequestAttributes requestAttributes = RequestContextHolder.getRequestAttributes();

        // 非 Web 场景（定时任务 / MQ / 启动调用）
        if (!(requestAttributes instanceof ServletRequestAttributes)) {
            return;
        }

        HttpServletRequest request =
                ((ServletRequestAttributes) requestAttributes).getRequest();

        for (String headerName : HEADER_WHITE_LIST) {
            String headerValue = request.getHeader(headerName);
            if (headerValue != null && !headerValue.isEmpty()) {
                template.header(headerName, headerValue);
            }
        }
    }
}
