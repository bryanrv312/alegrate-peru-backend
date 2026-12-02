package com.alegrateperu.backend.service.impl;

import com.alegrateperu.backend.dto.PerfilResponse;
import com.alegrateperu.backend.mapper.PerfilMapper;
import com.alegrateperu.backend.repository.PerfilRepository;
import com.alegrateperu.backend.service.PerfilService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class PerfilServiceImpl implements PerfilService {

    private static final String PERFIL_SUPERADMIN = "SUPERADMIN";

    private final PerfilRepository perfilRepository;
    private final PerfilMapper perfilMapper;

    @Override
    @Transactional(readOnly = true)
    public List<PerfilResponse> findAll() {
        return perfilMapper.toResponseList(perfilRepository.findByNombreNotIgnoreCase(PERFIL_SUPERADMIN));
    }
}
