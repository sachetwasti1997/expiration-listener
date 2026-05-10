package com.sachet.expiration_listener.service;

import com.sachet.OrderDto;
import com.sachet.expiration_listener.config.EnvironmentConfiguration;
import com.sachet.expiration_listener.model.OrderExpireModel;
import com.sachet.expiration_listener.model.Orders;
import com.sachet.expiration_listener.model.Status;
import com.sachet.expiration_listener.repo.OrderRepository;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import org.springframework.context.event.EventListener;
import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.data.redis.core.RedisKeyExpiredEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;



@Component
@Slf4j
public class SessionExpiredEventListener {

    private final OrderRepository orderRepository;
    private final KafkaTemplate<String, OrderDto> kafkaTemplate;
    private final EnvironmentConfiguration configuration;

    public SessionExpiredEventListener(OrderRepository orderRepository, KafkaTemplate<String, OrderDto> kafkaTemplate, EnvironmentConfiguration configuration) {
        this.orderRepository = orderRepository;
        this.kafkaTemplate = kafkaTemplate;
        this.configuration = configuration;
    }

    @EventListener
    public void handleRedisKeyExpiredEvent(RedisKeyExpiredEvent<OrderExpireModel> event) {
        long id = Long.parseLong(new String(event.getId(), StandardCharsets.UTF_8));
        log.info("Session with key={} has expired", id);
        Optional<Orders> orders = orderRepository.findById(id);
        if (orders.isEmpty()){
            log.warn("The expired order not found");
            return;
        }
        OrderDto orderDto = OrderDto.newBuilder()
                .setOrderId(orders.get().getOrderId())
                .setCount(orders.get().getCount())
                .setPrice(orders.get().getPrice())
                .setBuyerEmail(orders.get().getUserId())
                .setSellerEmail(orders.get().getSellerEmail())
                .setStatus(Status.ORDER_CANCELLED.name())
                .setProductId(orders.get().getProductId())
                .setExpiresAt(Instant.ofEpochMilli(0L))
                .build();

        kafkaTemplate.send(configuration.getTopics().get("order-expired"), UUID.randomUUID().toString(), orderDto)
                .whenComplete((res, ex) -> {
                    if (ex != null) {
                        log.warn("Error while sending the message");
                    }else {
                        log.info("Successfully send the order-expired event");
                    }
                });
    }
}
