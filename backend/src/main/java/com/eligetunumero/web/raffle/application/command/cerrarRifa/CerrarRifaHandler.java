package com.eligetunumero.web.raffle.application.command.cerrarRifa;

import com.eligetunumero.web.common.enums.RaffleStatus;
import com.eligetunumero.web.common.exception.exceptions.EntityNotFound;
import com.eligetunumero.web.common.mediator.RequestHandler;
import com.eligetunumero.web.raffle.domain.exception.RaffleNotOwnedByUser;
import com.eligetunumero.web.raffle.domain.port.RaffleRepository;
import com.eligetunumero.web.raffle.infrastructure.database.entity.RaffleEntity;
import com.eligetunumero.web.user.domain.service.UserService;
import com.eligetunumero.web.user.infrastructure.database.entity.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CerrarRifaHandler implements RequestHandler<CerrarRifaRequest,Void> {

    private final UserService userService;
    private final RaffleRepository raffleRepository;

    @Override
    public Void handle(CerrarRifaRequest request) {

        UserEntity userEntity = userService.findUserByToken(request.getToken());

        RaffleEntity raffleEntity = raffleRepository.findById(request.getIdRifa())
                .orElseThrow(() -> new EntityNotFound("Raffle", request.getIdRifa()));

        if (!raffleEntity.getOwner().getId().equals(userEntity.getId())) {
            throw new RaffleNotOwnedByUser(raffleEntity.getId(), userEntity.getId());
        }

        if (raffleEntity.getEstado() != RaffleStatus.ACTIVA) { return null; }
        raffleEntity.setEstado(RaffleStatus.CERRADA);

        raffleRepository.save(raffleEntity);

        return null;
    }

    @Override
    public Class<CerrarRifaRequest> getRequestType() {
        return CerrarRifaRequest.class;
    }
}
