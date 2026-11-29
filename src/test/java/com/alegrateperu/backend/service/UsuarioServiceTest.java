package com.alegrateperu.backend.service;

import com.alegrateperu.backend.dto.UsuarioRequest;
import com.alegrateperu.backend.dto.UsuarioResponse;
import com.alegrateperu.backend.dto.UsuarioUpdateRequest;
import com.alegrateperu.backend.entity.Perfil;
import com.alegrateperu.backend.entity.Usuario;
import com.alegrateperu.backend.mapper.UsuarioMapper;
import com.alegrateperu.backend.repository.PerfilRepository;
import com.alegrateperu.backend.repository.UsuarioRepository;
import com.alegrateperu.backend.service.impl.UsuarioServiceImpl;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioServiceTest {

    @Mock
    private UsuarioRepository usuarioRepository;

    @Mock
    private PerfilRepository perfilRepository;

    @Mock
    private UsuarioMapper usuarioMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UsuarioServiceImpl usuarioService;

    @Test
    void createEncodesPasswordAndAssignsPerfil() {
        UsuarioRequest request = UsuarioRequest.builder()
                .nombre("Carlos")
                .email("carlos@example.com")
                .password("plainPass")
                .idPerfil(1L)
                .build();

        Perfil perfil = Perfil.builder().id(1L).nombre("ADMIN").activo(true).build();
        Usuario mapped = Usuario.builder().nombre("Carlos").email("carlos@example.com").activo(true).build();
        Usuario saved = Usuario.builder().id(5L).nombre("Carlos").email("carlos@example.com").password("hash").perfil(perfil).activo(true).build();
        UsuarioResponse expected = UsuarioResponse.builder().id(5L).nombre("Carlos").email("carlos@example.com").activo(true).build();

        when(usuarioRepository.existsByEmail("carlos@example.com")).thenReturn(false);
        when(perfilRepository.findById(1L)).thenReturn(Optional.of(perfil));
        when(usuarioMapper.toEntity(request)).thenReturn(mapped);
        when(passwordEncoder.encode("plainPass")).thenReturn("hash");
        when(usuarioRepository.save(mapped)).thenReturn(saved);
        when(usuarioMapper.toResponse(saved)).thenReturn(expected);

        UsuarioResponse result = usuarioService.create(request);

        assertEquals("hash", mapped.getPassword());
        assertEquals(perfil, mapped.getPerfil());
        assertEquals(5L, result.getId());
    }

    @Test
    void updatePreservesExistingPasswordWhenBlank() {
        Perfil perfil = Perfil.builder().id(2L).nombre("USUARIO").activo(true).build();
        Usuario existing = Usuario.builder()
                .id(5L)
                .nombre("Carlos")
                .email("carlos@example.com")
                .password("existingHash")
                .activo(true)
                .perfil(perfil)
                .build();

        UsuarioUpdateRequest request = UsuarioUpdateRequest.builder()
                .nombre("Carlos Updated")
                .email("carlos@example.com")
                .password("")
                .activo(true)
                .idPerfil(2L)
                .build();

        UsuarioResponse expected = UsuarioResponse.builder().id(5L).nombre("Carlos Updated").email("carlos@example.com").build();

        when(usuarioRepository.findById(5L)).thenReturn(Optional.of(existing));
        when(perfilRepository.findById(2L)).thenReturn(Optional.of(perfil));
        when(usuarioRepository.save(existing)).thenReturn(existing);
        when(usuarioMapper.toResponse(existing)).thenReturn(expected);

        UsuarioResponse result = usuarioService.update(5L, request);

        assertEquals("existingHash", existing.getPassword());
        assertEquals("Carlos Updated", result.getNombre());
        verify(passwordEncoder, never()).encode("");
    }
}
