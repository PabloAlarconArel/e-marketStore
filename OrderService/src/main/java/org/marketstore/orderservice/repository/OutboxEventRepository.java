package org.marketstore.orderservice.repository;

import org.marketstore.orderservice.model.OutboxEvent;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;

import java.util.UUID;

public interface OutboxEventRepository extends ReactiveCrudRepository <OutboxEvent, UUID>{

    Flux<OutboxEvent> findTop100ByPublishedAtIsNullOrderByCreatedAtAsc();

}
