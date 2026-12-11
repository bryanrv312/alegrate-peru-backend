package com.alegrateperu.backend.service;

import com.alegrateperu.backend.dto.VisitaCreateRequest;
import com.alegrateperu.backend.dto.VisitaResumenResponse;

import java.time.LocalDate;

public interface VisitaService {

    void registrar(VisitaCreateRequest request);

    VisitaResumenResponse obtenerResumen(LocalDate desde, LocalDate hasta, String ruta);
}
