package org.marketstore.orderservice.service;

import org.marketstore.orderservice.dto.request.OrderRequestDto;
import org.marketstore.orderservice.dto.response.InventoryAvailabilityResponseDto;
import org.marketstore.orderservice.dto.response.OrderResponseDto;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface OrderService {

    Mono<OrderResponseDto> createOrder(OrderRequestDto request);

    Mono<OrderResponseDto> confirmOrder(String orderId);

    Mono<OrderResponseDto> rejectOrder(String orderId,String reason);

    Mono<OrderResponseDto> getOrderById(Long id);

    Flux<OrderResponseDto> getOrderByCustomerId(String customerId);

    Mono<InventoryAvailabilityResponseDto> getInventoryAvailability(String skuCode);

}
