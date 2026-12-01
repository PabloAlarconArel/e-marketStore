package org.marketstore.orderservice.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.marketstore.orderservice.enums.OrderStatus;
import org.springframework.data.annotation.Transient;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;
import java.util.List;


@Table("orders")
@Data
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor

public class Order extends BaseEntity {

    private String orderNumber;
    private String customerId;
    private OrderStatus status;
    private BigDecimal totalAmount;
    @Transient
    private List<OrderLineItem> items;
    private String inventoryRejectionReason;




}
