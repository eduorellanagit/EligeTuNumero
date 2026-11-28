package com.eligetunumero.web.user.domain.service;

import com.eligetunumero.web.common.config.GoogleConfig;
import com.eligetunumero.web.common.enums.AuthProvider;
import com.eligetunumero.web.common.enums.UserStatus;
import com.eligetunumero.web.common.exception.exceptions.EntityNotFound;
import com.eligetunumero.web.user.domain.entity.User;
import com.eligetunumero.web.user.domain.exception.InvalidToken;
import com.eligetunumero.web.user.domain.exception.UserNotActive;
import com.eligetunumero.web.user.domain.port.UserRepository;
import com.eligetunumero.web.user.infrastructure.database.entity.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final JwtTokenReaderService jwtTokenReaderService;
    private final GenerateSlugService generateSlugService;

    @Value("${app.support-email}")
    private String supportEmail;

    // ---

    public UserEntity findUserByToken (String token) {

        if(token == null || token.isBlank()) throw new InvalidToken(null);

        var dataToken = jwtTokenReaderService.leerToken(token);

        AuthProvider authProvider = AuthProvider.valueOf(dataToken.authProvider());
        String providerId = dataToken.providerId();

        UserEntity userEntity = userRepository.findByAuthProviderAndProviderId(authProvider, providerId)
                .orElseThrow(() -> new EntityNotFound("User", dataToken.id()));

        validarUsuarioActivo(userEntity);

        return userEntity;

    }

    // ---

    public void validarUsuarioBan(UserEntity userEntity) {

        if (userEntity.getEstado() == UserStatus.BANEADO) {
            throw new UserNotActive(userEntity.getId(), userEntity.getEstado());
        }

    }

    // ---

    public void validarUsuarioActivo(UserEntity userEntity) {

        if (userEntity.getEstado() == UserStatus.BANEADO || userEntity.getEstado() == UserStatus.DESACTIVADO) {
            throw new UserNotActive(userEntity.getId(), userEntity.getEstado());
        }

    }

    // ---

    public boolean noEsSoporte(UserEntity userEntity) {

        return !(userEntity != null
                && userEntity.getEmail() != null
                && userEntity.getEmail().equalsIgnoreCase(supportEmail));
    }

    // ---

    public void acreditarPlan (UserEntity userEntity, int rifasIncluidas) {
        userRepository.acreditarCreditos(userEntity.getId(), rifasIncluidas);
    }

    // ---

    public static boolean isPerfilCompleto (User user) {

        return user != null
                && tieneTexto(user.getDni())
                && tieneTexto(user.getWhatsapp())
                && tieneTexto(user.getCbu())
                && tieneTexto(user.getAlias())
                && tieneTexto(user.getTitularCuenta());

    }

    private static boolean tieneTexto (String texto) {

        return texto != null && !texto.isBlank();

    }

    // --- Configuracion de la cuenta de un nuevo usuario

    public UserEntity nuevoUsuario (GoogleConfig.GoogleUserInfo dataGoogle) {
        UserEntity user = new UserEntity();
        user.setNombre(dataGoogle.nombre());
        user.setEmail(dataGoogle.email());
        user.setSlug(generateSlugService.createSlug(dataGoogle.email()));
        user.setAuthProvider(AuthProvider.GOOGLE);
        user.setProviderId(dataGoogle.googleId());
        user.setCreditos(1);
        user.setEstado(UserStatus.ACTIVO);
        return user;
    }

}
