package com.alegrateperu.backend.service;

import com.alegrateperu.backend.dto.HistoriaCausaRequest;
import com.alegrateperu.backend.dto.HistoriaCausaResponse;

import java.util.List;

public interface HistoriaSocialService {

    List<HistoriaCausaResponse> findPublicByCausa(Long causaId);

    List<HistoriaCausaResponse> findAllByCausa(Long causaId);

    HistoriaCausaResponse create(Long causaId, HistoriaCausaRequest request);

    HistoriaCausaResponse update(Long causaId, Long historiaId, HistoriaCausaRequest request);

    void delete(Long causaId, Long historiaId);
}
