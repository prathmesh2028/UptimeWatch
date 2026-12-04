package com.uptimewatch.config;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceClientConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.StringRedisSerializer;

@Configuration
public class RedisConfig {

    private final RedisProperties redisProperties;

    public RedisConfig(RedisProperties redisProperties) {
        this.redisProperties = redisProperties;
    }

    @Bean
    public RedisConnectionFactory redisConnectionFactory() {
        String redisUrl = redisProperties.getUrl();

        if (redisUrl == null || redisUrl.isBlank()) {
            throw new IllegalStateException("REDIS_URL environment variable must be set");
        }

        boolean useTls = redisUrl.startsWith("rediss://");
        String cleanUrl = useTls ? redisUrl.replace("rediss://", "redis://") : redisUrl;

        String[] parts = cleanUrl.replace("redis://", "").split("@");
        String hostPort;
        String password = null;

        if (parts.length == 2) {
            String[] credentials = parts[0].split(":");
            password = credentials.length == 2 ? credentials[1] : credentials[0];
            hostPort = parts[1];
        } else {
            hostPort = parts[0];
        }

        String[] hostPortParts = hostPort.split(":");
        String host = hostPortParts[0];
        int port = hostPortParts.length > 1 ? Integer.parseInt(hostPortParts[1]) : 6379;

        RedisStandaloneConfiguration config = new RedisStandaloneConfiguration(host, port);
        if (password != null) {
            config.setPassword(password);
        }

        LettuceClientConfiguration clientConfig;
        if (useTls) {
            clientConfig = LettuceClientConfiguration.builder()
                    .useSsl()
                    .disablePeerVerification()
                    .build();
        } else {
            clientConfig = LettuceClientConfiguration.builder()
                    .build();
        }

        return new LettuceConnectionFactory(config, clientConfig);
    }

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        template.setKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer(objectMapper()));
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setHashValueSerializer(new GenericJackson2JsonRedisSerializer(objectMapper()));
        template.afterPropertiesSet();
        return template;
    }

    @Bean
    public ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        return mapper;
    }
}
