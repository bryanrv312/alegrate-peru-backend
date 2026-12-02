package com.alegrateperu.backend.controller;

import com.alegrateperu.backend.dto.HistoriaCausaRequest;
import com.alegrateperu.backend.dto.HistoriaCausaResponse;
import com.alegrateperu.backend.service.HistoriaSocialService;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/causas/{causaId}/historias")
@RequiredArgsConstructor
@Tag(name = "Historias Sociales", description = "Avances en vivo y multimedia por causa")
public class HistoriaSocialController {

    private final HistoriaSocialService historiaSocialService;

    @GetMapping
    @Operation(summary = "Listar historias públicas de una causa", description = "Endpoint público con historias activas ordenadas ascendentemente")
    public ResponseEntity<List<HistoriaCausaResponse>> findPublicByCausa(@PathVariable Long causaId) {
        return ResponseEntity.ok(historiaSocialService.findPublicByCausa(causaId));
    }

    @GetMapping("/admin")
    @SecurityRequirement(name = "BearerAuth")
    @PreAuthorize("hasAuthority('SUPERADMIN')")
    @Operation(summary = "Listar todas las historias de una causa (SUPERADMIN)")
    public ResponseEntity<List<HistoriaCausaResponse>> findAllByCausa(@PathVariable Long causaId) {
        return ResponseEntity.ok(historiaSocialService.findAllByCausa(causaId));
    }

    @PostMapping
    @SecurityRequirement(name = "BearerAuth")
    @PreAuthorize("hasAuthority('SUPERADMIN')")
    @Operation(summary = "Crear historia social (SUPERADMIN)")
    public ResponseEntity<HistoriaCausaResponse> create(
            @PathVariable Long causaId,
            @Valid @RequestBody HistoriaCausaRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(historiaSocialService.create(causaId, request));
    }

    @PutMapping("/{historiaId}")
    @SecurityRequirement(name = "BearerAuth")
    @PreAuthorize("hasAuthority('SUPERADMIN')")
    @Operation(summary = "Actualizar historia social (SUPERADMIN)")
    public ResponseEntity<HistoriaCausaResponse> update(
            @PathVariable Long causaId,
            @PathVariable Long historiaId,
            @Valid @RequestBody HistoriaCausaRequest request
    ) {
        return ResponseEntity.ok(historiaSocialService.update(causaId, historiaId, request));
    }

    @DeleteMapping("/{historiaId}")
    @SecurityRequirement(name = "BearerAuth")
    @PreAuthorize("hasAuthority('SUPERADMIN')")
    @Operation(summary = "Eliminar historia social (SUPERADMIN)")
    public ResponseEntity<Void> delete(
            @PathVariable Long causaId,
            @PathVariable Long historiaId
    ) {
        historiaSocialService.delete(causaId, historiaId);
        return ResponseEntity.noContent().build();
    }
}
