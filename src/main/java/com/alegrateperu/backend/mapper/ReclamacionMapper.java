package com.alegrateperu.backend.mapper;

import com.alegrateperu.backend.dto.ReclamacionResponse;
import com.alegrateperu.backend.entity.Reclamacion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ReclamacionMapper {

    @Mapping(source = "usuario.id", target = "usuarioId")
    @Mapping(source = "donacion.id", target = "donacionId")
    @Mapping(source = "usuarioAtendio.id", target = "usuarioAtendioId")
    ReclamacionResponse toResponse(Reclamacion reclamacion);

    List<ReclamacionResponse> toResponseList(List<Reclamacion> reclamaciones);
}
