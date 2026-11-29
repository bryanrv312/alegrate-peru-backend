package com.alegrateperu.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PerfilResponse {

    private Long id;
    private String nombre;
    private String descripcion;
    private Boolean activo;
}
