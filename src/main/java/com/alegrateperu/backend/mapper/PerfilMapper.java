package com.alegrateperu.backend.mapper;

import com.alegrateperu.backend.dto.PerfilRequest;
import com.alegrateperu.backend.dto.PerfilResponse;
import com.alegrateperu.backend.entity.Perfil;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PerfilMapper {

    PerfilResponse toResponse(Perfil perfil);

    List<PerfilResponse> toResponseList(List<Perfil> perfiles);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "usuarios", ignore = true)
    @Mapping(target = "activo", expression = "java(request.getActivo() != null ? request.getActivo() : Boolean.TRUE)")
    Perfil toEntity(PerfilRequest request);
}
