package com.szkingdom.module.fileSync.interceptor;

import com.szkingdom.module.fileSync.util.IpUtils;
import org.springframework.cloud.client.ServiceInstance;
import org.springframework.cloud.client.loadbalancer.LoadBalancerClient;
import org.springframework.cloud.client.loadbalancer.LoadBalancerRequestFactory;
import org.springframework.cloud.client.loadbalancer.LoadBalancerInterceptor;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpResponse;

import java.io.IOException;
import java.net.URI;

/**
 * 自定义负载均衡拦截器
 * 保持旧版本行为：自动区分服务名和IP地址
 * 如果是IP地址则跳过负载均衡直接调用
 */
public class SmartLoadBalancerInterceptor extends LoadBalancerInterceptor {

    public SmartLoadBalancerInterceptor(LoadBalancerClient loadBalancer, LoadBalancerRequestFactory requestFactory) {
        super(loadBalancer, requestFactory);
    }

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution) throws IOException {
        URI originalUri = request.getURI();
        String host = originalUri.getHost();

        // 如果是IP地址，直接调用，跳过负载均衡
        if (IpUtils.isIpAddress(host)) {
            return execution.execute(request, body);
        }

        // 如果是服务名，使用原来的负载均衡逻辑
        return super.intercept(request, body, execution);
    }
}