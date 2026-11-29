package com.temnafesta.infrastructure.config;

import com.fasterxml.jackson.annotation.JsonTypeInfo;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.jsontype.BasicPolymorphicTypeValidator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;

import java.time.Duration;

@Configuration
@EnableCaching
public class CacheConfig {

    @Bean
    @SuppressWarnings("deprecation")
    public RedisCacheConfiguration redisCacheConfiguration(
            ObjectMapper objectMapper,
            @Value("${app.cache.ttl-seconds:300}") long ttlSeconds,
            @Value("${app.cache.namespace:tnf:local}") String namespace
    ) {

        if (ttlSeconds <= 0 || namespace == null || namespace.isBlank()) {
            throw new IllegalArgumentException("Configure TTL positivo e namespace não vazio para o cache");
        }

        var tiposPermitidos = BasicPolymorphicTypeValidator.builder()
                .allowIfSubType("com.temnafesta.application.dto.")
                .allowIfSubType("com.temnafesta.presentation.dto.")
                .allowIfSubType("java.util.")
                .allowIfSubType("java.math.")
                .allowIfSubType("java.time.")
                .allowIfSubType(Long.class)
                .allowIfSubType(Integer.class)
                .allowIfSubType(Double.class)
                .build();

        var cacheMapper = objectMapper.copy();
        cacheMapper.activateDefaultTyping(
                tiposPermitidos,
                ObjectMapper.DefaultTyping.EVERYTHING,
                JsonTypeInfo.As.WRAPPER_ARRAY
        );

        var serializador = GenericJackson2JsonRedisSerializer.builder()
                .objectMapper(cacheMapper)
                .defaultTyping(false)
                .build();

        return RedisCacheConfiguration.defaultCacheConfig()
                .entryTtl(Duration.ofSeconds(ttlSeconds))
                .disableCachingNullValues()
                .computePrefixWith(cache -> namespace.trim() + ":" + cache + "::")
                .serializeValuesWith(
                        RedisSerializationContext
                                .SerializationPair
                                .fromSerializer(serializador)
                );
    }
}
