package com.alegrateperu.backend.service;

import com.alegrateperu.backend.dto.PerfilResponse;
import com.alegrateperu.backend.entity.Perfil;
import com.alegrateperu.backend.mapper.PerfilMapper;
import com.alegrateperu.backend.repository.PerfilRepository;
import com.alegrateperu.backend.service.impl.PerfilServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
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
    void findAllExcludesSuperadmin() {
        Perfil admin = Perfil.builder().id(1L).nombre("ADMIN").activo(true).build();
        Perfil usuario = Perfil.builder().id(2L).nombre("USUARIO").activo(true).build();
        List<Perfil> visibles = List.of(admin, usuario);

        List<PerfilResponse> expected = List.of(
                PerfilResponse.builder().id(1L).nombre("ADMIN").activo(true).build(),
                PerfilResponse.builder().id(2L).nombre("USUARIO").activo(true).build()
        );

        when(perfilRepository.findByNombreNotIgnoreCase("SUPERADMIN")).thenReturn(visibles);
        when(perfilMapper.toResponseList(visibles)).thenReturn(expected);

        List<PerfilResponse> result = perfilService.findAll();

        assertEquals(2, result.size());
        assertEquals("ADMIN", result.get(0).getNombre());
        assertEquals("USUARIO", result.get(1).getNombre());
        verify(perfilRepository).findByNombreNotIgnoreCase("SUPERADMIN");
    }
}
