package com.alegrateperu.backend.service.impl;

import com.alegrateperu.backend.dto.HistoriaCausaRequest;
import com.alegrateperu.backend.dto.HistoriaCausaResponse;
import com.alegrateperu.backend.entity.Causa;
import com.alegrateperu.backend.entity.HistoriaSocial;
import com.alegrateperu.backend.entity.enums.PlataformaSocial;
import com.alegrateperu.backend.exception.ResourceNotFoundException;
import com.alegrateperu.backend.mapper.HistoriaSocialMapper;
import com.alegrateperu.backend.repository.CausaRepository;
import com.alegrateperu.backend.repository.HistoriaSocialRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class HistoriaSocialServiceImplTest {

    @Mock
    private HistoriaSocialRepository historiaSocialRepository;

    @Mock
    private CausaRepository causaRepository;

    @Mock
    private HistoriaSocialMapper historiaSocialMapper;

    @InjectMocks
    private HistoriaSocialServiceImpl historiaSocialService;

    @Test
    void findPublicByCausaReturnsActiveOrderedAsc() {
        HistoriaSocial h1 = HistoriaSocial.builder().id(1L).orden(1).activo(true).build();
        HistoriaSocial h2 = HistoriaSocial.builder().id(2L).orden(2).activo(true).build();

        when(causaRepository.existsById(10L)).thenReturn(true);
        when(historiaSocialRepository.findByCausaIdAndActivoTrueOrderByOrdenAsc(10L)).thenReturn(List.of(h1, h2));
        when(historiaSocialMapper.toResponseList(List.of(h1, h2))).thenReturn(List.of(
                HistoriaCausaResponse.builder().id(1L).causaId(10L).orden(1).activo(true).build(),
                HistoriaCausaResponse.builder().id(2L).causaId(10L).orden(2).activo(true).build()
        ));

        List<HistoriaCausaResponse> result = historiaSocialService.findPublicByCausa(10L);

        assertEquals(2, result.size());
        assertEquals(1, result.get(0).getOrden());
        assertEquals(2, result.get(1).getOrden());
    }

    @Test
    void createSetsDefaultsAndSaves() {
        Causa causa = Causa.builder().id(10L).build();
        HistoriaCausaRequest request = HistoriaCausaRequest.builder()
                .plataforma(PlataformaSocial.TIKTOK)
                .titulo("Entrega en vivo")
                .descripcion("Video de entrega")
                .urlMiniatura("https://cdn.example.com/thumb.jpg")
                .build();

        HistoriaSocial mapped = HistoriaSocial.builder()
                .plataforma(PlataformaSocial.TIKTOK)
                .titulo("Entrega en vivo")
                .descripcion("Video de entrega")
                .urlMiniatura("https://cdn.example.com/thumb.jpg")
                .build();

        when(causaRepository.findById(10L)).thenReturn(Optional.of(causa));
        when(historiaSocialMapper.toEntity(request)).thenReturn(mapped);
        when(historiaSocialRepository.save(mapped)).thenReturn(mapped);
        when(historiaSocialMapper.toResponse(mapped)).thenReturn(
                HistoriaCausaResponse.builder().id(1L).causaId(10L).orden(1).activo(true).build()
        );

        HistoriaCausaResponse response = historiaSocialService.create(10L, request);

        assertEquals(1, mapped.getOrden());
        assertTrue(mapped.getActivo());
        assertEquals(10L, response.getCausaId());
        verify(historiaSocialRepository).save(mapped);
    }

    @Test
    void updateThrowsNotFoundWhenHistoriaBelongsToAnotherCausa() {
        Causa otraCausa = Causa.builder().id(99L).build();
        HistoriaSocial historia = HistoriaSocial.builder().id(5L).causa(otraCausa).build();

        when(causaRepository.existsById(10L)).thenReturn(true);
        when(historiaSocialRepository.findById(5L)).thenReturn(Optional.of(historia));

        HistoriaCausaRequest request = HistoriaCausaRequest.builder()
                .plataforma(PlataformaSocial.INSTAGRAM)
                .titulo("Titulo")
                .descripcion("Desc")
                .build();

        assertThrows(ResourceNotFoundException.class, () -> historiaSocialService.update(10L, 5L, request));
    }
}
