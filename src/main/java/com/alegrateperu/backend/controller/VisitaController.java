package com.alegrateperu.backend.controller;

import com.alegrateperu.backend.dto.VisitaCreateRequest;
import com.alegrateperu.backend.dto.VisitaResumenResponse;
import com.alegrateperu.backend.service.VisitaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/visitas")
@RequiredArgsConstructor
@Tag(name = "Visitas", description = "Registro de analítica web y resumen de audiencia")
public class VisitaController {

    private final VisitaService visitaService;

    @PostMapping
    @Operation(summary = "Registrar visita web", description = "Endpoint público que registra navegación y asocia usuario si hay JWT válido")
    public ResponseEntity<Void> registrar(@Valid @RequestBody VisitaCreateRequest request) {
        visitaService.registrar(request);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/resumen")
    @SecurityRequirement(name = "BearerAuth")
    @PreAuthorize("hasAuthority('SUPERADMIN')")
    @Operation(summary = "Obtener resumen de visitas y audiencia (SUPERADMIN)")
    public ResponseEntity<VisitaResumenResponse> obtenerResumen(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate desde,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate hasta,
            @RequestParam(required = false) String ruta
    ) {
        return ResponseEntity.ok(visitaService.obtenerResumen(desde, hasta, ruta));
    }
}
