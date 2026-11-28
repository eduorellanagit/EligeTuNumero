package com.eligetunumero.web.raffle.application.command.subirImagenPremio;

import com.eligetunumero.web.common.mediator.RequestHandler;
import com.eligetunumero.web.common.services.SubirImagenUseCase;
import com.eligetunumero.web.user.domain.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class SubirImagenPremioHandler implements RequestHandler<SubirImagenPremioRequest, SubirImagenPremioResponse> {

    private final UserService userService;
    private final SubirImagenUseCase subirImagenUseCase;

    @Override
    public SubirImagenPremioResponse handle(SubirImagenPremioRequest request) {

        userService.findUserByToken(request.getToken());

        String url = subirImagenUseCase.subirImagen(request.getArchivo());

        return new SubirImagenPremioResponse(url);
    }

    @Override
    public Class<SubirImagenPremioRequest> getRequestType() {
        return SubirImagenPremioRequest.class;
    }
}
