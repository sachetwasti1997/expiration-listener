package com.sachet.expiration_listener.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.TimeToLive;

@Getter
@Setter
@RedisHash
public class OrderExpireModel {
    @Id
    private Long orderId;
    @TimeToLive
    private Long expiresAt;
}
