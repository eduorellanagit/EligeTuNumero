package com.eligetunumero.web.user.application.command.update;

import com.eligetunumero.web.common.mediator.RequestHandler;
import com.eligetunumero.web.user.domain.port.UserRepository;
import com.eligetunumero.web.user.domain.service.BankLookupService;
import com.eligetunumero.web.user.domain.service.UserService;
import com.eligetunumero.web.user.infrastructure.database.entity.UserEntity;
import com.eligetunumero.web.user.infrastructure.database.mapper.UserEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ActualizarPerfilHandler implements RequestHandler<ActualizarPerfilRequest, ActualizarPerfilResponse> {

    private final UserService userService;
    private final UserRepository userRepository;
    private final UserEntityMapper userEntityMapper;
    private final BankLookupService bankLookupService;

    @Override
    public ActualizarPerfilResponse handle(ActualizarPerfilRequest request) {

        String token = request.getToken();
        UserEntity user = userService.findUserByToken(token);

        user.setNombre(request.getNombre().trim());
        user.setDni(request.getDni().trim());
        user.setWhatsapp(request.getWhatsapp().trim());
        user.setNombreBanco(bankLookupService.getBankName(request.getCbu()));
        user.setAlias(request.getAlias().trim());
        user.setCbu(request.getCbu().trim());
        user.setTitularCuenta(request.getTitularCuenta().trim());

        userRepository.save(user);

        return new ActualizarPerfilResponse(userEntityMapper.mapToUser(user));

    }

    @Override
    public Class<ActualizarPerfilRequest> getRequestType() {
        return ActualizarPerfilRequest.class;
    }
}
