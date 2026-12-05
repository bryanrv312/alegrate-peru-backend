package com.alegrateperu.backend.controller;

import com.alegrateperu.backend.dto.DonacionCreateRequest;
import com.alegrateperu.backend.dto.DonacionEstadoRequest;
import com.alegrateperu.backend.dto.DonacionPublicResponse;
import com.alegrateperu.backend.dto.DonacionResponse;
import com.alegrateperu.backend.entity.enums.EstadoDonacion;
import com.alegrateperu.backend.service.DonacionService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Donaciones", description = "Registro, consulta pública, historial personal y gestión de donaciones")
public class DonacionController {

    private final DonacionService donacionService;

    @PostMapping("/donaciones")
    @Operation(summary = "Registrar donación", description = "Disponible para invitados y usuarios con perfil USUARIO; rechaza con 403 a ADMIN/SUPERADMIN")
    public ResponseEntity<DonacionResponse> create(@Valid @RequestBody DonacionCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(donacionService.create(request));
    }

    @GetMapping("/causas/{causaId}/donaciones")
    @Operation(summary = "Listar últimos aportes públicos por causa", description = "Retorna las últimas 20 donaciones completadas enmascarando donantes anónimos")
    public ResponseEntity<List<DonacionPublicResponse>> getPublicRecientesByCausa(@PathVariable Long causaId) {
        return ResponseEntity.ok(donacionService.getPublicRecientesByCausa(causaId));
    }

    @GetMapping("/donaciones/mias")
    @SecurityRequirement(name = "BearerAuth")
    @PreAuthorize("hasAuthority('USUARIO')")
    @Operation(summary = "Listar mis donaciones (USUARIO)")
    public ResponseEntity<List<DonacionResponse>> getMisDonaciones() {
        return ResponseEntity.ok(donacionService.getMisDonaciones());
    }

    @GetMapping("/donaciones/admin")
    @SecurityRequirement(name = "BearerAuth")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'SUPERADMIN')")
    @Operation(summary = "Listar donaciones para gestión (ADMIN / SUPERADMIN)")
    public ResponseEntity<List<DonacionResponse>> getAdminDonaciones(
            @RequestParam(required = false) Long usuarioId,
            @RequestParam(required = false) Long causaId,
            @RequestParam(required = false) EstadoDonacion estado
    ) {
        return ResponseEntity.ok(donacionService.getAdminDonaciones(usuarioId, causaId, estado));
    }

    @PatchMapping("/donaciones/{id}/estado")
    @SecurityRequirement(name = "BearerAuth")
    @PreAuthorize("hasAnyAuthority('ADMIN', 'SUPERADMIN')")
    @Operation(summary = "Actualizar estado de donación (ADMIN / SUPERADMIN)")
    public ResponseEntity<DonacionResponse> updateEstado(
            @PathVariable Long id,
            @Valid @RequestBody DonacionEstadoRequest request
    ) {
        return ResponseEntity.ok(donacionService.updateEstado(id, request));
    }
}
