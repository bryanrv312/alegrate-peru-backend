package com.alegrateperu.backend.service;

import com.alegrateperu.backend.dto.PerfilRequest;
import com.alegrateperu.backend.dto.PerfilResponse;

import java.util.List;

public interface PerfilService {

    List<PerfilResponse> findAll();

    PerfilResponse findById(Long id);

    PerfilResponse create(PerfilRequest request);

    PerfilResponse update(Long id, PerfilRequest request);

    void delete(Long id);
}
