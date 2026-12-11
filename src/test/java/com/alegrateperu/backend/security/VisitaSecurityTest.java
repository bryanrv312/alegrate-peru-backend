package com.alegrateperu.backend.security;

import com.alegrateperu.backend.config.DataInitializer;
import com.alegrateperu.backend.controller.VisitaController;
import com.alegrateperu.backend.dto.VisitaResumenResponse;
import com.alegrateperu.backend.entity.Perfil;
import com.alegrateperu.backend.entity.Usuario;
import com.alegrateperu.backend.service.VisitaService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = VisitaController.class,
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = DataInitializer.class)
)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, JwtService.class})
@TestPropertySource(properties = {
        "jwt.secret=QWxlZ3JhdGVQZXJ1U2VjcmV0S2V5Rm9ySnd0VG9rZW5HZW5lcmF0aW9uMjAyNkJhc2U2NA==",
        "jwt.expiration=3600000",
        "cors.allowed-origins=http://localhost:3000"
})
class VisitaSecurityTest {

    private static final String VALID_BODY = """
            {
              "ruta": "/",
              "visitorId": "vis-sec-1",
              "dispositivo": "PC",
              "navegador": "Chrome",
              "origen": "Directo"
            }
            """;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockBean
    private UserDetailsService userDetailsService;

    @MockBean
    private VisitaService visitaService;

    @Test
    void postVisitasAllowsAnonymousAndLoadsJwtIntoSecurityContextWhenPresent() throws Exception {
        mockMvc.perform(post("/api/visitas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isNoContent());

        String token = bearerFor("user@test.com", "USUARIO");
        AtomicReference<String> capturedUser = new AtomicReference<>();
        doAnswer(invocation -> {
            Authentication auth = SecurityContextHolder.getContext().getAuthentication();
            if (auth != null) {
                capturedUser.set(auth.getName());
            }
            return null;
        }).when(visitaService).registrar(any());

        mockMvc.perform(post("/api/visitas")
                        .header("Authorization", token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isNoContent());

        assertNotNull(capturedUser.get());
        assertEquals("user@test.com", capturedUser.get());
    }

    @Test
    void getResumenRequiresSuperadminAuthority() throws Exception {
        mockMvc.perform(get("/api/visitas/resumen"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/visitas/resumen")
                        .header("Authorization", bearerFor("user@test.com", "USUARIO")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/visitas/resumen")
                        .header("Authorization", bearerFor("admin@test.com", "ADMIN")))
                .andExpect(status().isForbidden());

        when(visitaService.obtenerResumen(null, null, null))
                .thenReturn(VisitaResumenResponse.builder().build());

        mockMvc.perform(get("/api/visitas/resumen")
                        .header("Authorization", bearerFor("super@test.com", "SUPERADMIN")))
                .andExpect(status().isOk());
    }

    private String bearerFor(String email, String role) {
        Usuario user = Usuario.builder()
                .id(1L)
                .nombre(role)
                .email(email)
                .password("encoded")
                .activo(true)
                .perfil(Perfil.builder().id(1L).nombre(role).activo(true).build())
                .build();
        when(userDetailsService.loadUserByUsername(email)).thenReturn(user);
        return "Bearer " + jwtService.generateToken(user);
    }
}
