package com.eligetunumero.web.user.application.command.create;

import com.eligetunumero.web.common.config.GoogleConfig;
import com.eligetunumero.web.common.enums.UserStatus;
import com.eligetunumero.web.common.mediator.RequestHandler;
import com.eligetunumero.web.user.domain.port.UserRepository;
import com.eligetunumero.web.user.domain.service.JwtTokenCreatorService;
import com.eligetunumero.web.user.domain.service.UserService;
import com.eligetunumero.web.user.infrastructure.database.entity.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CreateUserByCodeHandler implements RequestHandler<CreateUserByCodeRequest, CreateUserByCodeResponse> {

    private final UserRepository userRepository;
    private final GoogleConfig googleConfig;
    private final JwtTokenCreatorService jwtTokenCreatorService;
    private final UserService userService;

    @Transactional
    @Override
    public CreateUserByCodeResponse handle(CreateUserByCodeRequest request) {

        String accessToken = googleConfig.intercambiarCodigoPorAccessToken(request.getCode());
        GoogleConfig.GoogleUserInfo dataGoogle = googleConfig.obtenerDatosDeUsuario(accessToken);

        UserEntity userEntity = userRepository.findByEmail(dataGoogle.email())
                .orElseGet(() -> userRepository.save(userService.nuevoUsuario(dataGoogle)));

        userService.validarUsuarioBan(userEntity);

        if (userEntity.getEstado().equals(UserStatus.DESACTIVADO)) {
            userEntity.setEstado(UserStatus.ACTIVO);
        }

        String token = jwtTokenCreatorService.crearToken(
                userEntity.getId(),
                userEntity.getAuthProvider().toString(),
                userEntity.getProviderId()
        );

        return new CreateUserByCodeResponse(token);
    }

    @Override
    public Class<CreateUserByCodeRequest> getRequestType() {
        return CreateUserByCodeRequest.class;
    }

}
