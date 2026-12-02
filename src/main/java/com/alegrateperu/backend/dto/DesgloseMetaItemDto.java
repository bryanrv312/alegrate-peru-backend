package com.alegrateperu.backend.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DesgloseMetaItemDto {

    @NotBlank(message = "El concepto del desglose es obligatorio")
    private String concepto;

    @NotNull(message = "El monto del desglose es obligatorio")
    @DecimalMin(value = "0.01", message = "El monto del desglose debe ser mayor a 0")
    private BigDecimal monto;
}
