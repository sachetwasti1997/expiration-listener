package com.sachet.expiration_listener.repo;

import com.sachet.expiration_listener.model.Orders;
import org.springframework.data.repository.CrudRepository;

public interface OrderRepository extends CrudRepository<Orders, Long> {
}
