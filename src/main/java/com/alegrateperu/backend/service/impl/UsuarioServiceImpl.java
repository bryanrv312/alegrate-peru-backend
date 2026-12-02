package com.alegrateperu.backend.service.impl;

import com.alegrateperu.backend.dto.UsuarioRequest;
import com.alegrateperu.backend.dto.UsuarioResponse;
import com.alegrateperu.backend.dto.UsuarioUpdateRequest;
import com.alegrateperu.backend.entity.Perfil;
import com.alegrateperu.backend.entity.Usuario;
import com.alegrateperu.backend.exception.BusinessException;
import com.alegrateperu.backend.exception.ResourceNotFoundException;
import com.alegrateperu.backend.mapper.UsuarioMapper;
import com.alegrateperu.backend.repository.PerfilRepository;
import com.alegrateperu.backend.repository.UsuarioRepository;
import com.alegrateperu.backend.service.UsuarioService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioServiceImpl implements UsuarioService {

    private static final String PERFIL_SUPERADMIN = "SUPERADMIN";

    private final UsuarioRepository usuarioRepository;
    private final PerfilRepository perfilRepository;
    private final UsuarioMapper usuarioMapper;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional(readOnly = true)
    public List<UsuarioResponse> findAll() {
        List<Usuario> visibles = usuarioRepository.findAll().stream()
                .filter(usuario -> !isSuperadmin(usuario.getPerfil()))
                .toList();
        return usuarioMapper.toResponseList(visibles);
    }

    @Override
    @Transactional(readOnly = true)
    public UsuarioResponse findById(Long id) {
        Usuario usuario = getUsuarioOrThrow(id);
        assertNotSuperadmin(usuario.getPerfil());
        return usuarioMapper.toResponse(usuario);
    }

    @Override
    @Transactional
    public UsuarioResponse create(UsuarioRequest request) {
        Perfil perfil = getPerfilOrThrow(request.getIdPerfil());
        assertNotSuperadmin(perfil);

        if (usuarioRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("El email ya se encuentra registrado", HttpStatus.CONFLICT);
        }

        Usuario usuario = usuarioMapper.toEntity(request);
        usuario.setPassword(passwordEncoder.encode(request.getPassword()));
        usuario.setPerfil(perfil);

        return usuarioMapper.toResponse(usuarioRepository.save(usuario));
    }

    @Override
    @Transactional
    public UsuarioResponse update(Long id, UsuarioUpdateRequest request) {
        Usuario existing = getUsuarioOrThrow(id);
        assertNotSuperadmin(existing.getPerfil());

        Perfil perfil = getPerfilOrThrow(request.getIdPerfil());
        assertNotSuperadmin(perfil);

        if (!existing.getEmail().equalsIgnoreCase(request.getEmail())
                && usuarioRepository.existsByEmail(request.getEmail())) {
            throw new BusinessException("El email ya se encuentra registrado", HttpStatus.CONFLICT);
        }

        existing.setNombre(request.getNombre());
        existing.setEmail(request.getEmail());
        existing.setPerfil(perfil);

        if (request.getActivo() != null) {
            existing.setActivo(request.getActivo());
        }
        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            existing.setPassword(passwordEncoder.encode(request.getPassword()));
        }

        return usuarioMapper.toResponse(usuarioRepository.save(existing));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Usuario existing = getUsuarioOrThrow(id);
        assertNotSuperadmin(existing.getPerfil());
        usuarioRepository.delete(existing);
    }

    private Usuario getUsuarioOrThrow(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado con id: " + id));
    }

    private Perfil getPerfilOrThrow(Long idPerfil) {
        return perfilRepository.findById(idPerfil)
                .orElseThrow(() -> new ResourceNotFoundException("Perfil no encontrado con id: " + idPerfil));
    }

    private boolean isSuperadmin(Perfil perfil) {
        return perfil != null && PERFIL_SUPERADMIN.equalsIgnoreCase(perfil.getNombre());
    }

    private void assertNotSuperadmin(Perfil perfil) {
        if (isSuperadmin(perfil)) {
            throw new BusinessException("Operación no permitida sobre perfil SUPERADMIN", HttpStatus.FORBIDDEN);
        }
    }
}
