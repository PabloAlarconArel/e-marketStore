package org.marketstore.orderservice.event;

import java.math.BigDecimal;

public record OrderItemEvent(
        String skuCode,
        BigDecimal quantity
) {}
