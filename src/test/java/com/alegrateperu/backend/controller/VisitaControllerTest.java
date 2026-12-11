package com.alegrateperu.backend.controller;

import com.alegrateperu.backend.dto.VisitaResumenResponse;
import com.alegrateperu.backend.exception.GlobalExceptionHandler;
import com.alegrateperu.backend.service.VisitaService;
import com.fasterxml.jackson.databind.SerializationFeature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.lang.reflect.Method;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class VisitaControllerTest {

    @Mock
    private VisitaService visitaService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        VisitaController visitaController = new VisitaController(visitaService);
        mockMvc = MockMvcBuilders.standaloneSetup(visitaController)
                .setControllerAdvice(new GlobalExceptionHandler())
                .setMessageConverters(new MappingJackson2HttpMessageConverter(
                        Jackson2ObjectMapperBuilder.json()
                                .featuresToDisable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                                .build()
                ))
                .build();
    }

    @Test
    void postVisitasReturns204NoContentWhenValid() throws Exception {
        String payload = """
                {
                  "ruta": "/donar",
                  "visitorId": "vis-abc-123",
                  "dispositivo": "MOVIL",
                  "navegador": "Chrome",
                  "sistemaOperativo": "Android",
                  "origen": "Instagram",
                  "utmSource": "ig_bio",
                  "referrerUrl": "https://instagram.com"
                }
                """;

        mockMvc.perform(post("/api/visitas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payload))
                .andExpect(status().isNoContent());

        verify(visitaService).registrar(any());
    }

    @Test
    void postVisitasReturns400WhenRequiredFieldsMissing() throws Exception {
        String payloadInvalido = """
                {
                  "ruta": "",
                  "visitorId": "vis-abc-123"
                }
                """;

        mockMvc.perform(post("/api/visitas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(payloadInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.validationErrors.ruta").exists())
                .andExpect(jsonPath("$.validationErrors.dispositivo").exists())
                .andExpect(jsonPath("$.validationErrors.navegador").exists())
                .andExpect(jsonPath("$.validationErrors.origen").exists());

        verifyNoInteractions(visitaService);
    }

    @Test
    void getResumenReturnsExpectedJsonContractAndIsoOffsetTimestamp() throws Exception {
        VisitaResumenResponse response = VisitaResumenResponse.builder()
                .totalVisitas(12L)
                .visitantesUnicos(8L)
                .visitasHoy(4L)
                .visitasUsuariosRegistrados(5L)
                .visitasInvitados(7L)
                .horaPico(20)
                .visitasHoraPico(4L)
                .tasaConversionDonarPct(25.0)
                .porHora(List.of(VisitaResumenResponse.HoraItem.builder()
                        .hora(20)
                        .totalVisitas(4L)
                        .visitantesUnicos(3L)
                        .build()))
                .porDia(List.of(VisitaResumenResponse.DiaItem.builder()
                        .fecha("2026-12-10")
                        .totalVisitas(12L)
                        .visitantesUnicos(8L)
                        .build()))
                .topRutas(List.of(VisitaResumenResponse.EtiquetaTotalItem.builder()
                        .etiqueta("/donar")
                        .total(6L)
                        .build()))
                .porDispositivo(List.of(VisitaResumenResponse.EtiquetaTotalItem.builder()
                        .etiqueta("MOVIL")
                        .total(9L)
                        .build()))
                .porOrigen(List.of(VisitaResumenResponse.EtiquetaTotalItem.builder()
                        .etiqueta("Directo")
                        .total(12L)
                        .build()))
                .ultimasVisitas(List.of(VisitaResumenResponse.VisitaRecienteItem.builder()
                        .id(99L)
                        .ruta("/donar")
                        .visitorId("vis-abc-123")
                        .usuarioId(3L)
                        .usuarioNombre("Ana")
                        .dispositivo("MOVIL")
                        .navegador("Chrome")
                        .sistemaOperativo("Android")
                        .origen("Directo")
                        .fechaCreacion(OffsetDateTime.of(2026, 12, 10, 20, 15, 0, 0, ZoneOffset.UTC))
                        .build()))
                .build();

        when(visitaService.obtenerResumen(LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 10), "/donar"))
                .thenReturn(response);

        mockMvc.perform(get("/api/visitas/resumen")
                        .param("desde", "2026-12-01")
                        .param("hasta", "2026-12-10")
                        .param("ruta", "/donar"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalVisitas").value(12))
                .andExpect(jsonPath("$.visitantesUnicos").value(8))
                .andExpect(jsonPath("$.visitasHoy").value(4))
                .andExpect(jsonPath("$.visitasUsuariosRegistrados").value(5))
                .andExpect(jsonPath("$.visitasInvitados").value(7))
                .andExpect(jsonPath("$.horaPico").value(20))
                .andExpect(jsonPath("$.visitasHoraPico").value(4))
                .andExpect(jsonPath("$.tasaConversionDonarPct").value(25.0))
                .andExpect(jsonPath("$.porHora[0].hora").value(20))
                .andExpect(jsonPath("$.porDia[0].fecha").value("2026-12-10"))
                .andExpect(jsonPath("$.topRutas[0].etiqueta").value("/donar"))
                .andExpect(jsonPath("$.porDispositivo[0].etiqueta").value("MOVIL"))
                .andExpect(jsonPath("$.porOrigen[0].etiqueta").value("Directo"))
                .andExpect(jsonPath("$.ultimasVisitas[0].id").value(99))
                .andExpect(jsonPath("$.ultimasVisitas[0].fechaCreacion").value("2026-12-10T20:15:00Z"));
    }

    @Test
    void obtenerResumenRequiresSuperadminAuthority() throws NoSuchMethodException {
        Method method = VisitaController.class.getMethod("obtenerResumen", LocalDate.class, LocalDate.class, String.class);
        PreAuthorize preAuthorize = method.getAnnotation(PreAuthorize.class);
        assertNotNull(preAuthorize);
        assertEquals("hasAuthority('SUPERADMIN')", preAuthorize.value());
    }
}
