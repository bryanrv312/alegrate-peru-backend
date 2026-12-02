package com.alegrateperu.backend.entity;

import com.alegrateperu.backend.entity.enums.EstadoCausa;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "causas",
        indexes = {
                @Index(name = "idx_causas_estado", columnList = "estado"),
                @Index(name = "idx_causas_finaliza_en", columnList = "finaliza_en")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"historiasSociales", "donaciones"})
public class Causa {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 100)
    private String slug;

    @Column(name = "etiqueta_mes", nullable = false, length = 80)
    private String etiquetaMes;

    @Column(name = "nombre_beneficiario", nullable = false, length = 150)
    private String nombreBeneficiario;

    @Column(length = 150)
    private String ubicacion;

    @Column(nullable = false, length = 255)
    private String titular;

    @Column(name = "resumen_corto", nullable = false, columnDefinition = "TEXT")
    private String resumenCorto;

    @Column(name = "resumen_meta", length = 255)
    private String resumenMeta;

    @Builder.Default
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "historia_parrafos", nullable = false, columnDefinition = "jsonb")
    private List<String> historiaParrafos = new ArrayList<>();

    @Builder.Default
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "desglose_meta", nullable = false, columnDefinition = "jsonb")
    private List<DesgloseMetaItem> desgloseMeta = new ArrayList<>();

    @Column(name = "url_imagen_portada", length = 500)
    private String urlImagenPortada;

    @Column(name = "meta_soles", nullable = false, precision = 12, scale = 2)
    private BigDecimal metaSoles;

    @Builder.Default
    @Column(name = "recaudado_inicial_pen", nullable = false, precision = 12, scale = 2)
    private BigDecimal recaudadoInicialPen = new BigDecimal("0.00");

    @Builder.Default
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoCausa estado = EstadoCausa.BORRADOR;

    @Column(name = "etiqueta_resultado", length = 100)
    private String etiquetaResultado;

    @Builder.Default
    @Column(name = "streamer_nombre", length = 100)
    private String streamerNombre = "Danielo";

    @Builder.Default
    @Column(name = "streamer_handle", length = 100)
    private String streamerHandle = "@danielo_escucha";

    @Column(name = "streamer_bio", columnDefinition = "TEXT")
    private String streamerBio;

    @Column(name = "inicia_en", nullable = false)
    private LocalDate iniciaEn;

    @Column(name = "finaliza_en", nullable = false)
    private LocalDate finalizaEn;

    @Column(name = "fecha_creacion", nullable = false, updatable = false)
    private LocalDateTime fechaCreacion;

    @JsonIgnore
    @Builder.Default
    @OneToMany(mappedBy = "causa", fetch = FetchType.LAZY)
    private List<HistoriaSocial> historiasSociales = new ArrayList<>();

    @JsonIgnore
    @Builder.Default
    @OneToMany(mappedBy = "causa", fetch = FetchType.LAZY)
    private List<Donacion> donaciones = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        if (this.fechaCreacion == null) {
            this.fechaCreacion = LocalDateTime.now();
        }
        if (this.estado == null) {
            this.estado = EstadoCausa.BORRADOR;
        }
        if (this.recaudadoInicialPen == null) {
            this.recaudadoInicialPen = new BigDecimal("0.00");
        }
        if (this.streamerNombre == null) {
            this.streamerNombre = "Danielo";
        }
        if (this.streamerHandle == null) {
            this.streamerHandle = "@danielo_escucha";
        }
        if (this.historiaParrafos == null) {
            this.historiaParrafos = new ArrayList<>();
        }
        if (this.desgloseMeta == null) {
            this.desgloseMeta = new ArrayList<>();
        }
    }
}
