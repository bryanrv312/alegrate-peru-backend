package com.alegrateperu.backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class AuthResponse {

    private String token;

    // Si no pones @Builder.Default, Lombok ignora el = "Bearer" y te deja el campo
    // tipo en null al usar .builder().
    @Builder.Default
    private String tipo = "Bearer";

    private Long id;
    private String nombre;
    private String email;
    private String perfil;
}
