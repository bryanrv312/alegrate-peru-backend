package com.alegrateperu.backend.controller;

import com.alegrateperu.backend.entity.Perfil;
import com.alegrateperu.backend.entity.Usuario;
import com.alegrateperu.backend.exception.GlobalExceptionHandler;
import com.alegrateperu.backend.repository.PerfilRepository;
import com.alegrateperu.backend.repository.UsuarioRepository;
import com.alegrateperu.backend.security.GoogleTokenVerifier;
import com.alegrateperu.backend.security.JwtService;
import com.alegrateperu.backend.security.SupabaseTokenVerifier;
import com.alegrateperu.backend.service.impl.AuthServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class AuthControllerTest {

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

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        AuthServiceImpl authService = new AuthServiceImpl(
                usuarioRepository,
                perfilRepository,
                passwordEncoder,
                jwtService,
                authenticationManager,
                googleTokenVerifier,
                supabaseTokenVerifier
        );
        AuthController authController = new AuthController(authService);

        mockMvc = MockMvcBuilders.standaloneSetup(authController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(
                        Jackson2ObjectMapperBuilder.json().build()
                ))
                .build();
    }

    @Test
    void registerIgnoresPrivilegeEscalationFieldsAndReturnsUsuario() throws Exception {
        Perfil perfilUsuario = Perfil.builder().id(2L).nombre("USUARIO").activo(true).build();
        Usuario savedUsuario = Usuario.builder()
                .id(15L)
                .nombre("Bryan Test")
                .email("bryan.nuevo@test.com")
                .password("encoded")
                .activo(true)
                .perfil(perfilUsuario)
                .build();

        when(usuarioRepository.existsByEmail("bryan.nuevo@test.com")).thenReturn(false);
        when(perfilRepository.findByNombre("USUARIO")).thenReturn(Optional.of(perfilUsuario));
        when(passwordEncoder.encode("secret123")).thenReturn("encoded");
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(savedUsuario);
        when(jwtService.generateToken(savedUsuario)).thenReturn("jwt-token");

        String payloadConEscalamiento = """
                {
                  "nombre": "Bryan Test",
                  "email": "bryan.nuevo@test.com",
                  "password": "secret123",
                  "perfil": "ADMIN",
                  "idPerfil": 1
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadConEscalamiento))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.token").value("jwt-token"))
                .andExpect(jsonPath("$.tipo").value("Bearer"))
                .andExpect(jsonPath("$.email").value("bryan.nuevo@test.com"))
                .andExpect(jsonPath("$.perfil").value("USUARIO"));

        verify(perfilRepository).findByNombre("USUARIO");
        verify(perfilRepository, never()).findById(anyLong());
        verify(perfilRepository, never()).findByNombre("ADMIN");
    }

    @Test
    void registerReturnsBadRequestWhenPasswordTooShort() throws Exception {
        String payloadInvalido = """
                {
                  "nombre": "Bryan Test",
                  "email": "bryan.nuevo@test.com",
                  "password": "12345"
                }
                """;

        mockMvc.perform(post("/api/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.password").exists());
    }

    @Test
    void googleLoginCreatesNewUsuarioAndReturnsJwt() throws Exception {
        Perfil perfilUsuario = Perfil.builder().id(2L).nombre("USUARIO").activo(true).build();
        Usuario savedUsuario = Usuario.builder()
                .id(20L)
                .nombre("Camila Google")
                .email("camila.google@gmail.com")
                .password("encoded")
                .activo(true)
                .perfil(perfilUsuario)
                .build();

        when(googleTokenVerifier.verify(any())).thenReturn(
                new GoogleTokenVerifier.GoogleUserInfo("camila.google@gmail.com", "Camila Google", "sub-123")
        );
        when(usuarioRepository.findByEmail("camila.google@gmail.com")).thenReturn(Optional.empty());
        when(perfilRepository.findByNombre("USUARIO")).thenReturn(Optional.of(perfilUsuario));
        when(passwordEncoder.encode(any())).thenReturn("encoded");
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(savedUsuario);
        when(jwtService.generateToken(savedUsuario)).thenReturn("google-jwt");

        mockMvc.perform(post("/api/auth/google")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "accessToken": "ya29.mock-access-token"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("google-jwt"))
                .andExpect(jsonPath("$.email").value("camila.google@gmail.com"))
                .andExpect(jsonPath("$.perfil").value("USUARIO"));
    }

    @Test
    void supabaseLoginCreatesNewUsuarioAndReturnsJwt() throws Exception {
        Perfil perfilUsuario = Perfil.builder().id(2L).nombre("USUARIO").activo(true).build();
        Usuario savedUsuario = Usuario.builder()
                .id(21L)
                .nombre("Mateo Supabase")
                .email("mateo@gmail.com")
                .password("encoded")
                .activo(true)
                .perfil(perfilUsuario)
                .build();

        when(supabaseTokenVerifier.verify("supa-access-token", "Mateo Supabase")).thenReturn(
                new SupabaseTokenVerifier.SupabaseUserInfo("mateo@gmail.com", "Mateo Supabase")
        );
        when(usuarioRepository.findByEmail("mateo@gmail.com")).thenReturn(Optional.empty());
        when(perfilRepository.findByNombre("USUARIO")).thenReturn(Optional.of(perfilUsuario));
        when(passwordEncoder.encode(any())).thenReturn("encoded");
        when(usuarioRepository.save(any(Usuario.class))).thenReturn(savedUsuario);
        when(jwtService.generateToken(savedUsuario)).thenReturn("supa-jwt");

        mockMvc.perform(post("/api/auth/supabase")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "accessToken": "supa-access-token",
                                  "nombre": "Mateo Supabase"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value("supa-jwt"))
                .andExpect(jsonPath("$.email").value("mateo@gmail.com"))
                .andExpect(jsonPath("$.perfil").value("USUARIO"));
    }

    @Test
    void checkEmailExistsReturnsBooleanFlag() throws Exception {
        when(usuarioRepository.existsByEmail("existe@gmail.com")).thenReturn(true);
        when(usuarioRepository.existsByEmail("noexiste@gmail.com")).thenReturn(false);

        mockMvc.perform(get("/api/auth/exists").param("email", "Existe@Gmail.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exists").value(true));

        mockMvc.perform(get("/api/auth/exists").param("email", "noexiste@gmail.com"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.exists").value(false));
    }
}
