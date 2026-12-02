package com.alegrateperu.backend.service;

import com.alegrateperu.backend.dto.ReclamacionCreateRequest;
import com.alegrateperu.backend.dto.ReclamacionResponse;
import com.alegrateperu.backend.dto.ReclamacionRespuestaRequest;
import com.alegrateperu.backend.entity.enums.EstadoReclamo;

import java.util.List;

public interface ReclamacionService {

    ReclamacionResponse create(ReclamacionCreateRequest request);

    List<ReclamacionResponse> findAll(EstadoReclamo estado);

    ReclamacionResponse responder(Long id, ReclamacionRespuestaRequest request);
}
