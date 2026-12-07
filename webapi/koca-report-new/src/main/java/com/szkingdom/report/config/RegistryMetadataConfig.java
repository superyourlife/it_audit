package com.szkingdom.report.config;

import com.szkingdom.koca.cloud.provider.ApiListProvider;
import org.springframework.beans.BeansException;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.beans.factory.support.BeanDefinitionRegistry;
import org.springframework.beans.factory.support.BeanDefinitionRegistryPostProcessor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Collections;

/**
 * 注册元数据瘦身配置。
 *
 * 框架（koca-cloud-registry-api-discovery-core）会自动注册 bexApiListProvider，
 * 把本服务所有 bex 接口（apiList）序列化进 Nacos 注册元数据 services_ext。
 * 当接口数量较多时（如授权中心 40+ 个接口），services_ext 会超出 Nacos 单条
 * 元数据 1024 字节的长度限制，导致注册失败、应用启动报错：
 *   ErrCode:400, ErrMsg:Param check invalid:Param 'Metadata' is illegal, ...
 *
 * 此处移除框架自动注册的 bexApiListProvider 与 requestMappingApiListProvider，
 * 使注册元数据不再携带任何接口列表。
 * bex 功能本身不受影响，仅影响注册中心的服务元数据。
 */
@Configuration
public class RegistryMetadataConfig {

    @Bean
    public static BeanDefinitionRegistryPostProcessor removeBexApiListProviderPostProcessor() {
        return new BeanDefinitionRegistryPostProcessor() {
            @Override
            public void postProcessBeanDefinitionRegistry(BeanDefinitionRegistry registry) throws BeansException {
                // 移除框架自动注册的接口列表提供者，避免 services_ext 超长（Nacos 单条元数据 1024 字节限制）
                removeIfPresent(registry, "bexApiListProvider");
                removeIfPresent(registry, "requestMappingApiListProvider");
            }

            private void removeIfPresent(BeanDefinitionRegistry registry, String beanName) {
                if (registry.containsBeanDefinition(beanName)) {
                    registry.removeBeanDefinition(beanName);
                }
            }

            @Override
            public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) throws BeansException {
                // 无需处理
            }
        };
    }

    /**
     * 空的接口列表提供者。
     *
     * 框架的 AbstractDiscoveryLoader 通过 @Autowired(required=true) 注入所有
     * ApiListProvider 类型的 bean，若容器中没有任何实现会启动失败，故提供一个
     * 空实现，保证注册元数据中 apiList 为空。
     */
    @Bean
    public ApiListProvider emptyApiListProvider() {
        return Collections::emptyList;
    }
}
