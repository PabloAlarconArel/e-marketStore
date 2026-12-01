package org.marketstore.orderservice.repository;

import org.marketstore.orderservice.model.OrderLineItem;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;

public interface OrderLineItemRepository extends ReactiveCrudRepository<OrderLineItem, Long> {
}
