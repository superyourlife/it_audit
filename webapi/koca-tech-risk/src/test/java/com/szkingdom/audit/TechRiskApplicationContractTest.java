/*
 * <p>文件名称: TechRiskApplicationContractTest.java</p>
 * <p>项目描述: KOCA 金证云原生平台</p>
 * <p>公司名称: 深圳市金证科技股份有限公司</p>
 * <p>版权所有: (C) 2019-2020</p>
 */

package com.szkingdom.audit;

import org.junit.jupiter.api.Test;
import org.mybatis.spring.annotation.MapperScan;
import org.springframework.beans.factory.config.YamlPropertiesFactoryBean;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * 科技风险服务启动契约测试。
 */
class TechRiskApplicationContractTest {

    /**
     * 验证独立服务只扫描科技风险模块的 MyBatis DAO。
     */
    @Test
    void applicationUsesDedicatedMapperScan() {
        // 读取启动类的真实 Mapper 扫描声明，防止新服务意外扫描原审计服务的全部 DAO。
        MapperScan mapperScan = TechRiskApplication.class.getAnnotation(MapperScan.class);
        assertNotNull(mapperScan);
        assertArrayEquals(new String[]{"com.szkingdom.audit.module.techrisk.dao"}, mapperScan.value());
    }

    /**
     * 验证 Bootstrap 配置使用科技风险服务的独立服务名。
     *
     * @throws IOException 读取类路径配置失败时抛出
     */
    @Test
    void bootstrapUsesDedicatedServiceName() throws IOException {
        // 加载实际 Bootstrap 配置，确保服务注册和配置中心隔离使用约定名称。
        YamlPropertiesFactoryBean yaml = new YamlPropertiesFactoryBean();
        yaml.setResources(new ClassPathResource("bootstrap.yml"));
        Properties properties = yaml.getObject();
        assertNotNull(properties);
        assertEquals("koca-tech-risk", properties.getProperty("spring.application.name"));
    }
}
