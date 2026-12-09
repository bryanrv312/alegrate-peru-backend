package com.alegrateperu.backend.service;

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
import com.alegrateperu.backend.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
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

    @Mock
    private GoogleTokenVerifier googleTokenVerifier;

    @Mock
    private SupabaseTokenVerifier supabaseTokenVerifier;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void registerAssignsFixedUsuarioPerfilAndNeverQueriesOtherRoles() {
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

        ArgumentCaptor<Usuario> usuarioCaptor = ArgumentCaptor.forClass(Usuario.class);
        verify(usuarioRepository).save(usuarioCaptor.capture());
        assertEquals("USUARIO", usuarioCaptor.getValue().getPerfil().getNombre());

        verify(perfilRepository).findByNombre("USUARIO");
        verify(perfilRepository, never()).findById(anyLong());
        verify(perfilRepository, never()).findByNombre("ADMIN");
        verify(perfilRepository, never()).findByNombre("SUPERADMIN");

        assertEquals("jwt-token", response.getToken());
        assertEquals("Bearer", response.getTipo());
        assertEquals("USUARIO", response.getPerfil());
        assertEquals("ana@example.com", response.getEmail());
    }

    @Test
    void registerThrowsConflictWhenEmailAlreadyExists() {
        RegisterRequest request = RegisterRequest.builder()
                .nombre("Ana")
                .email("ana@example.com")
                .password("secret123")
                .build();

        when(usuarioRepository.existsByEmail("ana@example.com")).thenReturn(true);

        BusinessException exception = assertThrows(BusinessException.class, () -> authService.register(request));
        assertEquals(HttpStatus.CONFLICT, exception.getStatus());
        verifyNoInteractions(perfilRepository);
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void registerThrowsWhenUsuarioPerfilIsInactive() {
        RegisterRequest request = RegisterRequest.builder()
                .nombre("Ana")
                .email("ana@example.com")
                .password("secret123")
                .build();

        Perfil perfilInactivo = Perfil.builder().id(2L).nombre("USUARIO").activo(false).build();
        when(usuarioRepository.existsByEmail("ana@example.com")).thenReturn(false);
        when(perfilRepository.findByNombre("USUARIO")).thenReturn(Optional.of(perfilInactivo));

        assertThrows(BusinessException.class, () -> authService.register(request));
        verify(usuarioRepository, never()).save(any());
    }

    @Test
    void registerThrowsWhenUsuarioPerfilDoesNotExist() {
        RegisterRequest request = RegisterRequest.builder()
                .nombre("Ana")
                .email("ana@example.com")
                .password("secret123")
                .build();

        when(usuarioRepository.existsByEmail("ana@example.com")).thenReturn(false);
        when(perfilRepository.findByNombre("USUARIO")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> authService.register(request));
        verify(usuarioRepository, never()).save(any());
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

    @Test
    void loginWithGoogleRejectsDisabledAccount() {
        Perfil perfil = Perfil.builder().id(2L).nombre("USUARIO").activo(true).build();
        Usuario disabledUser = Usuario.builder()
                .id(7L)
                .nombre("Inactivo")
                .email("off@gmail.com")
                .password("encoded")
                .activo(false)
                .perfil(perfil)
                .build();

        when(googleTokenVerifier.verify(any())).thenReturn(
                new GoogleTokenVerifier.GoogleUserInfo("off@gmail.com", "Inactivo", "sub-off")
        );
        when(usuarioRepository.findByEmail("off@gmail.com")).thenReturn(Optional.of(disabledUser));

        BusinessException ex = assertThrows(
                BusinessException.class,
                () -> authService.loginWithGoogle(GoogleAuthRequest.builder().accessToken("tok").build())
        );
        assertEquals(HttpStatus.FORBIDDEN, ex.getStatus());
        verify(jwtService, never()).generateToken(any());
    }

    @Test
    void loginWithSupabaseCreatesUsuarioAndReturnsJwt() {
        Perfil perfil = Perfil.builder().id(2L).nombre("USUARIO").activo(true).build();
        Usuario savedUser = Usuario.builder()
                .id(31L)
                .nombre("Lucia Verificada")
                .email("lucia@alegrateperu.com")
                .password("encoded")
                .activo(true)
                .perfil(perfil)
                .build();

        when(supabaseTokenVerifier.verify("supa-token", "Lucia Verificada"))
                .thenReturn(new SupabaseTokenVerifier.SupabaseUserInfo("lucia@alegrateperu.com", "Lucia Verificada"));
        when(usuarioRepository.findByEmail("lucia@alegrateperu.com")).thenReturn(Optional.empty());
        when(perfilRepository.findByNombre("USUARIO")).thenReturn(Optional.of(perfil));
        when(passwordEncoder.encode(any())).thenReturn("encoded");
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(savedUser);
        when(jwtService.generateToken(savedUser)).thenReturn("supa-backend-jwt");

        AuthResponse response = authService.loginWithSupabase(
                SupabaseAuthRequest.builder().accessToken("supa-token").nombre("Lucia Verificada").build()
        );

        assertEquals("supa-backend-jwt", response.getToken());
        assertEquals("lucia@alegrateperu.com", response.getEmail());
        assertEquals("USUARIO", response.getPerfil());
    }
}
