package com.alegrateperu.backend.controller;

import com.alegrateperu.backend.dto.PerfilRequest;
import com.alegrateperu.backend.dto.PerfilResponse;
import com.alegrateperu.backend.service.PerfilService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
@RequestMapping("/api/perfiles")
@RequiredArgsConstructor
@SecurityRequirement(name = "BearerAuth")
@Tag(name = "Perfiles", description = "CRUD de perfiles de usuario")
public class PerfilController {

    private final PerfilService perfilService;

    @GetMapping
    @Operation(summary = "Listar perfiles")
    public ResponseEntity<List<PerfilResponse>> findAll() {
        return ResponseEntity.ok(perfilService.findAll());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener perfil por ID")
    public ResponseEntity<PerfilResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(perfilService.findById(id));
    }

    @PostMapping
    @Operation(summary = "Crear perfil")
    public ResponseEntity<PerfilResponse> create(@Valid @RequestBody PerfilRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(perfilService.create(request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar perfil")
    public ResponseEntity<PerfilResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody PerfilRequest request
    ) {
        return ResponseEntity.ok(perfilService.update(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar perfil")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        perfilService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
