package com.alegrateperu.backend.service;

import com.alegrateperu.backend.dto.AuthResponse;
import com.alegrateperu.backend.dto.LoginRequest;
import com.alegrateperu.backend.dto.RegisterRequest;
import com.alegrateperu.backend.entity.Perfil;
import com.alegrateperu.backend.entity.Usuario;
import com.alegrateperu.backend.exception.BusinessException;
import com.alegrateperu.backend.repository.PerfilRepository;
import com.alegrateperu.backend.repository.UsuarioRepository;
import com.alegrateperu.backend.security.JwtService;
import com.alegrateperu.backend.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PerfilRepository perfilRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void registerAssignsDefaultUsuarioPerfilWhenNotProvided() {
        RegisterRequest request = RegisterRequest.builder()
                .nombre("Ana")
                .email("ana@example.com")
                .password("secret123")
                .build();

        Perfil perfilUsuario = Perfil.builder().id(2L).nombre("USUARIO").activo(true).build();
        Usuario savedUsuario = Usuario.builder()
                .id(10L)
                .nombre("Ana")
                .email("ana@example.com")
                .password("encoded")
                .activo(true)
                .perfil(perfilUsuario)
                .build();

        when(usuarioRepository.existsByEmail("ana@example.com")).thenReturn(false);
        when(perfilRepository.findByNombre("USUARIO")).thenReturn(Optional.of(perfilUsuario));
        when(passwordEncoder.encode("secret123")).thenReturn("encoded");
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(savedUsuario);
        when(jwtService.generateToken(savedUsuario)).thenReturn("jwt-token");

        AuthResponse response = authService.register(request);

        assertEquals("jwt-token", response.getToken());
        assertEquals("Bearer", response.getTipo());
        assertEquals("USUARIO", response.getPerfil());
        assertEquals("ana@example.com", response.getEmail());
    }

    @Test
    void registerThrowsWhenEmailAlreadyExists() {
        RegisterRequest request = RegisterRequest.builder()
                .nombre("Ana")
                .email("ana@example.com")
                .password("secret123")
                .build();

        when(usuarioRepository.existsByEmail("ana@example.com")).thenReturn(true);

        assertThrows(BusinessException.class, () -> authService.register(request));
    }

    @Test
    void loginAuthenticatesAndReturnsJwt() {
        LoginRequest request = new LoginRequest("ana@example.com", "secret123");
        Perfil perfil = Perfil.builder().id(1L).nombre("ADMIN").activo(true).build();
        Usuario usuario = Usuario.builder()
                .id(1L)
                .nombre("Ana")
                .email("ana@example.com")
                .password("encoded")
                .activo(true)
                .perfil(perfil)
                .build();

        when(usuarioRepository.findByEmail("ana@example.com")).thenReturn(Optional.of(usuario));
        when(jwtService.generateToken(usuario)).thenReturn("jwt-token");

        AuthResponse response = authService.login(request);

        verify(authenticationManager).authenticate(any(UsernamePasswordAuthenticationToken.class));
        assertEquals("jwt-token", response.getToken());
        assertEquals("ADMIN", response.getPerfil());
    }
}
