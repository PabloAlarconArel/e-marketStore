package org.marketstore.orderservice.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.marketstore.orderservice.dto.request.OrderItemRequestDto;
import org.marketstore.orderservice.dto.request.OrderRequestDto;
import org.marketstore.orderservice.dto.response.OrderItemResponseDto;
import org.marketstore.orderservice.dto.response.OrderResponseDto;
import org.marketstore.orderservice.model.Order;
import org.marketstore.orderservice.model.OrderLineItem;

@Mapper(componentModel ="spring")
public interface OrderMapper {
    @Mapping(
            target = "orderNumber",
            expression ="java(\"ORD-\" + java.util.UUID.randomUUID())"
    )
    @Mapping(target = "id" ,ignore = true)
    @Mapping(target = "status" ,expression="java(org.marketstore.orderservice.enums.OrderStatus.PENDING)")
    @Mapping(target = "totalAmount" ,ignore = true)
    Order toOrder(OrderRequestDto request);

    OrderLineItem toOrderItem(OrderItemRequestDto request);

    @Mapping(target = "total", source = "totalAmount")
    OrderResponseDto toResponse(Order order);

    OrderItemResponseDto toItemResponse(OrderLineItem item);

}

