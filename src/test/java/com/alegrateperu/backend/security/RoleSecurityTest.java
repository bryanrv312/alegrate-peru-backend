package com.alegrateperu.backend.security;

import com.alegrateperu.backend.config.DataInitializer;
import com.alegrateperu.backend.controller.CausaController;
import com.alegrateperu.backend.controller.DonacionController;
import com.alegrateperu.backend.controller.HistoriaSocialController;
import com.alegrateperu.backend.controller.PerfilController;
import com.alegrateperu.backend.controller.ReclamacionController;
import com.alegrateperu.backend.controller.UsuarioController;
import com.alegrateperu.backend.dto.CausaResponse;
import com.alegrateperu.backend.entity.Perfil;
import com.alegrateperu.backend.entity.Usuario;
import com.alegrateperu.backend.service.CausaService;
import com.alegrateperu.backend.service.DonacionService;
import com.alegrateperu.backend.service.HistoriaSocialService;
import com.alegrateperu.backend.service.PerfilService;
import com.alegrateperu.backend.service.ReclamacionService;
import com.alegrateperu.backend.service.UsuarioService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.context.annotation.Import;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(
        controllers = {
                CausaController.class,
                HistoriaSocialController.class,
                DonacionController.class,
                ReclamacionController.class,
                UsuarioController.class,
                PerfilController.class
        },
        excludeFilters = @ComponentScan.Filter(type = FilterType.ASSIGNABLE_TYPE, classes = DataInitializer.class)
)
@Import({SecurityConfig.class, JwtAuthenticationFilter.class, JwtService.class})
@TestPropertySource(properties = {
        "jwt.secret=QWxlZ3JhdGVQZXJ1U2VjcmV0S2V5Rm9ySnd0VG9rZW5HZW5lcmF0aW9uMjAyNkJhc2U2NA==",
        "jwt.expiration=3600000",
        "cors.allowed-origins=http://localhost:3000, https://alegrateperu.org"
})
class RoleSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    @MockBean
    private UserDetailsService userDetailsService;

    @MockBean
    private CausaService causaService;

    @MockBean
    private HistoriaSocialService historiaSocialService;

    @MockBean
    private DonacionService donacionService;

    @MockBean
    private ReclamacionService reclamacionService;

    @MockBean
    private UsuarioService usuarioService;

    @MockBean
    private PerfilService perfilService;

    @Test
    void publicEndpointsAllowUnauthenticatedAccess() throws Exception {
        when(causaService.getCausaActiva()).thenReturn(CausaResponse.builder().id(1L).build());
        when(causaService.getHistorial()).thenReturn(List.of());
        when(historiaSocialService.findPublicByCausa(1L)).thenReturn(List.of());
        when(donacionService.getPublicRecientesByCausa(1L)).thenReturn(List.of());

        mockMvc.perform(get("/api/causas/activa")).andExpect(status().isOk());
        mockMvc.perform(get("/api/causas/historial")).andExpect(status().isOk());
        mockMvc.perform(get("/api/causas/1/historias")).andExpect(status().isOk());
        mockMvc.perform(get("/api/causas/1/donaciones")).andExpect(status().isOk());
    }

    @Test
    void corsAllowsConfiguredOriginsAndBlocksUnknownOrigins() throws Exception {
        mockMvc.perform(options("/api/causas/activa")
                        .header("Origin", "https://alegrateperu.org")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://alegrateperu.org"));

        mockMvc.perform(options("/api/causas/activa")
                        .header("Origin", "https://no-autorizado.com")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }

    @Test
    void protectedEndpointsReturnUnauthorizedWithoutToken() throws Exception {
        mockMvc.perform(get("/api/usuarios")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/perfiles")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/causas")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/donaciones/mias")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/donaciones/admin")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/reclamaciones")).andExpect(status().isUnauthorized());
    }

    @Test
    void usuarioRoleCanAccessMiasAndGetsForbiddenOnAdminRoutes() throws Exception {
        String token = bearerFor("user@test.com", "USUARIO");
        when(donacionService.getMisDonaciones()).thenReturn(List.of());

        mockMvc.perform(get("/api/donaciones/mias").header("Authorization", token)).andExpect(status().isOk());
        mockMvc.perform(get("/api/usuarios").header("Authorization", token)).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/perfiles").header("Authorization", token)).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/causas").header("Authorization", token)).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/donaciones/admin").header("Authorization", token)).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/reclamaciones").header("Authorization", token)).andExpect(status().isForbidden());
    }

    @Test
    void adminRoleCanManageUsersAndDonationsButGetsForbiddenOnSuperadminAndUsuarioRoutes() throws Exception {
        String token = bearerFor("admin@test.com", "ADMIN");
        when(usuarioService.findAll()).thenReturn(List.of());
        when(perfilService.findAll()).thenReturn(List.of());
        when(donacionService.getAdminDonaciones(null, null, null)).thenReturn(List.of());

        mockMvc.perform(get("/api/usuarios").header("Authorization", token)).andExpect(status().isOk());
        mockMvc.perform(get("/api/perfiles").header("Authorization", token)).andExpect(status().isOk());
        mockMvc.perform(get("/api/donaciones/admin").header("Authorization", token)).andExpect(status().isOk());

        mockMvc.perform(get("/api/causas").header("Authorization", token)).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/causas/1/historias/admin").header("Authorization", token)).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/reclamaciones").header("Authorization", token)).andExpect(status().isForbidden());
        mockMvc.perform(get("/api/donaciones/mias").header("Authorization", token)).andExpect(status().isForbidden());
    }

    @Test
    void superadminRoleCanAccessSuperadminAndSharedAdminEndpoints() throws Exception {
        String token = bearerFor("super@test.com", "SUPERADMIN");
        when(causaService.findAll()).thenReturn(List.of());
        when(historiaSocialService.findAllByCausa(1L)).thenReturn(List.of());
        when(reclamacionService.findAll(null)).thenReturn(List.of());
        when(usuarioService.findAll()).thenReturn(List.of());
        when(donacionService.getAdminDonaciones(null, null, null)).thenReturn(List.of());

        mockMvc.perform(get("/api/causas").header("Authorization", token)).andExpect(status().isOk());
        mockMvc.perform(get("/api/causas/1/historias/admin").header("Authorization", token)).andExpect(status().isOk());
        mockMvc.perform(get("/api/reclamaciones").header("Authorization", token)).andExpect(status().isOk());
        mockMvc.perform(get("/api/usuarios").header("Authorization", token)).andExpect(status().isOk());
        mockMvc.perform(get("/api/donaciones/admin").header("Authorization", token)).andExpect(status().isOk());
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
