package com.sachet.expiration_listener.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Transient;
import org.springframework.data.redis.core.RedisHash;
import org.springframework.data.redis.core.TimeToLive;

import java.io.Serializable;
import java.time.Instant;
import java.util.Date;

@Getter
@Setter
@RedisHash
public class Orders implements Serializable {

    @Id
    private Long orderId;
    private String userId;
    private String status;
    private Long expiresAt;
    private Long productId;
    private double price;
    private int count;
    private String sellerEmail;

}
