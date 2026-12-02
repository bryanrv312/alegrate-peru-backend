package com.alegrateperu.backend.dto;

import com.alegrateperu.backend.entity.enums.EstadoDonacion;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DonacionEstadoRequest {

    @NotNull(message = "El estado es obligatorio")
    private EstadoDonacion estado;
}
