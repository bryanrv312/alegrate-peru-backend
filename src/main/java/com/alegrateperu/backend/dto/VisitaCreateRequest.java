package com.alegrateperu.backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VisitaCreateRequest {

    @NotBlank(message = "La ruta es obligatoria")
    @Size(max = 200, message = "La ruta no puede exceder 200 caracteres")
    private String ruta;

    @NotBlank(message = "El visitorId es obligatorio")
    @Size(max = 64, message = "El visitorId no puede exceder 64 caracteres")
    private String visitorId;

    @NotBlank(message = "El dispositivo es obligatorio")
    @Size(max = 20, message = "El dispositivo no puede exceder 20 caracteres")
    private String dispositivo;

    @NotBlank(message = "El navegador es obligatorio")
    @Size(max = 60, message = "El navegador no puede exceder 60 caracteres")
    private String navegador;

    @Size(max = 60, message = "El sistema operativo no puede exceder 60 caracteres")
    private String sistemaOperativo;

    @NotBlank(message = "El origen es obligatorio")
    @Size(max = 80, message = "El origen no puede exceder 80 caracteres")
    private String origen;

    @Size(max = 80, message = "El utmSource no puede exceder 80 caracteres")
    private String utmSource;

    @Size(max = 300, message = "El referrerUrl no puede exceder 300 caracteres")
    private String referrerUrl;
}
