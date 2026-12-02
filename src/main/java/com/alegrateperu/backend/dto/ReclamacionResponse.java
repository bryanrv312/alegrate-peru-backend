package com.alegrateperu.backend.dto;

import com.alegrateperu.backend.entity.enums.EstadoReclamo;
import com.alegrateperu.backend.entity.enums.TipoSolicitudReclamo;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ReclamacionResponse {

    private Long id;
    private String codigoHoja;
    private Long usuarioId;
    private Long donacionId;
    private Long usuarioAtendioId;
    private String nombres;
    private String apellidos;
    private String dni;
    private String correo;
    private String telefono;
    private Boolean esMayorEdad;
    private String nombreApoderado;
    private TipoSolicitudReclamo tipoSolicitud;
    private String codigoReferencia;
    private BigDecimal montoReclamadoPen;
    private String titulo;
    private String descripcion;
    private String pedido;
    private Boolean aceptaPrivacidad;
    private EstadoReclamo estado;
    private String respuestaAdmin;
    private LocalDate fechaLimiteRespuesta;
    private LocalDateTime fechaRespuesta;
    private LocalDateTime fechaCreacion;
}
