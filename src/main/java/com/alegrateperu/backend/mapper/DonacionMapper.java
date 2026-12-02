package com.alegrateperu.backend.mapper;

import com.alegrateperu.backend.dto.DonacionPublicResponse;
import com.alegrateperu.backend.dto.DonacionResponse;
import com.alegrateperu.backend.entity.Donacion;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface DonacionMapper {

    String DONANTE_ANONIMO = "Donante anónimo";

    @Mapping(source = "causa.id", target = "causaId")
    @Mapping(source = "causa.titular", target = "causaTitulo")
    @Mapping(source = "usuario.id", target = "usuarioId")
    @Mapping(source = "fechaCreacion", target = "creadoEn")
    DonacionResponse toResponse(Donacion donacion);

    List<DonacionResponse> toResponseList(List<Donacion> donaciones);

    @Mapping(source = "fechaCreacion", target = "creadoEn")
    @Mapping(target = "nombreDonante", expression = "java(Boolean.TRUE.equals(donacion.getEsAnonimo()) ? DONANTE_ANONIMO : donacion.getNombreDonante())")
    DonacionPublicResponse toPublicResponse(Donacion donacion);

    List<DonacionPublicResponse> toPublicResponseList(List<Donacion> donaciones);
}
