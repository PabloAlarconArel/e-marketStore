package org.marketstore.orderservice.dto.response;

import java.math.BigDecimal;

public record InventoryAvailabilityResponseDto(
        String skuCode,
        BigDecimal availableQuantity
) {}
