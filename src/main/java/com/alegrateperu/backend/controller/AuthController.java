package com.alegrateperu.backend.controller;

import com.alegrateperu.backend.dto.AuthResponse;
import com.alegrateperu.backend.dto.GoogleAuthRequest;
import com.alegrateperu.backend.dto.LoginRequest;
import com.alegrateperu.backend.dto.RegisterRequest;
import com.alegrateperu.backend.dto.SupabaseAuthRequest;
import com.alegrateperu.backend.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "Autenticación", description = "Endpoints públicos para registro e inicio de sesión")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @Operation(summary = "Registrar nuevo usuario", description = "Registra un usuario asignándole obligatoriamente el perfil USUARIO")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Iniciar sesión", description = "Autentica credenciales y devuelve un token JWT")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/google")
    @Operation(summary = "Continuar con Google", description = "Valida credenciales OAuth de Google, registra si no existe con perfil USUARIO y emite JWT")
    public ResponseEntity<AuthResponse> loginWithGoogle(@RequestBody GoogleAuthRequest request) {
        return ResponseEntity.ok(authService.loginWithGoogle(request));
    }

    @PostMapping("/supabase")
    @Operation(summary = "Autenticar con sesión de Supabase", description = "Valida un access_token confirmado en Supabase Auth, registra si no existe con perfil USUARIO y emite JWT")
    public ResponseEntity<AuthResponse> loginWithSupabase(@Valid @RequestBody SupabaseAuthRequest request) {
        return ResponseEntity.ok(authService.loginWithSupabase(request));
    }

    @GetMapping("/exists")
    @Operation(summary = "Verificar si un correo está registrado", description = "Comprueba si un correo electrónico ya está asociado a una cuenta")
    public ResponseEntity<Map<String, Boolean>> checkEmailExists(@RequestParam String email) {
        return ResponseEntity.ok(Map.of("exists", authService.emailExists(email)));
    }
}
