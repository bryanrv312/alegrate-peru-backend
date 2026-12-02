package com.alegrateperu.backend.mapper;

import com.alegrateperu.backend.dto.CausaRequest;
import com.alegrateperu.backend.dto.CausaResponse;
import com.alegrateperu.backend.dto.DesgloseMetaItemDto;
import com.alegrateperu.backend.entity.Causa;
import com.alegrateperu.backend.entity.DesgloseMetaItem;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CausaMapper {

    DesgloseMetaItem toItemEntity(DesgloseMetaItemDto dto);

    DesgloseMetaItemDto toItemDto(DesgloseMetaItem item);

    List<DesgloseMetaItem> toItemEntityList(List<DesgloseMetaItemDto> items);

    @Mapping(target = "recaudadoBrutoSoles", ignore = true)
    @Mapping(target = "recaudadoNetoSoles", ignore = true)
    @Mapping(target = "cantidadDonaciones", ignore = true)
    CausaResponse toResponse(Causa causa);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "fechaCreacion", ignore = true)
    @Mapping(target = "historiasSociales", ignore = true)
    @Mapping(target = "donaciones", ignore = true)
    Causa toEntity(CausaRequest request);
}
