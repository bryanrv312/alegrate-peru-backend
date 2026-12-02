package com.alegrateperu.backend.dto;

import com.alegrateperu.backend.entity.enums.EstadoReclamo;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReclamacionRespuestaRequest {

    @NotNull(message = "El estado es obligatorio")
    private EstadoReclamo estado;

    @NotBlank(message = "La respuesta del administrador es obligatoria")
    private String respuestaAdmin;
}
