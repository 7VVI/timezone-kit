package com.tzkit.config;

import com.fasterxml.jackson.databind.Module;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.module.SimpleModule;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.tzkit.context.TimeZoneContextHolder;
import com.tzkit.serializer.*;
import org.springframework.boot.autoconfigure.AutoConfiguration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer;
import org.springframework.boot.autoconfigure.jackson.JacksonAutoConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;

import java.util.TimeZone;

/**
 * Jackson 时区序列化配置
 * 使用最低优先级，确保项目自身的 Jackson 配置可以覆盖 starter 的默认配置
 */
@AutoConfiguration(after = JacksonAutoConfiguration.class)
public class JacksonTimeZoneConfig {

    /**
     * Customizer 优先级最低，项目配置可覆盖
     * 主要设置服务器时区和禁用时间戳格式
     */
    @Bean
    @Order(Ordered.LOWEST_PRECEDENCE)
    public Jackson2ObjectMapperBuilderCustomizer tzkitJacksonCustomizer() {
        return builder -> {
            // 设置默认时区为服务器时区（从配置中获取）
            builder.timeZone(TimeZoneContextHolder.getServerTimeZone());

            // 禁用将日期写为时间戳格式
            builder.featuresToDisable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        };
    }

    /**
     * 以 Bean 形式暴露 Module，Boot 会自动注册到所有 ObjectMapper
     * 使用 @ConditionalOnMissingBean，项目可自定义 Module 覆盖
     */
    @Bean
    @ConditionalOnMissingBean
    public Module tzkitModule() {
        SimpleModule module = new SimpleModule("TZKitModule");

        // 注册自定义序列化器
        module.addSerializer(java.util.Date.class, new DateSerializer());
        module.addSerializer(java.time.LocalDateTime.class, new LocalDateTimeSerializer());
        module.addSerializer(java.time.Instant.class, new InstantSerializer());
        module.addSerializer(java.time.LocalDate.class, new LocalDateSerializer());

        // 注册自定义反序列化器
        module.addDeserializer(java.util.Date.class, new DateDeserializer());
        module.addDeserializer(java.time.LocalDateTime.class, new LocalDateTimeDeserializer());
        module.addDeserializer(java.time.Instant.class, new InstantDeserializer());
        module.addDeserializer(java.time.LocalDate.class, new LocalDateDeserializer());

        return module;
    }

    /**
     * JavaTimeModule 支持类，项目可覆盖
     */
    @Bean
    @ConditionalOnMissingBean
    public Module javaTimeModule() {
        return new JavaTimeModule();
    }
}
