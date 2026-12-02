package com.alegrateperu.backend.dto;

import com.alegrateperu.backend.entity.enums.MetodoPagoVisible;
import com.alegrateperu.backend.entity.enums.MonedaCodigo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DonacionPublicResponse {

    private String codigoPublico;
    private String nombreDonante;
    private String mensaje;
    private Boolean esAnonimo;
    private MonedaCodigo moneda;
    private BigDecimal montoBruto;
    private BigDecimal montoEquivalentePen;
    private MetodoPagoVisible metodoPagoVisible;
    private LocalDateTime pagadoEn;
    private LocalDateTime creadoEn;
}
