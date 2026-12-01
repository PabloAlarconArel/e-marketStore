package org.marketstore.orderservice.dto.response;


import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.marketstore.orderservice.enums.OrderStatus;

import java.math.BigDecimal;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class OrderResponseDto {
    private String id;
    private String orderNumber;
    private String customerId;
    private OrderStatus status;
    private BigDecimal total;
    private List<OrderItemResponseDto>items;


}
