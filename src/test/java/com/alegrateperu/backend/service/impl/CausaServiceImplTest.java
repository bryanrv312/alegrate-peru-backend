package com.alegrateperu.backend.service.impl;

import com.alegrateperu.backend.dto.CausaEstadoRequest;
import com.alegrateperu.backend.dto.CausaRequest;
import com.alegrateperu.backend.dto.CausaResponse;
import com.alegrateperu.backend.dto.DesgloseMetaItemDto;
import com.alegrateperu.backend.entity.Causa;
import com.alegrateperu.backend.entity.enums.EstadoCausa;
import com.alegrateperu.backend.entity.enums.EstadoDonacion;
import com.alegrateperu.backend.exception.BusinessException;
import com.alegrateperu.backend.mapper.CausaMapper;
import com.alegrateperu.backend.repository.CausaRepository;
import com.alegrateperu.backend.repository.DonacionRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class CausaServiceImplTest {

    @Mock
    private CausaRepository causaRepository;

    @Mock
    private DonacionRepository donacionRepository;

    @Mock
    private CausaMapper causaMapper;

    @InjectMocks
    private CausaServiceImpl causaService;

    @Test
    void getCausaActivaCalculatesTotalsWithBigDecimal() {
        Causa causa = Causa.builder()
                .id(1L)
                .slug("caso-abril")
                .metaSoles(new BigDecimal("5000.00"))
                .recaudadoInicialPen(new BigDecimal("250.50"))
                .estado(EstadoCausa.ACTIVA)
                .build();

        CausaResponse mapped = CausaResponse.builder()
                .id(1L)
                .slug("caso-abril")
                .metaSoles(new BigDecimal("5000.00"))
                .estado(EstadoCausa.ACTIVA)
                .build();

        when(causaRepository.findFirstByEstado(EstadoCausa.ACTIVA)).thenReturn(Optional.of(causa));
        when(donacionRepository.sumMontoEquivalentePenByCausaIdAndEstado(1L, EstadoDonacion.COMPLETADA))
                .thenReturn(new BigDecimal("1249.50"));
        when(donacionRepository.countByCausaIdAndEstado(1L, EstadoDonacion.COMPLETADA)).thenReturn(14L);
        when(causaMapper.toResponse(causa)).thenReturn(mapped);

        CausaResponse result = causaService.getCausaActiva();

        assertEquals(new BigDecimal("1500.00"), result.getRecaudadoBrutoSoles());
        assertEquals(new BigDecimal("1500.00"), result.getRecaudadoNetoSoles());
        assertEquals(14L, result.getCantidadDonaciones());
    }

    @Test
    void getHistorialReturnsCompletedAndArchivedCausasOrdered() {
        Causa c1 = Causa.builder().id(2L).estado(EstadoCausa.COMPLETADA).recaudadoInicialPen(BigDecimal.ZERO).build();
        Causa c2 = Causa.builder().id(1L).estado(EstadoCausa.ARCHIVADA).recaudadoInicialPen(BigDecimal.ZERO).build();

        when(causaRepository.findByEstadoInOrderByFinalizaEnDesc(List.of(EstadoCausa.COMPLETADA, EstadoCausa.ARCHIVADA)))
                .thenReturn(List.of(c1, c2));
        when(donacionRepository.sumMontoEquivalentePenByCausaIdAndEstado(any(), any())).thenReturn(new BigDecimal("100.00"));
        when(donacionRepository.countByCausaIdAndEstado(any(), any())).thenReturn(2L);
        when(causaMapper.toResponse(c1)).thenReturn(CausaResponse.builder().id(2L).estado(EstadoCausa.COMPLETADA).build());
        when(causaMapper.toResponse(c2)).thenReturn(CausaResponse.builder().id(1L).estado(EstadoCausa.ARCHIVADA).build());

        List<CausaResponse> historial = causaService.getHistorial();

        assertEquals(2, historial.size());
        assertEquals(2L, historial.get(0).getId());
        assertEquals(new BigDecimal("100.00"), historial.get(0).getRecaudadoBrutoSoles());
    }

    @Test
    void createAndUpdateEstadoThrowConflictWhenAnotherActivaExists() {
        CausaRequest request = CausaRequest.builder()
                .slug("nueva-causa")
                .etiquetaMes("Diciembre 2026")
                .nombreBeneficiario("María")
                .titular("Ayuda a María")
                .resumenCorto("Resumen")
                .historiaParrafos(List.of("Párrafo 1"))
                .desgloseMeta(List.of(new DesgloseMetaItemDto("Medicinas", new BigDecimal("500.00"))))
                .metaSoles(new BigDecimal("1000.00"))
                .estado(EstadoCausa.ACTIVA)
                .iniciaEn(LocalDate.of(2026, 12, 1))
                .finalizaEn(LocalDate.of(2026, 12, 31))
                .build();

        when(causaRepository.findBySlug("nueva-causa")).thenReturn(Optional.empty());
        when(causaRepository.existsByEstado(EstadoCausa.ACTIVA)).thenReturn(true);

        BusinessException createEx = assertThrows(BusinessException.class, () -> causaService.create(request));
        assertEquals(HttpStatus.CONFLICT, createEx.getStatus());

        Causa borrador = Causa.builder().id(5L).estado(EstadoCausa.BORRADOR).build();
        when(causaRepository.findById(5L)).thenReturn(Optional.of(borrador));

        BusinessException estadoEx = assertThrows(
                BusinessException.class,
                () -> causaService.updateEstado(5L, new CausaEstadoRequest(EstadoCausa.ACTIVA))
        );
        assertEquals(HttpStatus.CONFLICT, estadoEx.getStatus());
        verify(causaRepository, never()).save(any());
    }

    @Test
    void deleteThrowsConflictWhenCausaHasDonations() {
        Causa causa = Causa.builder().id(3L).estado(EstadoCausa.COMPLETADA).build();
        when(causaRepository.findById(3L)).thenReturn(Optional.of(causa));
        when(donacionRepository.existsByCausaId(3L)).thenReturn(true);

        BusinessException ex = assertThrows(BusinessException.class, () -> causaService.delete(3L));
        assertEquals(HttpStatus.CONFLICT, ex.getStatus());
        verify(causaRepository, never()).delete(any());
    }
}
