package org.marketstore.orderservice.service.impl;


import lombok.RequiredArgsConstructor;
import org.marketstore.orderservice.client.InventoryClient;
import org.marketstore.orderservice.client.ProductClient;
import org.marketstore.orderservice.dto.request.OrderItemRequestDto;
import org.marketstore.orderservice.dto.request.OrderRequestDto;
import org.marketstore.orderservice.dto.response.InventoryAvailabilityResponseDto;
import org.marketstore.orderservice.dto.response.OrderResponseDto;
import org.marketstore.orderservice.event.OrderCreatedEvent;
import org.marketstore.orderservice.event.OrderItemEvent;
import org.marketstore.orderservice.enums.OrderStatus;
import org.marketstore.orderservice.mapper.OrderMapper;
import org.marketstore.orderservice.model.OutboxEvent;
import org.marketstore.orderservice.model.Order;
import org.marketstore.orderservice.model.OrderLineItem;
import org.marketstore.orderservice.repository.OrderLineItemRepository;
import org.marketstore.orderservice.repository.OrderRepository;
import org.marketstore.orderservice.repository.OutboxEventRepository;
import org.marketstore.orderservice.service.OrderService;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.reactive.TransactionalOperator;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;



@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final ProductClient productClient;
    private final InventoryClient inventoryClient;
    private final OrderRepository orderRepository;
    private final OrderLineItemRepository orderLineItemRepository;
    private final OutboxEventRepository outboxEventRepository;
    private final ObjectMapper objectMapper;
    private final TransactionalOperator transactionalOperator;


    @Override
    public Mono<OrderResponseDto> createOrder(OrderRequestDto request){

        Order order = orderMapper.toOrder(request);
        order.setStatus(OrderStatus.PENDING);

        return createOrderItems(request.getItems())
                .flatMap(items ->
                        saveOrder(order, items)
                                .flatMap(savedOrder ->
                                        enqueueOrderCreatedEvent(savedOrder)
                                                .thenReturn(savedOrder)
                                )
                                .as(transactionalOperator::transactional)
                )
                .map(orderMapper::toResponse);

    }

    @Override
    public Mono<OrderResponseDto> confirmOrder(String orderId){
        return updateOrderStatus(orderId,OrderStatus.CONFIRMED,null);
    }

    @Override
    public Mono<OrderResponseDto> rejectOrder(String orderId,String reason){
        return updateOrderStatus(orderId,OrderStatus.CANCELLED,reason);
    }

    @Override
    public Mono<OrderResponseDto> getOrderById(Long id) {
        return orderRepository.findById(id)
                .switchIfEmpty(Mono.error(
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Orden no encontrada"
                        )
                ))
                .map(orderMapper::toResponse);
    }

    @Override
    public Flux<OrderResponseDto> getOrderByCustomerId(String customerId) {
        return orderRepository
                .findByCustomerId(customerId)
                .map(orderMapper::toResponse);
    }

    @Override
    public Mono<InventoryAvailabilityResponseDto> getInventoryAvailability(String skuCode) {
        if (skuCode == null || skuCode.isBlank()) {
            return Mono.error(new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "El SKU es obligatorio"
            ));
        }

        return inventoryClient.getAvailability(skuCode)
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.BAD_GATEWAY,
                        "Inventory no devolvió disponibilidad para " + skuCode
                )));
    }

    private Mono<List<OrderLineItem>> createOrderItems(List<OrderItemRequestDto> requestItems){
        return Flux.fromIterable(requestItems)
                .concatMap(this::createOrderItem)
                .collectList();

    }

    private Mono<OrderLineItem> createOrderItem(OrderItemRequestDto requestItem){
        return productClient.getProduct(requestItem.getSkuCode())
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Producto no encontrado" + requestItem.getSkuCode()
                )))
                .map(product->{
                    OrderLineItem item = orderMapper.toOrderItem(requestItem);
                    item.setProductId(product.getId());
                    item.setProductName(product.getName());
                    item.setUnitPrice(product.getPrice());
                    item.setSubtotal(product.getPrice().multiply(item.getQuantity()));
                    return item;
                });

    }


    private Mono<Order> saveOrder(Order order, List<OrderLineItem> items){
        order.setTotalAmount(calculateTotal(items));
        return orderRepository.save(order)
                .flatMap(saveOrder ->
                        Flux.fromIterable(items)
                                .concatMap(item ->{
                                    item.setOrderId(saveOrder.getId());
                                    return orderLineItemRepository.save(item);
                                })
                                .collectList()
                                .map(savedItems ->{
                                    saveOrder.setItems(savedItems);
                                    return saveOrder;
                                })
                );
    }

    private BigDecimal calculateTotal(List<OrderLineItem> items){
        return items.stream()
                .map(OrderLineItem::getSubtotal)
                .reduce(BigDecimal.ZERO,BigDecimal::add);
    }

    private Mono<OrderResponseDto> updateOrderStatus(String orderId,OrderStatus status, String rejectionReason ){
        return orderRepository.findById(Long.valueOf(orderId))
                .switchIfEmpty(Mono.error(new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Orden no encontrada :"+ orderId
                )))
                .flatMap(order -> {

                    if(order.getStatus() == status){
                        return Mono.just(order);
                    }
                    if (order.getStatus() != OrderStatus.PENDING){
                        return Mono.error(new IllegalStateException(
                                "No se puede cambiar la orden de " + order.getStatus() + "a" + status
                        ));
                    }
                    order.setStatus(status);
                    if(status == OrderStatus.CANCELLED){
                        order.setInventoryRejectionReason(rejectionReason);
                    }

                    return orderRepository.save(order);
                })
                .map(orderMapper::toResponse);
    }

    private Mono<Void> enqueueOrderCreatedEvent(Order order) {
        OrderCreatedEvent event = new OrderCreatedEvent(
                UUID.randomUUID().toString(),
                order.getId().toString(),
                order.getCustomerId(),
                order.getItems().stream()
                        .map(item -> new OrderItemEvent(
                                item.getSkuCode(),
                                item.getQuantity()
                        ))
                        .toList(),
                Instant.now()
        );

        return Mono.fromCallable(() -> objectMapper.writeValueAsString(event))
                .flatMap(payload -> outboxEventRepository.save(
                        new OutboxEvent(
                                null,
                                "OrderCreatedEvent",
                                payload,
                                LocalDateTime.now(),
                                null
                        )
                ))
                .then();
    }


}
