package org.marketstore.orderservice.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class OrderItemRequestDto {

    @NotBlank(message = "El código del producto es obligatorio")
    private String skuCode;

    @NotNull(message = "La cantidad es obligatoria")
    @DecimalMin(value = "0.01",message = "La cantidad debe ser mayor que 0")
    private BigDecimal quantity;
}
