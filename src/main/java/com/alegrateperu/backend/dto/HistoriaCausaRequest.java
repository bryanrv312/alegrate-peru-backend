package com.alegrateperu.backend.dto;

import com.alegrateperu.backend.entity.enums.PlataformaSocial;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HistoriaCausaRequest {

    @NotNull(message = "La plataforma es obligatoria")
    private PlataformaSocial plataforma;

    @NotBlank(message = "El título es obligatorio")
    @Size(max = 150, message = "El título no puede exceder 150 caracteres")
    private String titulo;

    @NotBlank(message = "La descripción es obligatoria")
    private String descripcion;

    @Size(max = 80, message = "La etiqueta de duración no puede exceder 80 caracteres")
    private String etiquetaDuracion;

    @Size(max = 80, message = "La etiqueta destacada no puede exceder 80 caracteres")
    private String etiquetaDestacada;

    @Size(max = 500, message = "La URL externa no puede exceder 500 caracteres")
    private String urlExterna;

    @Size(max = 500, message = "La URL multimedia no puede exceder 500 caracteres")
    private String urlMultimedia;

    @Size(max = 500, message = "La URL de miniatura no puede exceder 500 caracteres")
    private String urlMiniatura;

    @Size(max = 50, message = "La etiqueta de vistas no puede exceder 50 caracteres")
    private String etiquetaVistas;

    @Min(value = 1, message = "El orden debe ser mayor o igual a 1")
    private Integer orden;

    private LocalDateTime publicadoEn;

    private Boolean activo;
}
