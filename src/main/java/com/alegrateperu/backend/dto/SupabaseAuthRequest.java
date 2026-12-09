package com.alegrateperu.backend.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SupabaseAuthRequest {

    @NotBlank(message = "El token de Supabase es obligatorio")
    private String accessToken;

    private String nombre;
}
