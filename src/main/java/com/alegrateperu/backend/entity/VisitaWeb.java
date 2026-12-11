package com.alegrateperu.backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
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

import java.time.OffsetDateTime;
import java.time.ZoneOffset;

@Entity
@Table(
        name = "visitas_web",
        indexes = {
                @Index(name = "idx_visitas_web_fecha_creacion", columnList = "fecha_creacion"),
                @Index(name = "idx_visitas_web_ruta_fecha", columnList = "ruta, fecha_creacion"),
                @Index(name = "idx_visitas_web_visitor_id", columnList = "visitor_id")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@ToString(exclude = {"usuario"})
public class VisitaWeb {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    private String ruta;

    @Column(name = "visitor_id", nullable = false, length = 64)
    private String visitorId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "id_usuario", nullable = true)
    private Usuario usuario;

    @Column(nullable = false, length = 20)
    private String dispositivo;

    @Column(nullable = false, length = 60)
    private String navegador;

    @Column(name = "sistema_operativo", length = 60)
    private String sistemaOperativo;

    @Column(nullable = false, length = 80)
    private String origen;

    @Column(name = "utm_source", length = 80)
    private String utmSource;

    @Column(name = "referrer_url", length = 300)
    private String referrerUrl;

    @Column(name = "fecha_creacion", nullable = false, updatable = false, columnDefinition = "TIMESTAMPTZ")
    private OffsetDateTime fechaCreacion;

    @PrePersist
    protected void onCreate() {
        if (this.fechaCreacion == null) {
            this.fechaCreacion = OffsetDateTime.now(ZoneOffset.UTC);
        }
    }
}
