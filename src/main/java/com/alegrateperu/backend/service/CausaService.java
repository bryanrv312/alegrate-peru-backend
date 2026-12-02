package com.alegrateperu.backend.service;

import com.alegrateperu.backend.dto.CausaEstadoRequest;
import com.alegrateperu.backend.dto.CausaRequest;
import com.alegrateperu.backend.dto.CausaResponse;

import java.util.List;

public interface CausaService {

    CausaResponse getCausaActiva();

    List<CausaResponse> getHistorial();

    List<CausaResponse> findAll();

    CausaResponse create(CausaRequest request);

    CausaResponse update(Long id, CausaRequest request);

    CausaResponse updateEstado(Long id, CausaEstadoRequest request);

    void delete(Long id);
}
