package com.eligetunumero.web.common.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Map;
import java.util.function.Supplier;

@Service
public class GoogleConfig {

    private static final String AUTH_URL = "https://accounts.google.com/o/oauth2/v2/auth";
    private static final String TOKEN_URL = "https://oauth2.googleapis.com/token";
    private static final String USERINFO_URL = "https://www.googleapis.com/oauth2/v3/userinfo";
    private static final int NOMBRE_MAX = 120; // largo de la columna usuarios.nombre

    private static final ParameterizedTypeReference<Map<String, Object>> MAPA =
            new ParameterizedTypeReference<>() {};

    private final RestClient restClient = RestClient.create();

    @Value("${google.oauth.client-id}")
    private String clientId;

    @Value("${google.oauth.client-secret}")
    private String clientSecret;

    @Value("${google.oauth.redirect-uri}")
    private String redirectUri;

    /**
     * URL a la que redirigís al usuario para que inicie sesión con Google.
     * CAMBIO: ahora recibe "state", un valor aleatorio que Google devuelve tal cual en el callback; sirve para comprobar
     * que el inicio de sesión lo empezó este mismo navegador (protección contra login CSRF).
     */
    public String construirUrlDeLogin(String state) {
        return UriComponentsBuilder.fromUriString(AUTH_URL)
                .queryParam("client_id", clientId)
                .queryParam("redirect_uri", redirectUri)
                .queryParam("response_type", "code")
                .queryParam("scope", "openid email profile")
                .queryParam("state", state)
                .build()
                .encode()
                .toUriString();
    }

    public String intercambiarCodigoPorAccessToken(String code) {
        if (code == null || code.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Falta el código de autorización");
        }

        // El endpoint de tokens de Google espera application/x-www-form-urlencoded.
        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("code", code);
        form.add("client_id", clientId);
        form.add("client_secret", clientSecret);
        form.add("redirect_uri", redirectUri);
        form.add("grant_type", "authorization_code");

        Map<String, Object> respuesta = llamarAGoogle(() -> restClient.post()
                .uri(TOKEN_URL)
                .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                .body(form)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                    throw new ResponseStatusException(HttpStatus.UNAUTHORIZED,
                            "Google rechazó el código (inválido, vencido o ya usado)");
                })
                .body(MAPA));

        String accessToken = texto(respuesta.get("access_token"));
        if (accessToken == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Google no devolvió un access token");
        }
        return accessToken;
    }

    public GoogleUserInfo obtenerDatosDeUsuario(String accessToken) {
        Map<String, Object> datos = llamarAGoogle(() -> restClient.get()
                .uri(USERINFO_URL)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken)
                .retrieve()
                .onStatus(HttpStatusCode::is4xxClientError, (req, res) -> {
                    throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Google rechazó el access token");
                })
                .body(MAPA));

        String googleId = texto(datos.get("sub"));
        String email = texto(datos.get("email"));
        if (googleId == null || email == null) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Google no devolvió el id o el email del usuario");
        }

        // Se busca al usuario por email, así que solo sirve un email verificado.
        if (!esVerdadero(datos.get("email_verified"))) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "El email de la cuenta de Google no está verificado");
        }

        // given_name puede faltar en algunas cuentas: se cae a "name" y, si
        // tampoco está, a lo que va antes de la "@" del email.
        String nombre = primeroNoVacio(
                texto(datos.get("given_name")),
                texto(datos.get("name")),
                antesDeArroba(email));
        if (nombre.length() > NOMBRE_MAX) {
            nombre = nombre.substring(0, NOMBRE_MAX);
        }

        return new GoogleUserInfo(
                googleId,                           // id único de Google
                email,
                nombre,
                texto(datos.get("family_name")),    // apellido
                texto(datos.get("picture"))
        );
    }

    /** Ejecuta la llamada y traduce fallos de red / 5xx / respuesta vacía a un 502. */
    private Map<String, Object> llamarAGoogle(Supplier<Map<String, Object>> llamada) {
        try {
            Map<String, Object> respuesta = llamada.get();
            if (respuesta == null) {
                throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Google devolvió una respuesta vacía");
            }
            return respuesta;
        } catch (RestClientException e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "No se pudo comunicar con Google", e);
        }
    }

    private static String texto(Object valor) {
        return valor instanceof String s && !s.isBlank() ? s.trim() : null;
    }

    private static String antesDeArroba(String email) {
        int index = email.indexOf('@');
        return index > 0 ? email.substring(0, index) : email;
    }

    private static boolean esVerdadero(Object valor) {
        return Boolean.TRUE.equals(valor) || "true".equalsIgnoreCase(String.valueOf(valor));
    }

    private static String primeroNoVacio(String... valores) {
        for (String valor : valores) {
            if (valor != null && !valor.isBlank()) {
                return valor;
            }
        }
        return "";
    }

    public record GoogleUserInfo(
            String googleId,
            String email,
            String nombre,
            String apellido,
            String fotoUrl
    ) {}
}
