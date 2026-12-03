package com.alegrateperu.backend.service.impl;

import com.alegrateperu.backend.dto.HistoriaCausaRequest;
import com.alegrateperu.backend.dto.HistoriaCausaResponse;
import com.alegrateperu.backend.entity.Causa;
import com.alegrateperu.backend.entity.HistoriaSocial;
import com.alegrateperu.backend.exception.ResourceNotFoundException;
import com.alegrateperu.backend.mapper.HistoriaSocialMapper;
import com.alegrateperu.backend.repository.CausaRepository;
import com.alegrateperu.backend.repository.HistoriaSocialRepository;
import com.alegrateperu.backend.service.HistoriaSocialService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class HistoriaSocialServiceImpl implements HistoriaSocialService {

    private final HistoriaSocialRepository historiaSocialRepository;
    private final CausaRepository causaRepository;
    private final HistoriaSocialMapper historiaSocialMapper;

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "historiasPublicas", key = "#causaId")
    public List<HistoriaCausaResponse> findPublicByCausa(Long causaId) {
        ensureCausaExists(causaId);
        return historiaSocialMapper.toResponseList(
                historiaSocialRepository.findByCausaIdAndActivoTrueOrderByOrdenAsc(causaId)
        );
    }

    @Override
    @Transactional(readOnly = true)
    public List<HistoriaCausaResponse> findAllByCausa(Long causaId) {
        ensureCausaExists(causaId);
        return historiaSocialMapper.toResponseList(
                historiaSocialRepository.findByCausaIdOrderByOrdenAsc(causaId)
        );
    }

    @Override
    @Transactional
    @CacheEvict(value = "historiasPublicas", allEntries = true)
    public HistoriaCausaResponse create(Long causaId, HistoriaCausaRequest request) {
        Causa causa = getCausaOrThrow(causaId);

        HistoriaSocial historia = historiaSocialMapper.toEntity(request);
        historia.setCausa(causa);
        if (historia.getOrden() == null) {
            historia.setOrden(1);
        }
        if (historia.getActivo() == null) {
            historia.setActivo(true);
        }
        if (historia.getPublicadoEn() == null) {
            historia.setPublicadoEn(LocalDateTime.now());
        }

        return historiaSocialMapper.toResponse(historiaSocialRepository.save(historia));
    }

    @Override
    @Transactional
    @CacheEvict(value = "historiasPublicas", allEntries = true)
    public HistoriaCausaResponse update(Long causaId, Long historiaId, HistoriaCausaRequest request) {
        HistoriaSocial existing = getHistoriaByCausaOrThrow(causaId, historiaId);

        existing.setPlataforma(request.getPlataforma());
        existing.setTitulo(request.getTitulo());
        existing.setDescripcion(request.getDescripcion());
        existing.setEtiquetaDuracion(request.getEtiquetaDuracion());
        existing.setEtiquetaDestacada(request.getEtiquetaDestacada());
        existing.setUrlExterna(request.getUrlExterna());
        existing.setUrlMultimedia(request.getUrlMultimedia());
        existing.setUrlMiniatura(request.getUrlMiniatura());
        existing.setEtiquetaVistas(request.getEtiquetaVistas());

        if (request.getOrden() != null) {
            existing.setOrden(request.getOrden());
        }
        if (request.getPublicadoEn() != null) {
            existing.setPublicadoEn(request.getPublicadoEn());
        }
        if (request.getActivo() != null) {
            existing.setActivo(request.getActivo());
        }

        return historiaSocialMapper.toResponse(historiaSocialRepository.save(existing));
    }

    @Override
    @Transactional
    @CacheEvict(value = "historiasPublicas", allEntries = true)
    public void delete(Long causaId, Long historiaId) {
        HistoriaSocial existing = getHistoriaByCausaOrThrow(causaId, historiaId);
        historiaSocialRepository.delete(existing);
    }

    private void ensureCausaExists(Long causaId) {
        if (!causaRepository.existsById(causaId)) {
            throw new ResourceNotFoundException("Causa no encontrada con id: " + causaId);
        }
    }

    private Causa getCausaOrThrow(Long causaId) {
        return causaRepository.findById(causaId)
                .orElseThrow(() -> new ResourceNotFoundException("Causa no encontrada con id: " + causaId));
    }

    private HistoriaSocial getHistoriaByCausaOrThrow(Long causaId, Long historiaId) {
        ensureCausaExists(causaId);
        HistoriaSocial historia = historiaSocialRepository.findById(historiaId)
                .orElseThrow(() -> new ResourceNotFoundException("Historia social no encontrada con id: " + historiaId));

        if (!historia.getCausa().getId().equals(causaId)) {
            throw new ResourceNotFoundException("La historia social no pertenece a la causa con id: " + causaId);
        }
        return historia;
    }
}
