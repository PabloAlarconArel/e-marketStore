package org.marketstore.orderservice.dispatcher;

import lombok.RequiredArgsConstructor;
import org.marketstore.orderservice.event.OrderCreatedEvent;
import org.marketstore.orderservice.model.OutboxEvent;
import org.marketstore.orderservice.publisher.OrderEventPublisher;
import org.marketstore.orderservice.repository.OutboxEventRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

import java.time.LocalDateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Component
@RequiredArgsConstructor
public class OutboxEventDispatcher {

    private static final Logger log = LoggerFactory.getLogger(OutboxEventDispatcher.class);

    private final OutboxEventRepository outboxEventRepository;
    private final OrderEventPublisher orderEventPublisher;
    private final ObjectMapper objectMapper;

    @Scheduled(fixedDelayString = "${app.outbox.poll-interval-ms:5000}")
    public Mono<Void> publishPendingEvents() {
        return outboxEventRepository.findTop100ByPublishedAtIsNullOrderByCreatedAtAsc()
                .concatMap(this::publishAndMarkAsPublished)
                .then()
                .doOnError(error ->
                        log.error("Falló el procesamiento de eventos outbox pendientes", error)
                );
    }

    private Mono<Void> publishAndMarkAsPublished(OutboxEvent outboxEvent) {
        return Mono.fromCallable(() ->
                        objectMapper.readValue(
                                outboxEvent.getPayload(),
                                OrderCreatedEvent.class
                        )
                )
                .flatMap(orderEventPublisher::publishOrderCreated)
                .then(Mono.defer(() -> {
                    outboxEvent.setPublishedAt(LocalDateTime.now());
                    return outboxEventRepository.save(outboxEvent).then();
                }))
                .doOnError(error ->
                        log.error(
                                "No se pudo publicar el evento outbox {}; se reintentará",
                                outboxEvent.getId(),
                                error
                        )
                );
    }
}
