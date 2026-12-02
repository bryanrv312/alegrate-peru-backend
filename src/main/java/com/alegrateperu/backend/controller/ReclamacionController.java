package com.alegrateperu.backend.controller;

import com.alegrateperu.backend.dto.ReclamacionCreateRequest;
import com.alegrateperu.backend.dto.ReclamacionResponse;
import com.alegrateperu.backend.dto.ReclamacionRespuestaRequest;
import com.alegrateperu.backend.entity.enums.EstadoReclamo;
import com.alegrateperu.backend.service.ReclamacionService;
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
@RequestMapping("/api/reclamaciones")
@RequiredArgsConstructor
@Tag(name = "Libro de Reclamaciones", description = "Registro público y atención administrativa de reclamos y quejas")
public class ReclamacionController {

    private final ReclamacionService reclamacionService;

    @PostMapping
    @Operation(summary = "Registrar hoja de reclamación", description = "Endpoint público que genera código único LR-YYYY-XXXXXX y fecha límite a 15 días hábiles")
    public ResponseEntity<ReclamacionResponse> create(@Valid @RequestBody ReclamacionCreateRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(reclamacionService.create(request));
    }

    @GetMapping
    @SecurityRequirement(name = "BearerAuth")
    @PreAuthorize("hasAuthority('SUPERADMIN')")
    @Operation(summary = "Listar reclamaciones (SUPERADMIN)")
    public ResponseEntity<List<ReclamacionResponse>> findAll(
            @RequestParam(required = false) EstadoReclamo estado
    ) {
        return ResponseEntity.ok(reclamacionService.findAll(estado));
    }

    @PatchMapping("/{id}/responder")
    @SecurityRequirement(name = "BearerAuth")
    @PreAuthorize("hasAuthority('SUPERADMIN')")
    @Operation(summary = "Responder reclamación (SUPERADMIN)")
    public ResponseEntity<ReclamacionResponse> responder(
            @PathVariable Long id,
            @Valid @RequestBody ReclamacionRespuestaRequest request
    ) {
        return ResponseEntity.ok(reclamacionService.responder(id, request));
    }
}
