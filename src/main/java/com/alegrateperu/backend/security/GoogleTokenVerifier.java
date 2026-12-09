package com.alegrateperu.backend.security;

import com.alegrateperu.backend.dto.GoogleAuthRequest;
import com.alegrateperu.backend.exception.BusinessException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Locale;

/**
 * Valida tokens OAuth / ID Tokens emitidos por Google contra los endpoints oficiales de Google.
 */
@Component
public class GoogleTokenVerifier {

    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;
    private final String googleClientId;
    private final String googleClientSecret;

    public GoogleTokenVerifier(
            ObjectMapper objectMapper,
            @Value("${google.client-id:}") String googleClientId,
            @Value("${google.client-secret:}") String googleClientSecret
    ) {
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
        this.googleClientId = googleClientId != null ? googleClientId.trim() : "";
        this.googleClientSecret = googleClientSecret != null ? googleClientSecret.trim() : "";
    }

    public GoogleUserInfo verify(GoogleAuthRequest request) {
        if (request == null) {
            throw new BusinessException("Solicitud de Google vacía.", HttpStatus.BAD_REQUEST);
        }
        if (StringUtils.hasText(request.getCode())) {
            return verifyAuthorizationCode(request.getCode().trim(), request.getRedirectUri());
        }
        if (StringUtils.hasText(request.getIdToken())) {
            return verifyIdToken(request.getIdToken().trim());
        }
        if (StringUtils.hasText(request.getAccessToken())) {
            return verifyAccessToken(request.getAccessToken().trim());
        }
        throw new BusinessException(
                "Debes enviar credenciales válidas de Google (accessToken, idToken o code).",
                HttpStatus.BAD_REQUEST
        );
    }

    private GoogleUserInfo verifyAuthorizationCode(String code, String redirectUri) {
        if (!StringUtils.hasText(googleClientId) || !StringUtils.hasText(googleClientSecret)) {
            throw new BusinessException(
                    "El servidor no tiene configurado GOOGLE_CLIENT_SECRET para intercambio por código.",
                    HttpStatus.SERVICE_UNAVAILABLE
            );
        }

        String effectiveRedirect = StringUtils.hasText(redirectUri) ? redirectUri.trim() : "postmessage";
        String form = "code=" + encode(code)
                + "&client_id=" + encode(googleClientId)
                + "&client_secret=" + encode(googleClientSecret)
                + "&redirect_uri=" + encode(effectiveRedirect)
                + "&grant_type=authorization_code";

        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("https://oauth2.googleapis.com/token"))
                .timeout(Duration.ofSeconds(15))
                .header("Content-Type", "application/x-www-form-urlencoded")
                .POST(HttpRequest.BodyPublishers.ofString(form))
                .build();

        JsonNode json = sendJson(req, "No se pudo intercambiar el código de autorización con Google.");
        String idToken = json.path("id_token").asText("");
        if (StringUtils.hasText(idToken)) {
            return verifyIdToken(idToken);
        }
        String accessToken = json.path("access_token").asText("");
        if (StringUtils.hasText(accessToken)) {
            return verifyAccessToken(accessToken);
        }
        throw new BusinessException("Google no devolvió un token válido.", HttpStatus.UNAUTHORIZED);
    }

    private GoogleUserInfo verifyIdToken(String idToken) {
        HttpRequest req = HttpRequest.newBuilder()
                .uri(URI.create("https://oauth2.googleapis.com/tokeninfo?id_token=" + encode(idToken)))
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();

        JsonNode info = sendJson(req, "Token de Google inválido o expirado.");
        String iss = info.path("iss").asText("");
        if (!"accounts.google.com".equals(iss) && !"https://accounts.google.com".equals(iss)) {
            throw new BusinessException("Emisor de token de Google no válido.", HttpStatus.UNAUTHORIZED);
        }
        assertAudience(info.path("aud").asText(""));
        assertEmailVerified(info.path("email_verified").asText(""));

        return extractUserInfo(info);
    }

    private GoogleUserInfo verifyAccessToken(String accessToken) {
        HttpRequest tokenInfoReq = HttpRequest.newBuilder()
                .uri(URI.create("https://oauth2.googleapis.com/tokeninfo?access_token=" + encode(accessToken)))
                .timeout(Duration.ofSeconds(15))
                .GET()
                .build();

        JsonNode tokenInfo = sendJson(tokenInfoReq, "Token de acceso de Google inválido o expirado.");
        String aud = tokenInfo.path("aud").asText("");
        String azp = tokenInfo.path("azp").asText("");
        assertAudience(StringUtils.hasText(aud) ? aud : azp);

        HttpRequest userInfoReq = HttpRequest.newBuilder()
                .uri(URI.create("https://www.googleapis.com/oauth2/v3/userinfo"))
                .timeout(Duration.ofSeconds(15))
                .header("Authorization", "Bearer " + accessToken)
                .GET()
                .build();

        JsonNode userInfo = sendJson(userInfoReq, "No se pudo consultar el perfil de Google.");
        assertEmailVerified(userInfo.path("email_verified").asText(""));

        return extractUserInfo(userInfo);
    }

    private void assertAudience(String tokenAud) {
        if (StringUtils.hasText(googleClientId) && !googleClientId.equals(tokenAud)) {
            throw new BusinessException(
                    "El token de Google no pertenece a esta aplicación.",
                    HttpStatus.UNAUTHORIZED
            );
        }
    }

    private void assertEmailVerified(String rawVerified) {
        if (!"true".equalsIgnoreCase(rawVerified)) {
            throw new BusinessException(
                    "Tu cuenta de Google debe tener el correo verificado.",
                    HttpStatus.UNAUTHORIZED
            );
        }
    }

    private GoogleUserInfo extractUserInfo(JsonNode node) {
        String email = node.path("email").asText("").trim().toLowerCase(Locale.ROOT);
        if (!StringUtils.hasText(email)) {
            throw new BusinessException(
                    "Google no proporcionó un correo electrónico válido.",
                    HttpStatus.BAD_REQUEST
            );
        }
        String name = node.path("name").asText("").trim();
        if (!StringUtils.hasText(name)) {
            int at = email.indexOf('@');
            name = at > 0 ? email.substring(0, at) : "Usuario Google";
        }
        if (name.length() > 100) {
            name = name.substring(0, 100).trim();
        }
        String sub = node.path("sub").asText("");
        return new GoogleUserInfo(email, name, sub);
    }

    private JsonNode sendJson(HttpRequest request, String errorMessage) {
        try {
            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new BusinessException(errorMessage, HttpStatus.UNAUTHORIZED);
            }
            return objectMapper.readTree(response.body());
        } catch (BusinessException ex) {
            throw ex;
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new BusinessException("Se interrumpió la validación con Google.", HttpStatus.BAD_GATEWAY);
        } catch (IOException ex) {
            throw new BusinessException("No se pudo conectar con los servidores de Google.", HttpStatus.BAD_GATEWAY);
        }
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

    public record GoogleUserInfo(String email, String name, String sub) {
    }
}
