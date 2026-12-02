package com.alegrateperu.backend.mapper;

import com.alegrateperu.backend.dto.HistoriaCausaRequest;
import com.alegrateperu.backend.dto.HistoriaCausaResponse;
import com.alegrateperu.backend.entity.HistoriaSocial;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface HistoriaSocialMapper {

    @Mapping(source = "causa.id", target = "causaId")
    HistoriaCausaResponse toResponse(HistoriaSocial historia);

    List<HistoriaCausaResponse> toResponseList(List<HistoriaSocial> historias);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "causa", ignore = true)
    HistoriaSocial toEntity(HistoriaCausaRequest request);
}
