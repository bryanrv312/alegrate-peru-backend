package com.alegrateperu.backend.service.impl;

import com.alegrateperu.backend.dto.AuthResponse;
import com.alegrateperu.backend.dto.LoginRequest;
import com.alegrateperu.backend.dto.RegisterRequest;
import com.alegrateperu.backend.entity.Perfil;
import com.alegrateperu.backend.entity.Usuario;
import com.alegrateperu.backend.exception.BusinessException;
import com.alegrateperu.backend.exception.ResourceNotFoundException;
import com.alegrateperu.backend.repository.PerfilRepository;
import com.alegrateperu.backend.repository.UsuarioRepository;
import com.alegrateperu.backend.security.JwtService;
import com.alegrateperu.backend.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private static final String DEFAULT_PERFIL_NOMBRE = "USUARIO";

    private final UsuarioRepository usuarioRepository;
    private final PerfilRepository perfilRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;

    /**
     * Registra un nuevo usuario asignándole el perfil indicado o USUARIO por defecto.
     */
    @Override
    @Transactional
    public AuthResponse register(RegisterRequest request) {
        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("El email ya se encuentra registrado", HttpStatus.CONFLICT);
        }

        Perfil perfil = resolvePerfil(request);
        if (!Boolean.TRUE.equals(perfil.getActivo())) {
            throw new BusinessException("El perfil seleccionado no está activo");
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

    private Perfil resolvePerfil(RegisterRequest request) {
        if (request.getIdPerfil() != null) {
            return perfilRepository.findById(request.getIdPerfil())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Perfil no encontrado con id: " + request.getIdPerfil()));
        }

        String perfilNombre = (request.getPerfil() != null && !request.getPerfil().isBlank())
                ? request.getPerfil().trim().toUpperCase()
                : DEFAULT_PERFIL_NOMBRE;

        return perfilRepository.findByNombre(perfilNombre)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Perfil no encontrado con nombre: " + perfilNombre));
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
