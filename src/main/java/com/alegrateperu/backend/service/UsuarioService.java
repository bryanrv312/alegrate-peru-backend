package com.alegrateperu.backend.service;

import com.alegrateperu.backend.dto.UsuarioRequest;
import com.alegrateperu.backend.dto.UsuarioResponse;
import com.alegrateperu.backend.dto.UsuarioUpdateRequest;

import java.util.List;

public interface UsuarioService {

    List<UsuarioResponse> findAll();

    UsuarioResponse findById(Long id);

    UsuarioResponse create(UsuarioRequest request);

    UsuarioResponse update(Long id, UsuarioUpdateRequest request);

    void delete(Long id);
}
