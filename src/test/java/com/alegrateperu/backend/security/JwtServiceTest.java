package com.alegrateperu.backend.security;

import com.alegrateperu.backend.entity.Perfil;
import com.alegrateperu.backend.entity.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtServiceTest {

    private JwtService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService();
        ReflectionTestUtils.setField(
                jwtService,
                "secretKey",
                "QWxlZ3JhdGVQZXJ1U2VjcmV0S2V5Rm9ySnd0VG9rZW5HZW5lcmF0aW9uMjAyNkJhc2U2NA=="
        );
        ReflectionTestUtils.setField(jwtService, "jwtExpiration", 3600000L);
    }

    @Test
    void generateAndValidateTokenSuccessfully() {
        Perfil perfil = Perfil.builder().id(1L).nombre("ADMIN").activo(true).build();
        Usuario usuario = Usuario.builder()
                .id(1L)
                .nombre("Admin")
                .email("admin@alegrateperu.com")
                .password("encoded")
                .activo(true)
                .perfil(perfil)
                .build();

        String token = jwtService.generateToken(usuario);

        assertEquals("admin@alegrateperu.com", jwtService.extractUsername(token));
        assertTrue(jwtService.isTokenValid(token, usuario));
    }
}
