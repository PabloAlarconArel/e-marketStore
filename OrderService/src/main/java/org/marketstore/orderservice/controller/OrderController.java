package org.marketstore.orderservice.controller;


import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.marketstore.orderservice.dto.request.OrderRequestDto;
import org.marketstore.orderservice.dto.response.InventoryAvailabilityResponseDto;
import org.marketstore.orderservice.dto.response.OrderResponseDto;
import org.marketstore.orderservice.service.OrderService;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public Mono <OrderResponseDto> createOrder(@Valid @RequestBody OrderRequestDto request){
        return orderService.createOrder(request);
    }

    @GetMapping("/{id}")
    public Mono <OrderResponseDto> getOrderById(@PathVariable Long id){
        return orderService.getOrderById(id);
    }

    @GetMapping("/customer/{customerId}")
    public Flux<OrderResponseDto>getOrderByCustomerId(@PathVariable String customerId){
        return orderService.getOrderByCustomerId(customerId);
    }

    @GetMapping("/availability/{skuCode}")
    public Mono<InventoryAvailabilityResponseDto> getInventoryAvailability(
            @PathVariable String skuCode
    ) {
        return orderService.getInventoryAvailability(skuCode);
    }

}
