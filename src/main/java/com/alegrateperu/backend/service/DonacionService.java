package com.alegrateperu.backend.service;

import com.alegrateperu.backend.dto.DonacionCreateRequest;
import com.alegrateperu.backend.dto.DonacionEstadoRequest;
import com.alegrateperu.backend.dto.DonacionPublicResponse;
import com.alegrateperu.backend.dto.DonacionResponse;
import com.alegrateperu.backend.entity.enums.EstadoDonacion;

import java.util.List;

public interface DonacionService {

    DonacionResponse create(DonacionCreateRequest request);

    List<DonacionPublicResponse> getPublicRecientesByCausa(Long causaId);

    List<DonacionResponse> getMisDonaciones();

    List<DonacionResponse> getAdminDonaciones(Long usuarioId, Long causaId, EstadoDonacion estado);

    DonacionResponse updateEstado(Long id, DonacionEstadoRequest request);
}
