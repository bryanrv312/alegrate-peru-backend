package com.alegrateperu.backend.dto;

import com.alegrateperu.backend.entity.enums.EstadoDonacion;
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
public class DonacionResponse {

    private Long id;
    private String codigoPublico;
    private Long causaId;
    private String causaTitulo;
    private Long usuarioId;
    private String nombreDonante;
    private String correoDonante;
    private String telefonoDonante;
    private String mensaje;
    private Boolean esAnonimo;
    private MonedaCodigo moneda;
    private BigDecimal montoBruto;
    private BigDecimal tipoCambio;
    private BigDecimal montoEquivalentePen;
    private MetodoPagoVisible metodoPagoVisible;
    private String urlComprobante;
    private EstadoDonacion estado;
    private LocalDateTime pagadoEn;
    private LocalDateTime creadoEn;
}
