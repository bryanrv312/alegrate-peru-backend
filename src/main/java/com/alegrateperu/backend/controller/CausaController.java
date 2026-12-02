package com.alegrateperu.backend.controller;

import com.alegrateperu.backend.dto.CausaEstadoRequest;
import com.alegrateperu.backend.dto.CausaRequest;
import com.alegrateperu.backend.dto.CausaResponse;
import com.alegrateperu.backend.service.CausaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/causas")
@RequiredArgsConstructor
@Tag(name = "Causas", description = "Gestión y consulta de causas del mes")
public class CausaController {

    private final CausaService causaService;

    @GetMapping("/activa")
    @Operation(summary = "Obtener causa activa", description = "Endpoint público con montos reales calculados desde donaciones completadas")
    public ResponseEntity<CausaResponse> getCausaActiva() {
        return ResponseEntity.ok(causaService.getCausaActiva());
    }

    @GetMapping("/historial")
    @Operation(summary = "Listar historial de causas", description = "Endpoint público de causas completadas o archivadas")
    public ResponseEntity<List<CausaResponse>> getHistorial() {
        return ResponseEntity.ok(causaService.getHistorial());
    }

    @GetMapping
    @SecurityRequirement(name = "BearerAuth")
    @PreAuthorize("hasAuthority('SUPERADMIN')")
    @Operation(summary = "Listar todas las causas (SUPERADMIN)")
    public ResponseEntity<List<CausaResponse>> findAll() {
        return ResponseEntity.ok(causaService.findAll());
    }

    @PostMapping
    @SecurityRequirement(name = "BearerAuth")
    @PreAuthorize("hasAuthority('SUPERADMIN')")
    @Operation(summary = "Crear causa (SUPERADMIN)")
    public ResponseEntity<CausaResponse> create(@Valid @RequestBody CausaRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(causaService.create(request));
    }

    @PutMapping("/{id}")
    @SecurityRequirement(name = "BearerAuth")
    @PreAuthorize("hasAuthority('SUPERADMIN')")
    @Operation(summary = "Actualizar causa (SUPERADMIN)")
    public ResponseEntity<CausaResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody CausaRequest request
    ) {
        return ResponseEntity.ok(causaService.update(id, request));
    }

    @PatchMapping("/{id}/estado")
    @SecurityRequirement(name = "BearerAuth")
    @PreAuthorize("hasAuthority('SUPERADMIN')")
    @Operation(summary = "Cambiar estado de causa (SUPERADMIN)")
    public ResponseEntity<CausaResponse> updateEstado(
            @PathVariable Long id,
            @Valid @RequestBody CausaEstadoRequest request
    ) {
        return ResponseEntity.ok(causaService.updateEstado(id, request));
    }

    @DeleteMapping("/{id}")
    @SecurityRequirement(name = "BearerAuth")
    @PreAuthorize("hasAuthority('SUPERADMIN')")
    @Operation(summary = "Eliminar causa (SUPERADMIN)")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        causaService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
