package com.alegrateperu.backend.service;

import com.alegrateperu.backend.dto.PerfilRequest;
import com.alegrateperu.backend.dto.PerfilResponse;
import com.alegrateperu.backend.entity.Perfil;
import com.alegrateperu.backend.entity.Usuario;
import com.alegrateperu.backend.exception.BusinessException;
import com.alegrateperu.backend.mapper.PerfilMapper;
import com.alegrateperu.backend.repository.PerfilRepository;
import com.alegrateperu.backend.service.impl.PerfilServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PerfilServiceTest {

    @Mock
    private PerfilRepository perfilRepository;

    @Mock
    private PerfilMapper perfilMapper;

    @InjectMocks
    private PerfilServiceImpl perfilService;

    @Test
    void createNormalizesNombreAndSaves() {
        PerfilRequest request = PerfilRequest.builder()
                .nombre("  editor ")
                .descripcion("Puede editar contenido")
                .activo(true)
                .build();

        Perfil mapped = Perfil.builder().nombre("  editor ").descripcion("Puede editar contenido").activo(true).build();
        Perfil saved = Perfil.builder().id(3L).nombre("EDITOR").descripcion("Puede editar contenido").activo(true).build();
        PerfilResponse expected = PerfilResponse.builder().id(3L).nombre("EDITOR").descripcion("Puede editar contenido").activo(true).build();

        when(perfilRepository.existsByNombre("EDITOR")).thenReturn(false);
        when(perfilMapper.toEntity(request)).thenReturn(mapped);
        when(perfilRepository.save(mapped)).thenReturn(saved);
        when(perfilMapper.toResponse(saved)).thenReturn(expected);

        PerfilResponse result = perfilService.create(request);

        assertEquals("EDITOR", result.getNombre());
        assertEquals("EDITOR", mapped.getNombre());
        verify(perfilRepository).save(mapped);
    }

    @Test
    void deleteThrowsConflictWhenPerfilHasUsuarios() {
        Perfil perfil = Perfil.builder()
                .id(1L)
                .nombre("ADMIN")
                .usuarios(List.of(Usuario.builder().id(1L).build()))
                .build();

        when(perfilRepository.findById(1L)).thenReturn(Optional.of(perfil));

        assertThrows(BusinessException.class, () -> perfilService.delete(1L));
    }
}
