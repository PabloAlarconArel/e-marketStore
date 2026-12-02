package org.marketstore.orderservice.publisher;


import io.awspring.cloud.sns.core.async.SnsAsyncTemplate;
import lombok.RequiredArgsConstructor;
import org.marketstore.orderservice.event.OrderCreatedEvent;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

@Service
@RequiredArgsConstructor
public class OrderEventPublisher {

    private final SnsAsyncTemplate snsAsyncTemplate;

    @Value("${app.aws.topics.order}")
    private String orderTcpicArn;

    public Mono<Void> publishOrderCreated(OrderCreatedEvent event){

        return Mono.fromFuture(
                snsAsyncTemplate.convertAndSend(
                        orderTcpicArn,
                        event
                )
        ).then();
    }
}
