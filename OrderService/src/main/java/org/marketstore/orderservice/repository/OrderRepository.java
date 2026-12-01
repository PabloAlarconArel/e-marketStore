package org.marketstore.orderservice.repository;

import org.marketstore.orderservice.model.Order;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

public interface OrderRepository extends ReactiveCrudRepository<Order,Long> {

    Flux<Order> findByCustomerId(String customerId);
}
