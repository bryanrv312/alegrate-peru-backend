package com.alegrateperu.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;
import java.util.List;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class VisitaResumenResponse {

    private long totalVisitas;
    private long visitantesUnicos;
    private long visitasHoy;
    private long visitasUsuariosRegistrados;
    private long visitasInvitados;
    private Integer horaPico;
    private long visitasHoraPico;
    private double tasaConversionDonarPct;
    private List<HoraItem> porHora;
    private List<DiaItem> porDia;
    private List<EtiquetaTotalItem> topRutas;
    private List<EtiquetaTotalItem> porDispositivo;
    private List<EtiquetaTotalItem> porOrigen;
    private List<VisitaRecienteItem> ultimasVisitas;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class HoraItem {
        private int hora;
        private long totalVisitas;
        private long visitantesUnicos;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class DiaItem {
        private String fecha;
        private long totalVisitas;
        private long visitantesUnicos;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class EtiquetaTotalItem {
        private String etiqueta;
        private long total;
    }

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class VisitaRecienteItem {
        private Long id;
        private String ruta;
        private String visitorId;
        private Long usuarioId;
        private String usuarioNombre;
        private String dispositivo;
        private String navegador;
        private String sistemaOperativo;
        private String origen;
        private OffsetDateTime fechaCreacion;
    }
}
