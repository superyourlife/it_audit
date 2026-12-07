package com.szkingdom.module.fileSync.config;

import com.szkingdom.module.fileSync.interceptor.SmartLoadBalancerInterceptor;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.cloud.client.loadbalancer.LoadBalancerInterceptor;
import org.springframework.cloud.client.loadbalancer.LoadBalancerRequestFactory;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.web.client.RestTemplate;

import java.util.ArrayList;
import java.util.List;

/**
 * RestTemplate配置
 * 配置自定义负载均衡拦截器
 */
@Configuration
public class RestTemplateConfig {

    @Bean
    public RestTemplate restTemplate(LoadBalancerClient loadBalancerClient, LoadBalancerRequestFactory requestFactory) {
        RestTemplate restTemplate = new RestTemplate();

        // 创建自定义拦截器
        SmartLoadBalancerInterceptor interceptor = new SmartLoadBalancerInterceptor(loadBalancerClient, requestFactory);

        // 替换默认的LoadBalancerInterceptor
        List<ClientHttpRequestInterceptor> interceptors = new ArrayList<>(restTemplate.getInterceptors());
        // 移除原来的LoadBalancerInterceptor（如果存在）
        interceptors.removeIf(i -> i instanceof LoadBalancerInterceptor);
        // 添加我们的自定义拦截器
        interceptors.add(interceptor);

        restTemplate.setInterceptors(interceptors);

        return restTemplate;
    }
}