package com.alegrateperu.backend.entity;

import com.alegrateperu.backend.entity.enums.EstadoDonacion;
import com.alegrateperu.backend.entity.enums.MetodoPagoVisible;
import com.alegrateperu.backend.entity.enums.MonedaCodigo;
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
import java.time.LocalDateTime;

@Entity
@Table(
        name = "donaciones",
        indexes = {
                @Index(name = "idx_donaciones_causa_estado_fecha", columnList = "id_causa, estado, fecha_creacion"),
                @Index(name = "idx_donaciones_usuario", columnList = "id_usuario"),
                @Index(name = "idx_donaciones_correo_donante", columnList = "correo_donante")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"causa", "usuario"})
public class Donacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_publico", nullable = false, unique = true, length = 36)
    private String codigoPublico;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_causa", nullable = false)
    private Causa causa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = true)
    private Usuario usuario;

    @Column(name = "nombre_donante", nullable = false, length = 120)
    private String nombreDonante;

    @Column(name = "correo_donante", nullable = false, length = 150)
    private String correoDonante;

    @Column(name = "telefono_donante", length = 9)
    private String telefonoDonante;

    @Column(length = 500)
    private String mensaje;

    @Builder.Default
    @Column(name = "es_anonimo", nullable = false)
    private Boolean esAnonimo = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private MonedaCodigo moneda;

    @Column(name = "monto_bruto", nullable = false, precision = 12, scale = 2)
    private BigDecimal montoBruto;

    @Builder.Default
    @Column(name = "tipo_cambio", nullable = false, precision = 8, scale = 4)
    private BigDecimal tipoCambio = new BigDecimal("1.0000");

    @Column(name = "monto_equivalente_pen", nullable = false, precision = 12, scale = 2)
    private BigDecimal montoEquivalentePen;

    @Enumerated(EnumType.STRING)
    @Column(name = "metodo_pago_visible", nullable = false, length = 30)
    private MetodoPagoVisible metodoPagoVisible;

    @Column(name = "url_comprobante", length = 500)
    private String urlComprobante;

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoDonacion estado = EstadoDonacion.PENDIENTE;

    @Column(name = "referencia_pasarela", unique = true, length = 150)
    private String referenciaPasarela;

    @Column(name = "pagado_en")
    private LocalDateTime pagadoEn;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @PrePersist
    protected void onCreate() {
        if (this.fechaCreacion == null) {
            this.fechaCreacion = LocalDateTime.now();
        }
        if (this.esAnonimo == null) {
            this.esAnonimo = false;
        }
        if (this.tipoCambio == null) {
            this.tipoCambio = new BigDecimal("1.0000");
        }
        if (this.estado == null) {
            this.estado = EstadoDonacion.PENDIENTE;
        }
    }
}
