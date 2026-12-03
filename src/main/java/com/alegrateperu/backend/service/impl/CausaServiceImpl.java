package com.alegrateperu.backend.service.impl;

import com.alegrateperu.backend.dto.CausaEstadoRequest;
import com.alegrateperu.backend.dto.CausaRequest;
import com.alegrateperu.backend.dto.CausaResponse;
import com.alegrateperu.backend.entity.Causa;
import com.alegrateperu.backend.entity.enums.EstadoCausa;
import com.alegrateperu.backend.entity.enums.EstadoDonacion;
import com.alegrateperu.backend.exception.BusinessException;
import com.alegrateperu.backend.exception.ResourceNotFoundException;
import com.alegrateperu.backend.mapper.CausaMapper;
import com.alegrateperu.backend.repository.CausaRepository;
import com.alegrateperu.backend.repository.DonacionRepository;
import com.alegrateperu.backend.service.CausaService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@Service
@RequiredArgsConstructor
public class CausaServiceImpl implements CausaService {

    private static final String DEFAULT_STREAMER_NOMBRE = "Danielo";
    private static final String DEFAULT_STREAMER_HANDLE = "@danielo_escucha";

    private final CausaRepository causaRepository;
    private final DonacionRepository donacionRepository;
    private final CausaMapper causaMapper;

    @Override
    @Transactional(readOnly = true)
    @Cacheable("causaActiva")
    public CausaResponse getCausaActiva() {
        Causa causa = causaRepository.findFirstByEstado(EstadoCausa.ACTIVA)
                .orElseThrow(() -> new ResourceNotFoundException("No existe una causa activa en este momento"));
        return buildCausaResponse(causa);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable("causasHistorial")
    public List<CausaResponse> getHistorial() {
        List<Causa> historial = causaRepository.findByEstadoInOrderByFinalizaEnDesc(
                List.of(EstadoCausa.COMPLETADA, EstadoCausa.ARCHIVADA)
        );
        return historial.stream()
                .map(this::buildCausaResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<CausaResponse> findAll() {
        return causaRepository.findAll().stream()
                .map(this::buildCausaResponse)
                .toList();
    }

    @Override
    @Transactional
    @CacheEvict(value = {"causaActiva", "causasHistorial", "historiasPublicas", "donacionesPublicas"}, allEntries = true)
    public CausaResponse create(CausaRequest request) {
        validateFechasYMeta(request);
        String slugNormalizado = normalizeSlug(request.getSlug());

        if (causaRepository.findBySlug(slugNormalizado).isPresent()) {
            throw new BusinessException("Ya existe una causa con el slug: " + slugNormalizado, HttpStatus.CONFLICT);
        }

        EstadoCausa targetEstado = request.getEstado() != null ? request.getEstado() : EstadoCausa.BORRADOR;
        assertSingleActiveCausa(targetEstado, null);

        Causa causa = causaMapper.toEntity(request);
        causa.setSlug(slugNormalizado);
        causa.setEstado(targetEstado);
        applyDefaults(causa, request);

        return buildCausaResponse(causaRepository.save(causa));
    }

    @Override
    @Transactional
    @CacheEvict(value = {"causaActiva", "causasHistorial", "historiasPublicas", "donacionesPublicas"}, allEntries = true)
    public CausaResponse update(Long id, CausaRequest request) {
        validateFechasYMeta(request);
        Causa existing = getCausaOrThrow(id);
        String slugNormalizado = normalizeSlug(request.getSlug());

        causaRepository.findBySlug(slugNormalizado)
                .filter(otra -> !otra.getId().equals(id))
                .ifPresent(otra -> {
                    throw new BusinessException(
                            "Ya existe una causa con el slug: " + slugNormalizado,
                            HttpStatus.CONFLICT);
                });

        EstadoCausa targetEstado = request.getEstado() != null ? request.getEstado() : existing.getEstado();
        assertSingleActiveCausa(targetEstado, existing.getEstado());

        existing.setSlug(slugNormalizado);
        existing.setEtiquetaMes(request.getEtiquetaMes());
        existing.setNombreBeneficiario(request.getNombreBeneficiario());
        existing.setUbicacion(request.getUbicacion());
        existing.setTitular(request.getTitular());
        existing.setResumenCorto(request.getResumenCorto());
        existing.setResumenMeta(request.getResumenMeta());
        existing.setHistoriaParrafos(request.getHistoriaParrafos());
        existing.setDesgloseMeta(causaMapper.toItemEntityList(request.getDesgloseMeta()));
        existing.setUrlImagenPortada(request.getUrlImagenPortada());
        existing.setMetaSoles(request.getMetaSoles().setScale(2, RoundingMode.HALF_UP));
        existing.setEstado(targetEstado);
        existing.setEtiquetaResultado(request.getEtiquetaResultado());
        existing.setStreamerBio(request.getStreamerBio());
        existing.setIniciaEn(request.getIniciaEn());
        existing.setFinalizaEn(request.getFinalizaEn());
        applyDefaults(existing, request);

        return buildCausaResponse(causaRepository.save(existing));
    }

    @Override
    @Transactional
    @CacheEvict(value = {"causaActiva", "causasHistorial", "historiasPublicas", "donacionesPublicas"}, allEntries = true)
    public CausaResponse updateEstado(Long id, CausaEstadoRequest request) {
        Causa existing = getCausaOrThrow(id);
        assertSingleActiveCausa(request.getEstado(), existing.getEstado());
        existing.setEstado(request.getEstado());
        return buildCausaResponse(causaRepository.save(existing));
    }

    @Override
    @Transactional
    @CacheEvict(value = {"causaActiva", "causasHistorial", "historiasPublicas", "donacionesPublicas"}, allEntries = true)
    public void delete(Long id) {
        Causa existing = getCausaOrThrow(id);
        if (donacionRepository.existsByCausaId(id)) {
            throw new BusinessException(
                    "No se puede eliminar la causa porque tiene donaciones asociadas; use el estado ARCHIVADA",
                    HttpStatus.CONFLICT);
        }
        causaRepository.delete(existing);
    }

    private CausaResponse buildCausaResponse(Causa causa) {
        BigDecimal inicial = causa.getRecaudadoInicialPen() != null
                ? causa.getRecaudadoInicialPen()
                : BigDecimal.ZERO;
        BigDecimal donacionesCompletadas = donacionRepository.sumMontoEquivalentePenByCausaIdAndEstado(
                causa.getId(), EstadoDonacion.COMPLETADA);
        if (donacionesCompletadas == null) {
            donacionesCompletadas = BigDecimal.ZERO;
        }
        BigDecimal recaudadoBruto = inicial.add(donacionesCompletadas).setScale(2, RoundingMode.HALF_UP);
        long cantidadDonaciones = donacionRepository.countByCausaIdAndEstado(causa.getId(), EstadoDonacion.COMPLETADA);

        CausaResponse response = causaMapper.toResponse(causa);
        response.setRecaudadoBrutoSoles(recaudadoBruto);
        response.setRecaudadoNetoSoles(recaudadoBruto);
        response.setCantidadDonaciones(cantidadDonaciones);
        return response;
    }

    private void validateFechasYMeta(CausaRequest request) {
        if (request.getFinalizaEn().isBefore(request.getIniciaEn())) {
            throw new BusinessException("La fecha de finalización debe ser mayor o igual a la fecha de inicio");
        }
        if (request.getMetaSoles().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessException("La meta en soles debe ser mayor a 0");
        }
        if (request.getRecaudadoInicialPen() != null
                && request.getRecaudadoInicialPen().compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("El recaudado inicial no puede ser negativo");
        }
    }

    private void assertSingleActiveCausa(EstadoCausa targetEstado, EstadoCausa currentEstado) {
        if (targetEstado == EstadoCausa.ACTIVA && currentEstado != EstadoCausa.ACTIVA
                && causaRepository.existsByEstado(EstadoCausa.ACTIVA)) {
            throw new BusinessException(
                    "Ya existe una causa en estado ACTIVA; cierre o archive la causa vigente antes de activar otra",
                    HttpStatus.CONFLICT);
        }
    }

    private void applyDefaults(Causa causa, CausaRequest request) {
        BigDecimal inicial = request.getRecaudadoInicialPen() != null
                ? request.getRecaudadoInicialPen()
                : BigDecimal.ZERO;
        causa.setRecaudadoInicialPen(inicial.setScale(2, RoundingMode.HALF_UP));
        causa.setMetaSoles(request.getMetaSoles().setScale(2, RoundingMode.HALF_UP));
        causa.setStreamerNombre(isBlank(request.getStreamerNombre())
                ? DEFAULT_STREAMER_NOMBRE
                : request.getStreamerNombre().trim());
        causa.setStreamerHandle(isBlank(request.getStreamerHandle())
                ? DEFAULT_STREAMER_HANDLE
                : request.getStreamerHandle().trim());
    }

    private Causa getCausaOrThrow(Long id) {
        return causaRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Causa no encontrada con id: " + id));
    }

    private String normalizeSlug(String slug) {
        return slug.trim().toLowerCase();
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
