package com.szkingdom.koca.filter;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.cloud.gateway.route.Route;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.Set;

import static org.springframework.cloud.gateway.support.ServerWebExchangeUtils.GATEWAY_ORIGINAL_REQUEST_URL_ATTR;
import static org.springframework.cloud.gateway.support.ServerWebExchangeUtils.GATEWAY_REQUEST_URL_ATTR;
import static org.springframework.cloud.gateway.support.ServerWebExchangeUtils.GATEWAY_ROUTE_ATTR;

/**
 * 打印网关路由转发信息，便于本地联调时确认前端请求最终转发到了哪个后端服务。
 */
@Component
public class GatewayRouteLogFilter implements GlobalFilter, Ordered {

    private static final Logger LOG = LoggerFactory.getLogger(GatewayRouteLogFilter.class);
    private static final int ORDER_AFTER_ROUTE_RESOLVE = 10200;

    /**
     * 在路由 URI 计算完成后输出请求方法、原始地址、路由 ID、路由目标和最终转发地址。
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, org.springframework.cloud.gateway.filter.GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        Route route = exchange.getAttribute(GATEWAY_ROUTE_ATTR);
        URI requestUrl = exchange.getAttribute(GATEWAY_REQUEST_URL_ATTR);
        Set<URI> originalUrls = exchange.getAttribute(GATEWAY_ORIGINAL_REQUEST_URL_ATTR);
        LOG.info("网关转发请求：method={}, originalUri={}, requestUri={}, routeId={}, routeUri={}, forwardUri={}",
            request.getMethod(),
            originalUrls,
            request.getURI(),
            route == null ? null : route.getId(),
            route == null ? null : route.getUri(),
            requestUrl);
        return chain.filter(exchange);
    }

    /**
     * 过滤器顺序放在 RouteToRequestUrlFilter 和负载均衡过滤器之后，尽量拿到最终转发 URI。
     */
    @Override
    public int getOrder() {
        return ORDER_AFTER_ROUTE_RESOLVE;
    }
}
