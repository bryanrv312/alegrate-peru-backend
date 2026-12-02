package com.alegrateperu.backend.service;

import com.alegrateperu.backend.dto.PerfilResponse;

import java.util.List;

public interface PerfilService {

    List<PerfilResponse> findAll();
}
