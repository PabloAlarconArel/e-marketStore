package org.marketstore.orderservice.client;

import org.marketstore.orderservice.dto.response.InventoryAvailabilityResponseDto;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Component
public class InventoryClient {


    private final WebClient inventoryWebClient;
    private final ServiceTokenClient serviceTokenClient;

    public InventoryClient( @Qualifier("inventoryWebClient") WebClient inventoryWebClient,ServiceTokenClient serviceTokenClient){
        this.inventoryWebClient = inventoryWebClient;
        this.serviceTokenClient = serviceTokenClient;
    }

    public Mono<InventoryAvailabilityResponseDto> getAvailability(String skuCode){
        return serviceTokenClient.getServiceToken()
                .flatMap(auth -> inventoryWebClient
                    .get()
                    .uri("/api/inventory/{skuCode}",skuCode)
                    .headers(headers ->
                            headers.setBearerAuth(auth.getAccessToken()))
                    .retrieve()
                    .bodyToMono(InventoryAvailabilityResponseDto.class)
                );
    }
}
