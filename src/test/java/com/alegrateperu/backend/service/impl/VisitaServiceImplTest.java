package com.alegrateperu.backend.service.impl;

import com.alegrateperu.backend.dto.VisitaCreateRequest;
import com.alegrateperu.backend.dto.VisitaResumenResponse;
import com.alegrateperu.backend.entity.Perfil;
import com.alegrateperu.backend.entity.Usuario;
import com.alegrateperu.backend.entity.VisitaWeb;
import com.alegrateperu.backend.exception.BusinessException;
import com.alegrateperu.backend.repository.UsuarioRepository;
import com.alegrateperu.backend.repository.VisitaWebRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class VisitaServiceImplTest {

    @Mock
    private VisitaWebRepository visitaWebRepository;

    @Mock
    private UsuarioRepository usuarioRepository;

    @InjectMocks
    private VisitaServiceImpl visitaService;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void registrarSavesAnonymousVisitWhenNoAuthentication() {
        VisitaCreateRequest request = VisitaCreateRequest.builder()
                .ruta(" /donar ")
                .visitorId(" vis-123 ")
                .dispositivo("movil")
                .navegador(" Chrome ")
                .sistemaOperativo("   ")
                .origen(" Directo ")
                .utmSource("")
                .referrerUrl(null)
                .build();

        visitaService.registrar(request);

        ArgumentCaptor<VisitaWeb> captor = ArgumentCaptor.forClass(VisitaWeb.class);
        verify(visitaWebRepository).save(captor.capture());

        VisitaWeb saved = captor.getValue();
        assertEquals("/donar", saved.getRuta());
        assertEquals("vis-123", saved.getVisitorId());
        assertNull(saved.getUsuario());
        assertEquals("MOVIL", saved.getDispositivo());
        assertEquals("Chrome", saved.getNavegador());
        assertNull(saved.getSistemaOperativo());
        assertEquals("Directo", saved.getOrigen());
        assertNull(saved.getUtmSource());
        assertNull(saved.getReferrerUrl());
    }

    @Test
    void registrarAssociatesAuthenticatedUsuarioWhenSecurityContextPresent() {
        Perfil perfil = Perfil.builder().id(2L).nombre("USUARIO").activo(true).build();
        Usuario usuario = Usuario.builder()
                .id(7L)
                .nombre("Camila")
                .email("camila@test.com")
                .password("encoded")
                .activo(true)
                .perfil(perfil)
                .build();

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "camila@test.com",
                        null,
                        List.of(new SimpleGrantedAuthority("USUARIO"))
                )
        );
        when(usuarioRepository.findByEmail("camila@test.com")).thenReturn(Optional.of(usuario));

        VisitaCreateRequest request = VisitaCreateRequest.builder()
                .ruta("/")
                .visitorId("vis-auth")
                .dispositivo("PC")
                .navegador("Edge")
                .sistemaOperativo("Windows")
                .origen("Google")
                .utmSource("cpc")
                .referrerUrl("https://google.com")
                .build();

        visitaService.registrar(request);

        ArgumentCaptor<VisitaWeb> captor = ArgumentCaptor.forClass(VisitaWeb.class);
        verify(visitaWebRepository).save(captor.capture());
        assertEquals(7L, captor.getValue().getUsuario().getId());
        assertEquals("PC", captor.getValue().getDispositivo());
    }

    @Test
    void obtenerResumenComputesMetricsInLimaTimezoneAndConversionRate() {
        Usuario camila = Usuario.builder().id(7L).nombre("Camila").email("camila@test.com").build();

        // 2026-12-10T03:00:00Z = 2026-12-09 22:00 en America/Lima (UTC-5)
        VisitaWeb v1 = VisitaWeb.builder()
                .id(1L)
                .ruta("/")
                .visitorId("v-1")
                .usuario(null)
                .dispositivo("MOVIL")
                .navegador("Chrome")
                .sistemaOperativo("Android")
                .origen("Directo")
                .fechaCreacion(OffsetDateTime.of(2026, 12, 10, 3, 0, 0, 0, ZoneOffset.UTC))
                .build();

        // 2026-12-10T15:10:00Z = 2026-12-10 10:10 en America/Lima
        VisitaWeb v2 = VisitaWeb.builder()
                .id(2L)
                .ruta("/donar")
                .visitorId("v-1")
                .usuario(camila)
                .dispositivo("MOVIL")
                .navegador("Chrome")
                .sistemaOperativo("Android")
                .origen("Instagram")
                .fechaCreacion(OffsetDateTime.of(2026, 12, 10, 15, 10, 0, 0, ZoneOffset.UTC))
                .build();

        // 2026-12-10T15:45:00Z = 2026-12-10 10:45 en America/Lima
        VisitaWeb v3 = VisitaWeb.builder()
                .id(3L)
                .ruta("/causas")
                .visitorId("v-2")
                .usuario(null)
                .dispositivo("PC")
                .navegador("Firefox")
                .sistemaOperativo("Linux")
                .origen("Directo")
                .fechaCreacion(OffsetDateTime.of(2026, 12, 10, 15, 45, 0, 0, ZoneOffset.UTC))
                .build();

        when(visitaWebRepository.findFilteredWithUsuario(
                eq(OffsetDateTime.of(2026, 12, 9, 5, 0, 0, 0, ZoneOffset.UTC)),
                eq(OffsetDateTime.of(2026, 12, 11, 5, 0, 0, 0, ZoneOffset.UTC)),
                isNull()
        )).thenReturn(List.of(v3, v2, v1));
        when(visitaWebRepository.countFiltered(any(), any(), isNull())).thenReturn(2L);

        VisitaResumenResponse resumen = visitaService.obtenerResumen(
                LocalDate.of(2026, 12, 9),
                LocalDate.of(2026, 12, 10),
                "  "
        );

        assertEquals(3L, resumen.getTotalVisitas());
        assertEquals(2L, resumen.getVisitantesUnicos());
        assertEquals(2L, resumen.getVisitasHoy());
        assertEquals(1L, resumen.getVisitasUsuariosRegistrados());
        assertEquals(2L, resumen.getVisitasInvitados());
        assertEquals(10, resumen.getHoraPico());
        assertEquals(2L, resumen.getVisitasHoraPico());
        assertEquals(50.0, resumen.getTasaConversionDonarPct());

        assertEquals(2, resumen.getPorHora().size());
        assertEquals(10, resumen.getPorHora().get(0).getHora());
        assertEquals(2L, resumen.getPorHora().get(0).getTotalVisitas());
        assertEquals(2L, resumen.getPorHora().get(0).getVisitantesUnicos());
        assertEquals(22, resumen.getPorHora().get(1).getHora());
        assertEquals(1L, resumen.getPorHora().get(1).getTotalVisitas());

        assertEquals(2, resumen.getPorDia().size());
        assertEquals("2026-12-09", resumen.getPorDia().get(0).getFecha());
        assertEquals(1L, resumen.getPorDia().get(0).getTotalVisitas());
        assertEquals("2026-12-10", resumen.getPorDia().get(1).getFecha());
        assertEquals(2L, resumen.getPorDia().get(1).getTotalVisitas());
        assertEquals(2L, resumen.getPorDia().get(1).getVisitantesUnicos());

        assertEquals("MOVIL", resumen.getPorDispositivo().get(0).getEtiqueta());
        assertEquals(2L, resumen.getPorDispositivo().get(0).getTotal());
        assertEquals("Directo", resumen.getPorOrigen().get(0).getEtiqueta());
        assertEquals(2L, resumen.getPorOrigen().get(0).getTotal());

        assertEquals(3, resumen.getUltimasVisitas().size());
        assertEquals(3L, resumen.getUltimasVisitas().get(0).getId());
        assertNull(resumen.getUltimasVisitas().get(0).getUsuarioId());
        assertEquals(7L, resumen.getUltimasVisitas().get(1).getUsuarioId());
        assertEquals("Camila", resumen.getUltimasVisitas().get(1).getUsuarioNombre());
    }

    @Test
    void obtenerResumenReturnsEmptyDefaultsWhenNoVisits() {
        when(visitaWebRepository.findFilteredWithUsuario(any(), any(), eq("/donar"))).thenReturn(List.of());
        when(visitaWebRepository.countFiltered(any(), any(), eq("/donar"))).thenReturn(0L);

        VisitaResumenResponse resumen = visitaService.obtenerResumen(null, null, "/donar");

        assertEquals(0L, resumen.getTotalVisitas());
        assertEquals(0L, resumen.getVisitantesUnicos());
        assertEquals(0L, resumen.getVisitasHoy());
        assertNull(resumen.getHoraPico());
        assertEquals(0L, resumen.getVisitasHoraPico());
        assertEquals(0.0, resumen.getTasaConversionDonarPct());
        assertEquals(0, resumen.getPorHora().size());
        assertEquals(0, resumen.getPorDia().size());
        assertEquals(0, resumen.getTopRutas().size());
        assertEquals(0, resumen.getUltimasVisitas().size());
    }

    @Test
    void obtenerResumenLimitsUltimasVisitasTo50AndRejectsInvalidDateRange() {
        BusinessException ex = assertThrows(
                BusinessException.class,
                () -> visitaService.obtenerResumen(LocalDate.of(2026, 12, 10), LocalDate.of(2026, 12, 1), null)
        );
        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatus());

        List<VisitaWeb> many = new ArrayList<>();
        OffsetDateTime base = OffsetDateTime.of(2026, 12, 10, 12, 0, 0, 0, ZoneOffset.UTC);
        for (int i = 1; i <= 60; i++) {
            many.add(VisitaWeb.builder()
                    .id((long) i)
                    .ruta("/")
                    .visitorId("v-" + i)
                    .dispositivo("PC")
                    .navegador("Chrome")
                    .origen("Directo")
                    .fechaCreacion(base.plusMinutes(i))
                    .build());
        }
        when(visitaWebRepository.findFilteredWithUsuario(any(), any(), isNull())).thenReturn(many);
        when(visitaWebRepository.countFiltered(any(), any(), isNull())).thenReturn(60L);

        VisitaResumenResponse resumen = visitaService.obtenerResumen(
                LocalDate.of(2026, 12, 10),
                LocalDate.of(2026, 12, 10),
                null
        );

        assertEquals(60L, resumen.getTotalVisitas());
        assertEquals(50, resumen.getUltimasVisitas().size());
        assertEquals(60L, resumen.getUltimasVisitas().get(0).getId());
    }
}
