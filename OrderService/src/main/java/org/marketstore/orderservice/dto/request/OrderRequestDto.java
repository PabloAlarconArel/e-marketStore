package org.marketstore.orderservice.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import lombok.Data;

import java.util.List;

@Data
public class OrderRequestDto {
    @NotBlank
    String customerId;

    @NotEmpty(message = "La orden debe contener al menos un producto")
    @Valid
    List<OrderItemRequestDto> items;
}
