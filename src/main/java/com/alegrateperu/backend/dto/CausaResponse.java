package com.alegrateperu.backend.dto;

import com.alegrateperu.backend.entity.enums.EstadoCausa;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CausaResponse {

    private Long id;
    private String slug;
    private String etiquetaMes;
    private String nombreBeneficiario;
    private String ubicacion;
    private String titular;
    private String resumenCorto;
    private String resumenMeta;
    private List<String> historiaParrafos;
    private List<DesgloseMetaItemDto> desgloseMeta;
    private String urlImagenPortada;
    private BigDecimal metaSoles;
    private BigDecimal recaudadoBrutoSoles;
    private BigDecimal recaudadoNetoSoles;
    private Long cantidadDonaciones;
    private EstadoCausa estado;
    private String etiquetaResultado;
    private String streamerNombre;
    private String streamerHandle;
    private String streamerBio;
    private LocalDate iniciaEn;
    private LocalDate finalizaEn;
}
