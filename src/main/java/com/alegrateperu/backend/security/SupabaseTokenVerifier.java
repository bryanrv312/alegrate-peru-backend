package com.alegrateperu.backend.security;

import com.alegrateperu.backend.exception.BusinessException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.Locale;

/**
 * Valida tokens de sesión emitidos por Supabase GoTrue contra /auth/v1/user
 * y exige que el correo electrónico haya sido confirmado.
 */
@Component
public class SupabaseTokenVerifier {

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;
    private final String supabaseUrl;
    private final String supabaseApiKey;

    public SupabaseTokenVerifier(
            ObjectMapper objectMapper,
            @Value("${supabase.url:https://supabase.alegrateperu.com}") String supabaseUrl,
            @Value("${supabase.apikey:sb_publishable_lRnAxrW9vT4g83hvd99Rap_uDZQwma6}") String supabaseApiKey
    ) {
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.supabaseUrl = (supabaseUrl != null ? supabaseUrl.trim() : "").replaceAll("/+$", "");
        this.supabaseApiKey = supabaseApiKey != null ? supabaseApiKey.trim() : "";
    }

    public SupabaseUserInfo verify(String accessToken, String fallbackName) {
        if (!StringUtils.hasText(accessToken)) {
            throw new BusinessException("El token de Supabase es obligatorio.", HttpStatus.BAD_REQUEST);
        }
        if (!StringUtils.hasText(supabaseUrl) || !StringUtils.hasText(supabaseApiKey)) {
            throw new BusinessException(
                    "Supabase Auth no está configurado en el servidor.",
                    HttpStatus.SERVICE_UNAVAILABLE
            );
        }

        HttpRequest httpRequest = HttpRequest.newBuilder()
                .uri(URI.create(supabaseUrl + "/auth/v1/user"))
                .timeout(Duration.ofSeconds(10))
                .header("Authorization", "Bearer " + accessToken.trim())
                .header("apikey", supabaseApiKey)
                .header("Accept", "application/json")
                .GET()
                .build();

        try {
            HttpResponse<String> response = httpClient.send(httpRequest, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() == 401 || response.statusCode() == 403) {
                throw new BusinessException(
                        "La sesión de Supabase no es válida o expiró.",
                        HttpStatus.UNAUTHORIZED
                );
            }
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new BusinessException(
                        "No se pudo validar la sesión con Supabase.",
                        HttpStatus.BAD_GATEWAY
                );
            }

            JsonNode json = objectMapper.readTree(response.body());
            String email = json.path("email").asText("").trim().toLowerCase(Locale.ROOT);
            if (!StringUtils.hasText(email)) {
                throw new BusinessException(
                        "La cuenta de Supabase no contiene un correo electrónico.",
                        HttpStatus.UNAUTHORIZED
                );
            }

            String emailConfirmedAt = json.path("email_confirmed_at").asText("").trim();
            String confirmedAt = json.path("confirmed_at").asText("").trim();
            if (!StringUtils.hasText(emailConfirmedAt) && !StringUtils.hasText(confirmedAt)) {
                throw new BusinessException(
                        "Debes verificar tu correo electrónico antes de continuar.",
                        HttpStatus.FORBIDDEN
                );
            }

            JsonNode meta = json.path("user_metadata");
            String name = meta.path("full_name").asText("").trim();
            if (!StringUtils.hasText(name)) {
                name = meta.path("name").asText("").trim();
            }
            if (!StringUtils.hasText(name) && StringUtils.hasText(fallbackName)) {
                name = fallbackName.trim();
            }
            if (!StringUtils.hasText(name)) {
                name = email.substring(0, email.indexOf('@'));
            }

            return new SupabaseUserInfo(email, name);
        } catch (BusinessException ex) {
            throw ex;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new BusinessException("Verificación con Supabase interrumpida.", HttpStatus.BAD_GATEWAY);
        } catch (IOException ex) {
            throw new BusinessException("No se pudo conectar con Supabase Auth.", HttpStatus.BAD_GATEWAY);
        }
    }

    public record SupabaseUserInfo(String email, String name) {
    }
}
