package com.alegrateperu.backend.dto;

import com.alegrateperu.backend.entity.enums.EstadoCausa;
import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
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
public class CausaRequest {

    @NotBlank(message = "El slug es obligatorio")
    @Size(max = 100, message = "El slug no puede exceder 100 caracteres")
    private String slug;

    @NotBlank(message = "La etiqueta del mes es obligatoria")
    @Size(max = 80, message = "La etiqueta del mes no puede exceder 80 caracteres")
    private String etiquetaMes;

    @NotBlank(message = "El nombre del beneficiario es obligatorio")
    @Size(max = 150, message = "El nombre del beneficiario no puede exceder 150 caracteres")
    private String nombreBeneficiario;

    @Size(max = 150, message = "La ubicación no puede exceder 150 caracteres")
    private String ubicacion;

    @NotBlank(message = "El titular es obligatorio")
    @Size(max = 255, message = "El titular no puede exceder 255 caracteres")
    private String titular;

    @NotBlank(message = "El resumen corto es obligatorio")
    private String resumenCorto;

    @Size(max = 255, message = "El resumen de meta no puede exceder 255 caracteres")
    private String resumenMeta;

    @NotEmpty(message = "La historia debe contener al menos un párrafo")
    private List<@NotBlank(message = "Ningún párrafo de historia puede estar vacío") String> historiaParrafos;

    @NotEmpty(message = "El desglose de meta debe contener al menos un ítem")
    @Valid
    private List<DesgloseMetaItemDto> desgloseMeta;

    @Size(max = 500, message = "La URL de portada no puede exceder 500 caracteres")
    private String urlImagenPortada;

    @NotNull(message = "La meta en soles es obligatoria")
    @DecimalMin(value = "0.01", message = "La meta en soles debe ser mayor a 0")
    private BigDecimal metaSoles;

    @DecimalMin(value = "0.00", message = "El recaudado inicial no puede ser negativo")
    private BigDecimal recaudadoInicialPen;

    private EstadoCausa estado;

    @Size(max = 100, message = "La etiqueta de resultado no puede exceder 100 caracteres")
    private String etiquetaResultado;

    @Size(max = 100, message = "El nombre del streamer no puede exceder 100 caracteres")
    private String streamerNombre;

    @Size(max = 100, message = "El handle del streamer no puede exceder 100 caracteres")
    private String streamerHandle;

    private String streamerBio;

    @NotNull(message = "La fecha de inicio es obligatoria")
    private LocalDate iniciaEn;

    @NotNull(message = "La fecha de finalización es obligatoria")
    private LocalDate finalizaEn;
}
