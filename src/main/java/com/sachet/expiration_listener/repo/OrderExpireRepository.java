package com.sachet.expiration_listener.repo;

import com.sachet.expiration_listener.model.OrderExpireModel;
import org.springframework.data.repository.CrudRepository;

public interface OrderExpireRepository extends CrudRepository<OrderExpireModel, Long> {
}
