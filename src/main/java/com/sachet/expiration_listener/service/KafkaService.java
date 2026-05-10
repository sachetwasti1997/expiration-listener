package com.sachet.expiration_listener.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.sachet.OrderDto;
import com.sachet.expiration_listener.config.EnvironmentConfiguration;
import com.sachet.expiration_listener.model.OrderExpireModel;
import com.sachet.expiration_listener.model.Orders;
import com.sachet.expiration_listener.repo.OrderExpireRepository;
import com.sachet.expiration_listener.repo.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class KafkaService {

    private static final Logger LOGGER = LoggerFactory.getLogger(KafkaService.class);
    private final EnvironmentConfiguration configuration;
    private final RedisTemplate<Long, Orders> redisTemplate;
    private final OrderRepository orderRepository;
    private final OrderExpireRepository orderExpireRepository;

    public KafkaService(EnvironmentConfiguration configuration, RedisTemplate<Long, Orders> redisTemplate, OrderRepository orderRepository, OrderExpireRepository orderExpireRepository) {
        this.configuration = configuration;
        this.redisTemplate = redisTemplate;
        this.orderRepository = orderRepository;
        this.orderExpireRepository = orderExpireRepository;
    }

    @KafkaListener(topics = "order-created", groupId = "${spring.kafka.consumer.group-id}")
    public void listenOrderCreated(OrderDto data) {
        try {
            LOGGER.info("Received order created event: {}", data);
            Orders orders = new Orders();
            orders.setOrderId(data.getOrderId());
            orders.setStatus(data.getStatus().toString());
            orders.setCount(data.getCount());
            orders.setPrice(data.getPrice());
            orders.setProductId(data.getProductId());
            orders.setSellerEmail(data.getSellerEmail().toString());
            orders.setUserId(data.getBuyerEmail().toString());

            OrderExpireModel orderExpireModel = new OrderExpireModel();
            orderExpireModel.setOrderId(data.getOrderId());
            orderExpireModel.setExpiresAt(data.getExpiresAt().toEpochMilli()/1000);

            orderRepository.save(orders);
            orderExpireRepository.save(orderExpireModel);
//            redisTemplate.opsForValue().set(String.valueOf(orders.getOrderId()), orders);
//            rqueueMessageEnqueuer.enqueueIn("order-expiration-queue-new", orders, data.getExpiresAt().toEpochMilli());
        } catch (Exception e) {
            LOGGER.error("Exception {}", e.getMessage());
        }
    }

}
