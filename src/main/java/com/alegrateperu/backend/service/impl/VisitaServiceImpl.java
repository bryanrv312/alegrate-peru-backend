package com.alegrateperu.backend.service.impl;

import com.alegrateperu.backend.dto.VisitaCreateRequest;
import com.alegrateperu.backend.dto.VisitaResumenResponse;
import com.alegrateperu.backend.dto.VisitaResumenResponse.DiaItem;
import com.alegrateperu.backend.dto.VisitaResumenResponse.EtiquetaTotalItem;
import com.alegrateperu.backend.dto.VisitaResumenResponse.HoraItem;
import com.alegrateperu.backend.dto.VisitaResumenResponse.VisitaRecienteItem;
import com.alegrateperu.backend.entity.Usuario;
import com.alegrateperu.backend.entity.VisitaWeb;
import com.alegrateperu.backend.exception.BusinessException;
import com.alegrateperu.backend.repository.UsuarioRepository;
import com.alegrateperu.backend.repository.VisitaWebRepository;
import com.alegrateperu.backend.security.SecurityUtils;
import com.alegrateperu.backend.service.VisitaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

@Service
@RequiredArgsConstructor
public class VisitaServiceImpl implements VisitaService {

    static final ZoneId LIMA_ZONE = ZoneId.of("America/Lima");
    private static final DateTimeFormatter FECHA_FORMATTER = DateTimeFormatter.ISO_LOCAL_DATE;
    private static final int DEFAULT_DIAS_RANGO = 6;
    private static final int MAX_ULTIMAS_VISITAS = 50;
    private static final String RUTA_DONAR = "/donar";

    private final VisitaWebRepository visitaWebRepository;
    private final UsuarioRepository usuarioRepository;

    /**
     * Registra una visita web asociando al usuario autenticado si existe sesión JWT válida.
     */
    @Override
    @Transactional
    public void registrar(VisitaCreateRequest request) {
        Usuario usuario = resolveAuthenticatedUsuario();

        VisitaWeb visita = VisitaWeb.builder()
                .ruta(request.getRuta().trim())
                .visitorId(request.getVisitorId().trim())
                .usuario(usuario)
                .dispositivo(request.getDispositivo().trim().toUpperCase(Locale.ROOT))
                .navegador(request.getNavegador().trim())
                .sistemaOperativo(trimToNull(request.getSistemaOperativo()))
                .origen(request.getOrigen().trim())
                .utmSource(trimToNull(request.getUtmSource()))
                .referrerUrl(trimToNull(request.getReferrerUrl()))
                .build();

        visitaWebRepository.save(visita);
    }

    /**
     * Calcula métricas agregadas de visitas y audiencia en zona horaria America/Lima.
     */
    @Override
    @Transactional(readOnly = true)
    public VisitaResumenResponse obtenerResumen(LocalDate desde, LocalDate hasta, String ruta) {
        LocalDate hoyLima = LocalDate.now(LIMA_ZONE);
        LocalDate fechaHasta = hasta != null ? hasta : hoyLima;
        LocalDate fechaDesde = desde != null ? desde : fechaHasta.minusDays(DEFAULT_DIAS_RANGO);

        if (fechaDesde.isAfter(fechaHasta)) {
            throw new BusinessException("La fecha 'desde' no puede ser mayor que 'hasta'", HttpStatus.BAD_REQUEST);
        }

        String rutaFiltro = trimToNull(ruta);
        OffsetDateTime inicioUtc = toUtcStartOfDay(fechaDesde);
        OffsetDateTime finExclusivoUtc = toUtcStartOfDay(fechaHasta.plusDays(1));

        List<VisitaWeb> visitas = visitaWebRepository.findFilteredWithUsuario(inicioUtc, finExclusivoUtc, rutaFiltro);
        long visitasHoy = visitaWebRepository.countFiltered(
                toUtcStartOfDay(hoyLima),
                toUtcStartOfDay(hoyLima.plusDays(1)),
                rutaFiltro
        );

        return buildResumen(visitas, visitasHoy);
    }

    private VisitaResumenResponse buildResumen(List<VisitaWeb> visitas, long visitasHoy) {
        long totalVisitas = visitas.size();
        Set<String> visitantesUnicos = new HashSet<>();
        Set<String> visitantesDonar = new HashSet<>();
        long visitasUsuariosRegistrados = 0;

        Map<Integer, BucketStats> statsPorHora = new TreeMap<>();
        Map<LocalDate, BucketStats> statsPorDia = new TreeMap<>();
        Map<String, Long> conteoRutas = new HashMap<>();
        Map<String, Long> conteoDispositivos = new HashMap<>();
        Map<String, Long> conteoOrigenes = new HashMap<>();

        for (VisitaWeb visita : visitas) {
            visitantesUnicos.add(visita.getVisitorId());
            if (RUTA_DONAR.equalsIgnoreCase(visita.getRuta())) {
                visitantesDonar.add(visita.getVisitorId());
            }
            if (visita.getUsuario() != null) {
                visitasUsuariosRegistrados++;
            }

            ZonedDateTime limaTime = visita.getFechaCreacion().atZoneSameInstant(LIMA_ZONE);
            statsPorHora.computeIfAbsent(limaTime.getHour(), ignored -> new BucketStats())
                    .record(visita.getVisitorId());
            statsPorDia.computeIfAbsent(limaTime.toLocalDate(), ignored -> new BucketStats())
                    .record(visita.getVisitorId());

            conteoRutas.merge(visita.getRuta(), 1L, Long::sum);
            conteoDispositivos.merge(visita.getDispositivo(), 1L, Long::sum);
            conteoOrigenes.merge(visita.getOrigen(), 1L, Long::sum);
        }

        Integer horaPico = null;
        long visitasHoraPico = 0;
        for (Map.Entry<Integer, BucketStats> entry : statsPorHora.entrySet()) {
            long totalHora = entry.getValue().total;
            if (totalHora > visitasHoraPico) {
                visitasHoraPico = totalHora;
                horaPico = entry.getKey();
            }
        }

        double tasaConversionDonarPct = visitantesUnicos.isEmpty()
                ? 0.0
                : Math.round((visitantesDonar.size() * 10000.0) / visitantesUnicos.size()) / 100.0;

        List<HoraItem> porHora = statsPorHora.entrySet().stream()
                .map(entry -> HoraItem.builder()
                        .hora(entry.getKey())
                        .totalVisitas(entry.getValue().total)
                        .visitantesUnicos(entry.getValue().uniqueVisitors.size())
                        .build())
                .toList();

        List<DiaItem> porDia = statsPorDia.entrySet().stream()
                .map(entry -> DiaItem.builder()
                        .fecha(entry.getKey().format(FECHA_FORMATTER))
                        .totalVisitas(entry.getValue().total)
                        .visitantesUnicos(entry.getValue().uniqueVisitors.size())
                        .build())
                .toList();

        List<VisitaRecienteItem> ultimasVisitas = visitas.stream()
                .sorted(Comparator.comparing(VisitaWeb::getFechaCreacion, Comparator.nullsLast(Comparator.reverseOrder())))
                .limit(MAX_ULTIMAS_VISITAS)
                .map(this::toRecienteItem)
                .toList();

        return VisitaResumenResponse.builder()
                .totalVisitas(totalVisitas)
                .visitantesUnicos(visitantesUnicos.size())
                .visitasHoy(visitasHoy)
                .visitasUsuariosRegistrados(visitasUsuariosRegistrados)
                .visitasInvitados(totalVisitas - visitasUsuariosRegistrados)
                .horaPico(horaPico)
                .visitasHoraPico(visitasHoraPico)
                .tasaConversionDonarPct(tasaConversionDonarPct)
                .porHora(porHora)
                .porDia(porDia)
                .topRutas(toEtiquetaTotals(conteoRutas))
                .porDispositivo(toEtiquetaTotals(conteoDispositivos))
                .porOrigen(toEtiquetaTotals(conteoOrigenes))
                .ultimasVisitas(ultimasVisitas)
                .build();
    }

    private VisitaRecienteItem toRecienteItem(VisitaWeb visita) {
        Usuario usuario = visita.getUsuario();
        return VisitaRecienteItem.builder()
                .id(visita.getId())
                .ruta(visita.getRuta())
                .visitorId(visita.getVisitorId())
                .usuarioId(usuario != null ? usuario.getId() : null)
                .usuarioNombre(usuario != null ? usuario.getNombre() : null)
                .dispositivo(visita.getDispositivo())
                .navegador(visita.getNavegador())
                .sistemaOperativo(visita.getSistemaOperativo())
                .origen(visita.getOrigen())
                .fechaCreacion(visita.getFechaCreacion())
                .build();
    }

    private List<EtiquetaTotalItem> toEtiquetaTotals(Map<String, Long> counts) {
        return counts.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue(Comparator.reverseOrder())
                        .thenComparing(Map.Entry.comparingByKey()))
                .map(entry -> EtiquetaTotalItem.builder()
                        .etiqueta(entry.getKey())
                        .total(entry.getValue())
                        .build())
                .toList();
    }

    private Usuario resolveAuthenticatedUsuario() {
        return SecurityUtils.getAuthenticated()
                .flatMap(auth -> usuarioRepository.findByEmail(auth.getName()))
                .orElse(null);
    }

    private static OffsetDateTime toUtcStartOfDay(LocalDate limaDate) {
        return limaDate.atStartOfDay(LIMA_ZONE).toInstant().atOffset(ZoneOffset.UTC);
    }

    private static String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private static final class BucketStats {
        private long total;
        private final Set<String> uniqueVisitors = new HashSet<>();

        private void record(String visitorId) {
            total++;
            uniqueVisitors.add(visitorId);
        }
    }
}
