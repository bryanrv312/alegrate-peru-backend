package com.alegrateperu.backend.dto;

import com.alegrateperu.backend.entity.enums.PlataformaSocial;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class HistoriaCausaResponse {

    private Long id;
    private Long causaId;
    private PlataformaSocial plataforma;
    private String titulo;
    private String descripcion;
    private String etiquetaDuracion;
    private String etiquetaDestacada;
    private String urlExterna;
    private String urlMultimedia;
    private String urlMiniatura;
    private String etiquetaVistas;
    private Integer orden;
    private LocalDateTime publicadoEn;
    private Boolean activo;
}
