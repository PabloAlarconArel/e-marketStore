package org.marketstore.orderservice.consumer;

import io.awspring.cloud.sqs.annotation.SqsListener;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.marketstore.orderservice.event.InventoryResultEvent;
import org.marketstore.orderservice.service.OrderService;
import org.springframework.stereotype.Component;


@Component
@RequiredArgsConstructor
@Slf4j
public class InventoryEventConsumer {
    private final OrderService orderService;

    @SqsListener("${app.aws.queues.order}")
    public void consumeInventoryResult(InventoryResultEvent event) {

        log.info(
                "Resultado de inventario recibido. OrderId: {}, Status: {}",
                event.orderId(),
                event.status()
        );

        switch (event.status()) {

            case "RESERVED" -> orderService.confirmOrder(event.orderId()).block();

            case "REJECTED" -> orderService.rejectOrder(
                    event.orderId(),
                    event.reason()
            ).block();

            default -> throw new IllegalArgumentException(
                    "Estado de inventario desconocido: " + event.status()
            );
        }
    }
}
