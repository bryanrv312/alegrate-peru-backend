package com.alegrateperu.backend.service.impl;

import com.alegrateperu.backend.dto.PerfilRequest;
import com.alegrateperu.backend.dto.PerfilResponse;
import com.alegrateperu.backend.entity.Perfil;
import com.alegrateperu.backend.exception.BusinessException;
import com.alegrateperu.backend.exception.ResourceNotFoundException;
import com.alegrateperu.backend.mapper.PerfilMapper;
import com.alegrateperu.backend.repository.PerfilRepository;
import com.alegrateperu.backend.service.PerfilService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PerfilServiceImpl implements PerfilService {

    private final PerfilRepository perfilRepository;
    private final PerfilMapper perfilMapper;

    @Override
    @Transactional(readOnly = true)
    public List<PerfilResponse> findAll() {
        return perfilMapper.toResponseList(perfilRepository.findAll());
    }

    @Override
    @Transactional(readOnly = true)
    public PerfilResponse findById(Long id) {
        return perfilMapper.toResponse(getPerfilOrThrow(id));
    }

    @Override
    @Transactional
    public PerfilResponse create(PerfilRequest request) {
        String nombreNormalizado = normalizeName(request.getNombre());
        if (perfilRepository.existsByNombre(nombreNormalizado)) {
            throw new BusinessException(
                    "Ya existe un perfil con el nombre: " + nombreNormalizado,
                    HttpStatus.CONFLICT);
        }

        Perfil perfil = perfilMapper.toEntity(request);
        perfil.setNombre(nombreNormalizado);

        return perfilMapper.toResponse(perfilRepository.save(perfil));
    }

    @Override
    @Transactional
    public PerfilResponse update(Long id, PerfilRequest request) {
        Perfil existing = getPerfilOrThrow(id);
        String nombreNormalizado = normalizeName(request.getNombre());

        if (!existing.getNombre().equalsIgnoreCase(nombreNormalizado)
                && perfilRepository.existsByNombre(nombreNormalizado)) {
            throw new BusinessException(
                    "Ya existe un perfil con el nombre: " + nombreNormalizado,
                    HttpStatus.CONFLICT);
        }

        existing.setNombre(nombreNormalizado);
        existing.setDescripcion(request.getDescripcion());
        if (request.getActivo() != null) {
            existing.setActivo(request.getActivo());
        }

        return perfilMapper.toResponse(perfilRepository.save(existing));
    }

    @Override
    @Transactional
    public void delete(Long id) {
        Perfil existing = getPerfilOrThrow(id);
        if (existing.getUsuarios() != null && !existing.getUsuarios().isEmpty()) {
            throw new BusinessException(
                    "No se puede eliminar el perfil porque tiene usuarios asociados",
                    HttpStatus.CONFLICT);
        }
        perfilRepository.delete(existing);
    }

    private Perfil getPerfilOrThrow(Long id) {
        return perfilRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Perfil no encontrado con id: " + id));
    }

    private String normalizeName(String nombre) {
        return nombre.trim().toUpperCase();
    }
}
