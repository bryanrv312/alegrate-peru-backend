package com.alegrateperu.backend.entity;

import com.alegrateperu.backend.entity.enums.PlataformaSocial;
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

import java.time.LocalDateTime;

@Entity
@Table(
        name = "historias_sociales",
        indexes = {
                @Index(name = "idx_historias_causa_activo_orden", columnList = "id_causa, activo, orden")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = "causa")
public class HistoriaSocial {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_causa", nullable = false)
    private Causa causa;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PlataformaSocial plataforma;

    @Column(nullable = false, length = 150)
    private String titulo;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String descripcion;

    @Column(name = "etiqueta_duracion", length = 80)
    private String etiquetaDuracion;

    @Column(name = "etiqueta_destacada", length = 80)
    private String etiquetaDestacada;

    @Column(name = "url_externa", length = 500)
    private String urlExterna;

    @Column(name = "url_multimedia", length = 500)
    private String urlMultimedia;

    @Column(name = "url_miniatura", length = 500)
    private String urlMiniatura;

    @Column(name = "etiqueta_vistas", length = 50)
    private String etiquetaVistas;

    @Builder.Default
    @Column(nullable = false)
    private Integer orden = 1;

    @Column(name = "publicado_en", nullable = false)
    private LocalDateTime publicadoEn;

    @Builder.Default
    @Column(nullable = false)
    private Boolean activo = true;

    @PrePersist
    protected void onCreate() {
        if (this.orden == null) {
            this.orden = 1;
        }
        if (this.activo == null) {
            this.activo = true;
        }
        if (this.publicadoEn == null) {
            this.publicadoEn = LocalDateTime.now();
        }
    }
}
