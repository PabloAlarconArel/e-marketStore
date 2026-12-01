package org.marketstore.orderservice.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.data.relational.core.mapping.Table;


import java.math.BigDecimal;

@Table("order_items")
@Data
@NoArgsConstructor
@AllArgsConstructor

public class OrderLineItem extends BaseEntity{
    private Long orderId;
    private String productId;
    private String skuCode;
    private String productName;
    private BigDecimal quantity;
    private BigDecimal unitPrice;
    private BigDecimal subtotal;
}

