package com.szkingdom.koca.filter;

import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

/**
 * 添加token
 * @author: cpy
 */
@Order(Ordered.HIGHEST_PRECEDENCE)
@Component
public class TokenHeaderFilter implements WebFilter {


    /**
     *  com.szkingdom.koca.auth.security.authentication.jwt.WebfluxVerifyTokenFilter
     *  灵感来源
     * @param exchange
     * @param chain
     * @return
     */
    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        // 只处理GET请求
        if (HttpMethod.GET != request.getMethod()) {
            return chain.filter(exchange);
        }
        // 检查URL参数中是否有token
        String token = request.getQueryParams().getFirst("token");
        if (StringUtils.isEmpty(token)) {
            return chain.filter(exchange);
        }
        if(! token.startsWith("Bearer ")){
            token = "Bearer " + token;
        }
        ServerHttpRequest newRequest =  request.mutate().header(HttpHeaders.AUTHORIZATION, token).build();
        exchange.mutate().request(newRequest);
        return chain.filter(exchange);
    }
}
