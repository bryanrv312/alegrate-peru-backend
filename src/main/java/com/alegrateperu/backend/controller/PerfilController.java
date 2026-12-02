package com.alegrateperu.backend.controller;

import com.alegrateperu.backend.dto.PerfilResponse;
import com.alegrateperu.backend.service.PerfilService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/perfiles")
@RequiredArgsConstructor
@SecurityRequirement(name = "BearerAuth")
@PreAuthorize("hasAnyAuthority('ADMIN', 'SUPERADMIN')")
@Tag(name = "Perfiles", description = "Consulta de perfiles fijos del sistema (solo lectura)")
public class PerfilController {

    private final PerfilService perfilService;

    @GetMapping
    @Operation(summary = "Listar perfiles disponibles", description = "Retorna los perfiles disponibles excluyendo SUPERADMIN")
    public ResponseEntity<List<PerfilResponse>> findAll() {
        return ResponseEntity.ok(perfilService.findAll());
    }
}
