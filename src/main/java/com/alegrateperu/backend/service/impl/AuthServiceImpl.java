package com.alegrateperu.backend.service.impl;

import com.alegrateperu.backend.dto.AuthResponse;
import com.alegrateperu.backend.dto.GoogleAuthRequest;
import com.alegrateperu.backend.dto.LoginRequest;
import com.alegrateperu.backend.dto.RegisterRequest;
import com.alegrateperu.backend.dto.SupabaseAuthRequest;
import com.alegrateperu.backend.entity.Perfil;
import com.alegrateperu.backend.entity.Usuario;
import com.alegrateperu.backend.exception.BusinessException;
import com.alegrateperu.backend.exception.ResourceNotFoundException;
import com.alegrateperu.backend.repository.PerfilRepository;
import com.alegrateperu.backend.repository.UsuarioRepository;
import com.alegrateperu.backend.security.GoogleTokenVerifier;
import com.alegrateperu.backend.security.JwtService;
import com.alegrateperu.backend.security.SupabaseTokenVerifier;
import com.alegrateperu.backend.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final String DEFAULT_PERFIL_NOMBRE = "USUARIO";

    private final UsuarioRepository usuarioRepository;
    private final PerfilRepository perfilRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final GoogleTokenVerifier googleTokenVerifier;
    private final SupabaseTokenVerifier supabaseTokenVerifier;

    /**
     * Registra un nuevo usuario asignándole obligatoriamente el perfil fijo USUARIO.
     */
    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("El email ya se encuentra registrado", HttpStatus.CONFLICT);
        }

        Perfil perfil = resolveDefaultUsuarioPerfil();
        if (!Boolean.TRUE.equals(perfil.getActivo())) {
            throw new BusinessException("El perfil USUARIO no está activo");
        }

        Usuario usuario = Usuario.builder()
                .nombre(request.getNombre())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .activo(true)
                .perfil(perfil)
                .build();

        Usuario savedUsuario = usuarioRepository.save(usuario);
        String jwtToken = jwtService.generateToken(savedUsuario);

        return buildAuthResponse(savedUsuario, jwtToken);
    }

    /**
     * Autentica las credenciales del usuario y retorna un token JWT válido.
     */
    @Override
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        Usuario usuario = usuarioRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con email: " + request.getEmail()));

        String jwtToken = jwtService.generateToken(usuario);
        return buildAuthResponse(usuario, jwtToken);
    }

    /**
     * Valida credenciales OAuth de Google, crea la cuenta si es la primera vez y emite un JWT propio.
     */
    @Override
    @Transactional
    public AuthResponse loginWithGoogle(GoogleAuthRequest request) {
        GoogleTokenVerifier.GoogleUserInfo googleUser = googleTokenVerifier.verify(request);
        return issueExternalUserToken(googleUser.email(), googleUser.name());
    }

    /**
     * Valida una sesión verificada de Supabase Auth (OTP confirmado o OAuth) y emite un JWT propio.
     */
    @Override
    @Transactional
    public AuthResponse loginWithSupabase(SupabaseAuthRequest request) {
        SupabaseTokenVerifier.SupabaseUserInfo supabaseUser =
                supabaseTokenVerifier.verify(request.getAccessToken(), request.getNombre());
        return issueExternalUserToken(supabaseUser.email(), supabaseUser.name());
    }

    @Override
    @Transactional(readOnly = true)
    public boolean emailExists(String email) {
        if (email == null || email.isBlank()) {
            return false;
        }
        return usuarioRepository.existsByEmail(email.trim().toLowerCase());
    }

    private AuthResponse issueExternalUserToken(String email, String name) {
        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseGet(() -> {
                    Perfil perfil = resolveDefaultUsuarioPerfil();
                    if (!Boolean.TRUE.equals(perfil.getActivo())) {
                        throw new BusinessException("El perfil USUARIO no está activo");
                    }
                    String randomSecret = UUID.randomUUID().toString() + UUID.randomUUID();
                    Usuario nuevo = Usuario.builder()
                            .nombre(name)
                            .email(email)
                            .password(passwordEncoder.encode(randomSecret))
                            .activo(true)
                            .perfil(perfil)
                            .build();
                    return usuarioRepository.save(nuevo);
                });

        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new BusinessException("Tu cuenta está desactivada.", HttpStatus.FORBIDDEN);
        }

        String jwtToken = jwtService.generateToken(usuario);
        return buildAuthResponse(usuario, jwtToken);
    }

    private Perfil resolveDefaultUsuarioPerfil() {
        return perfilRepository.findByNombre(DEFAULT_PERFIL_NOMBRE)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Perfil no encontrado con nombre: " + DEFAULT_PERFIL_NOMBRE));
    }

    private AuthResponse buildAuthResponse(Usuario usuario, String jwtToken) {
        return AuthResponse.builder()
                .token(jwtToken)
                .id(usuario.getId())
                .nombre(usuario.getNombre())
                .email(usuario.getEmail())
                .perfil(usuario.getPerfil() != null ? usuario.getPerfil().getNombre() : null)
                .build();
    }
}
