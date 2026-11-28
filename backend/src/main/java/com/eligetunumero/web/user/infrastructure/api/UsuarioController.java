package com.eligetunumero.web.user.infrastructure.api;

import com.eligetunumero.web.common.config.GoogleConfig;
import com.eligetunumero.web.common.mediator.Mediator;
import com.eligetunumero.web.user.application.command.create.CreateUserByCodeRequest;
import com.eligetunumero.web.user.application.command.create.CreateUserByCodeResponse;
import com.eligetunumero.web.user.application.command.update.ActualizarPerfilRequest;
import com.eligetunumero.web.user.application.command.update.ActualizarPerfilResponse;
import com.eligetunumero.web.user.application.command.desactivar.DesactivarRequest;
import com.eligetunumero.web.user.application.query.getDataUser.GetDataUserRequest;
import com.eligetunumero.web.user.application.query.getDataUser.GetDataUserResponse;
import com.eligetunumero.web.user.application.query.getUserByToken.GetUserByTokenRequest;
import com.eligetunumero.web.user.application.query.getUserByToken.GetUserByTokenResponse;
import com.eligetunumero.web.user.infrastructure.api.dto.ActualizarPerfilDto;
import com.eligetunumero.web.user.infrastructure.api.dto.DataUserDto;
import com.eligetunumero.web.user.infrastructure.api.dto.UsuarioResponseDto;
import com.eligetunumero.web.user.infrastructure.api.mapper.UserMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;

@RestController
@RequestMapping("/api/v1/usuarios")
@RequiredArgsConstructor
@Slf4j
public class UsuarioController implements UserApi {

    private final Mediator mediator;
    private final UserMapper userMapper;
    private final GoogleConfig googleOAuthClient;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    private static final String COOKIE_STATE = "oauth_state";
    private static final SecureRandom RANDOM = new SecureRandom();

    @GetMapping("/login")
    public ResponseEntity<Void> login() {

        String state = nuevoState();
        String urlDeGoogle = googleOAuthClient.construirUrlDeLogin(state);
        return ResponseEntity.status(HttpStatus.FOUND)
                .header(HttpHeaders.LOCATION, urlDeGoogle)
                .header(HttpHeaders.SET_COOKIE, cookieState(state, Duration.ofMinutes(10)).toString())
                .build();

    }

    @GetMapping("/callback")
    public ResponseEntity<Void> callback(
            @RequestParam(required = false) String code,
            @RequestParam(required = false) String state,
            @CookieValue(name = COOKIE_STATE, required = false) String stateGuardado
    ) {

        String borrarCookie = cookieState("", Duration.ZERO).toString();

        if (code == null || !stateValido(state, stateGuardado)) {
            return ResponseEntity.status(HttpStatus.FOUND)
                    .header(HttpHeaders.LOCATION, frontendUrl + "/login.html?error=1")
                    .header(HttpHeaders.SET_COOKIE, borrarCookie)
                    .build();
        }

        try {
            CreateUserByCodeResponse response = mediator.dispatch(new CreateUserByCodeRequest(code));
            return ResponseEntity.status(HttpStatus.FOUND)
                    .header(HttpHeaders.LOCATION, frontendUrl + "/me.html#token=" + response.getToken())
                    .header(HttpHeaders.SET_COOKIE, borrarCookie)
                    .build();

        } catch (RuntimeException e) {
            log.warn("No se pudo completar el login con Google: {}", e.getMessage());
            return ResponseEntity.status(HttpStatus.FOUND)
                    .header(HttpHeaders.LOCATION, frontendUrl + "/login.html?error=1")
                    .header(HttpHeaders.SET_COOKIE, borrarCookie)
                    .build();
        }
    }

    private static String nuevoState() {
        byte[] bytes = new byte[32];
        RANDOM.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    // Comparación en tiempo constante
    private static boolean stateValido(String recibido, String guardado) {
        return recibido != null && guardado != null && !guardado.isEmpty()
                && MessageDigest.isEqual(recibido.getBytes(StandardCharsets.UTF_8), guardado.getBytes(StandardCharsets.UTF_8));
    }

    private ResponseCookie cookieState(String valor, Duration duracion) {
        return ResponseCookie.from(COOKIE_STATE, valor)
                .httpOnly(true)
                .secure(frontendUrl.startsWith("https://"))
                .sameSite("Lax")
                .path("/api/v1/usuarios")
                .maxAge(duracion)
                .build();
    }

    @GetMapping("/me")
    @Transactional(readOnly = true)
    public ResponseEntity<UsuarioResponseDto> getUserByToken(@RequestHeader("Authorization") String authorization) {

        GetUserByTokenResponse response = mediator.dispatch(new GetUserByTokenRequest(authorization));
        UsuarioResponseDto user = userMapper.mapperToUsuarioResponseDtoByGetByToken(response);

        return ResponseEntity.ok(user);

    }

    @PutMapping("/me/perfil")
    @Transactional
    public ResponseEntity<UsuarioResponseDto> userUpdated (
            @RequestHeader("Authorization") String authorization,
            @Valid @RequestBody ActualizarPerfilDto body
    ) {

        ActualizarPerfilRequest request = userMapper.mapperToActualizarRequest(authorization, body);
        ActualizarPerfilResponse response = mediator.dispatch(request);

        UsuarioResponseDto user = userMapper.mapperToUsuarioResponseDtoByActualizarUser(response);

        return ResponseEntity.ok(user);
    }

    @GetMapping("/me/data")
    public ResponseEntity<DataUserDto> getDataUser (
            @RequestHeader("Authorization") String authorization
    ) {

        log.info("Obteniendo datos del usuario");

        GetDataUserResponse response = mediator.dispatch(new GetDataUserRequest(authorization));
        DataUserDto dataUserDto = response.getDataUser();

        log.info("Obtuvo datos del usuario");

        return ResponseEntity.ok(dataUserDto);
    }

    @PostMapping("/me/desactivar")
    public ResponseEntity<Void> desactivar(
            @RequestHeader("Authorization") String authorization
    ) {

        log.info("Desactivando datos del usuario");

        mediator.dispatch(new DesactivarRequest(authorization));

        log.info("Desactivado datos del usuario");

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

}
