package com.sachet.expiration_listener.config;

import com.sachet.OrderDto;
import com.sachet.expiration_listener.model.OrderExpireModel;
import com.sachet.expiration_listener.model.Orders;
import com.sachet.expiration_listener.service.SessionExpiredEventListener;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory;
import org.springframework.data.redis.core.RedisKeyExpiredEvent;
import org.springframework.data.redis.core.RedisKeyValueAdapter;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.listener.PatternTopic;
import org.springframework.data.redis.listener.RedisMessageListenerContainer;
import org.springframework.data.redis.repository.configuration.EnableRedisRepositories;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Configuration
@EnableRedisRepositories(enableKeyspaceEvents = RedisKeyValueAdapter.EnableKeyspaceEvents.ON_STARTUP)
@Slf4j
public class RedisConfiguration {

    @Bean
    public RedisTemplate<Long, Orders> getRedisTemplate(@Autowired RedisConnectionFactory redisConnectionFactory) {
        RedisTemplate<Long, Orders> redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(redisConnectionFactory);

        return redisTemplate;
    }

    @Bean
    public RedisTemplate<Long, OrderExpireModel> getRedisTemplateExpiration(@Autowired RedisConnectionFactory redisConnectionFactory) {
        RedisTemplate<Long, OrderExpireModel> redisTemplate = new RedisTemplate<>();
        redisTemplate.setConnectionFactory(redisConnectionFactory);

        return redisTemplate;
    }

//    @Bean
//    public RedisMessageListenerContainer redisMessageListenerContainer(
//            RedisConnectionFactory connectionFactory,
//            SessionExpiredEventListener taskTimeoutListener) {
//        RedisMessageListenerContainer listenerContainer = new RedisMessageListenerContainer();
//        listenerContainer.setConnectionFactory(connectionFactory);
//        listenerContainer.addMessageListener(maxWaitTimeExpiryListener,
//                new PatternTopic("__key*__:task_with_max_wait_time__*"));
//        listenerContainer.setErrorHandler(
//                e -> log.error("Error in redisMessageListenerContainer", e));
//        return listenerContainer;
//    }

}
