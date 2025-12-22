package com.stud.config;

import com.stud.model.Student;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.connection.ReactiveRedisConnectionFactory;
import org.springframework.data.redis.connection.RedisStandaloneConfiguration;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.ReactiveHashOperations;
import org.springframework.data.redis.core.ReactiveRedisOperations;
import org.springframework.data.redis.core.ReactiveRedisTemplate;
import org.springframework.data.redis.serializer.*;

import java.time.Duration;

@Configuration
public class RedisConfig {

    @Value("${spring.cache.host}")
    private String redisHost;

    @Value("${spring.cache.port}")
    private int redisPort;

    @Bean
    public LettuceConnectionFactory lettuceConnectionFactory() {
        RedisStandaloneConfiguration config = new RedisStandaloneConfiguration();
        config.setHostName(redisHost);
        config.setPort(redisPort);
        return new LettuceConnectionFactory(config);
    }

    @Bean
    public ReactiveRedisTemplate<String, Student> redisStudentOperations(
            LettuceConnectionFactory connectionFactory) {

        // Key serializer
        StringRedisSerializer keySerializer = new StringRedisSerializer();
        // Create the new non-deprecated JSON serializer

        // NEW JSON serializer (non-deprecated) — THIS replaces GenericJackson2JsonRedisSerializer
        JacksonJsonRedisSerializer<Student> studentSerializer =
                new JacksonJsonRedisSerializer<>(Student.class);

        RedisSerializationContext.SerializationPair<Student> valuePair =
                RedisSerializationContext.SerializationPair.fromSerializer(studentSerializer);


        RedisSerializationContext.SerializationPair<String> keyPair =
                RedisSerializationContext.SerializationPair.fromSerializer(keySerializer);

        RedisSerializationContext<String, Student> context =
                RedisSerializationContext.<String, Student>newSerializationContext(keyPair)
                        .value(valuePair)           // non-deprecated JSON serializer
                        .hashKey(keyPair)
                        .hashValue(valuePair)       // also JSON
                        .build();

        return new ReactiveRedisTemplate<>(connectionFactory, context);
    }

    @Bean
    public ReactiveHashOperations<String, String, Student> studentHashOps(
            ReactiveRedisTemplate<String, Student> template) {
        return template.opsForHash();
    }
}
