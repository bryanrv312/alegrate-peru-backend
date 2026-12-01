package com.alegrateperu.backend.entity;

import com.alegrateperu.backend.entity.enums.EstadoReclamo;
import com.alegrateperu.backend.entity.enums.TipoSolicitudReclamo;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "reclamaciones",
        indexes = {
                @Index(name = "idx_reclamaciones_estado_fecha", columnList = "estado, fecha_creacion"),
                @Index(name = "idx_reclamaciones_usuario", columnList = "id_usuario"),
                @Index(name = "idx_reclamaciones_donacion", columnList = "id_donacion")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"usuario", "donacion", "usuarioAtendio"})
public class Reclamacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_hoja", nullable = false, unique = true, length = 30)
    private String codigoHoja;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = true)
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_donacion", nullable = true)
    private Donacion donacion;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario_atendio", nullable = true)
    private Usuario usuarioAtendio;

    @Column(nullable = false, length = 100)
    private String nombres;

    @Column(nullable = false, length = 100)
    private String apellidos;

    @Column(nullable = false, length = 8)
    private String dni;

    @Column(nullable = false, length = 150)
    private String correo;

    @Column(nullable = false, length = 9)
    private String telefono;

    @Builder.Default
    @Column(name = "es_mayor_edad", nullable = false)
    private Boolean esMayorEdad = true;

    @Column(name = "nombre_apoderado", length = 150)
    private String nombreApoderado;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_solicitud", nullable = false, length = 20)
    private TipoSolicitudReclamo tipoSolicitud;

    @Column(name = "codigo_referencia", length = 100)
    private String codigoReferencia;

    @Column(name = "monto_reclamado_pen", precision = 12, scale = 2)
    private BigDecimal montoReclamadoPen;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String descripcion;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String pedido;

    @Column(name = "acepta_privacidad", nullable = false)
    private Boolean aceptaPrivacidad;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoReclamo estado = EstadoReclamo.PENDIENTE;

    @Column(name = "respuesta_admin", columnDefinition = "TEXT")
    private String respuestaAdmin;

    @Column(name = "fecha_limite_respuesta", nullable = false)
    private LocalDate fechaLimiteRespuesta;

    @Column(name = "fecha_respuesta")
    private LocalDateTime fechaRespuesta;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @PrePersist
    protected void onCreate() {
        if (this.fechaCreacion == null) {
            this.fechaCreacion = LocalDateTime.now();
        }
        if (this.esMayorEdad == null) {
            this.esMayorEdad = true;
        }
        if (this.estado == null) {
            this.estado = EstadoReclamo.PENDIENTE;
        }
        if (this.fechaLimiteRespuesta == null) {
            this.fechaLimiteRespuesta = LocalDate.now().plusDays(15);
        }
    }
}
