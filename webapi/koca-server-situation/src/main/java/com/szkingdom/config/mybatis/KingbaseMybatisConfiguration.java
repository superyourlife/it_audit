package com.szkingdom.config.mybatis;

import org.apache.ibatis.type.JdbcType;
import org.apache.ibatis.type.TypeHandlerRegistry;
import org.mybatis.spring.boot.autoconfigure.ConfigurationCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDateTime;

/**
 * Replaces MyBatis' direct JDBC LocalDateTime conversion for Kingbase datetime.
 */
@Configuration
public class KingbaseMybatisConfiguration {

    @Bean
    public ConfigurationCustomizer kingbaseLocalDateTimeCustomizer() {
        return this::registerKingbaseLocalDateTimeHandler;
    }

    private void registerKingbaseLocalDateTimeHandler(org.apache.ibatis.session.Configuration configuration) {
        TypeHandlerRegistry registry = configuration.getTypeHandlerRegistry();
        KingbaseLocalDateTimeTypeHandler handler = new KingbaseLocalDateTimeTypeHandler();
        registry.register(LocalDateTime.class, handler);
        registry.register(LocalDateTime.class, JdbcType.TIMESTAMP, handler);
    }
}
