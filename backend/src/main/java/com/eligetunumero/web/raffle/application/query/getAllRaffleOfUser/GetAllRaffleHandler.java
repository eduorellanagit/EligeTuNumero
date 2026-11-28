package com.eligetunumero.web.raffle.application.query.getAllRaffleOfUser;

import com.eligetunumero.web.common.mediator.RequestHandler;
import com.eligetunumero.web.raffle.domain.entity.Raffle;
import com.eligetunumero.web.raffle.domain.port.RaffleRepository;
import com.eligetunumero.web.raffle.domain.service.RaffleExpirationService;
import com.eligetunumero.web.raffle.infrastructure.database.entity.RaffleEntity;
import com.eligetunumero.web.raffle.infrastructure.database.mapper.RaffleEntityMapper;
import com.eligetunumero.web.user.domain.service.UserService;
import com.eligetunumero.web.user.infrastructure.database.entity.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GetAllRaffleHandler implements RequestHandler<GetAllRaffleRequest, GetAllRaffleResponse> {

    private final UserService userService;
    private final RaffleRepository raffleRepository;
    private final RaffleEntityMapper raffleEntityMapper;
    private final RaffleExpirationService raffleExpirationService;

    @Override
    public GetAllRaffleResponse handle(GetAllRaffleRequest request) {

        UserEntity userEntity = userService.findUserByToken(request.getToken());

        List<RaffleEntity> raffleEntities = raffleRepository.findByOwnerOrderByCreadoEnDesc(userEntity);

        for (RaffleEntity raffleEntity : raffleEntities) {
            if (raffleExpirationService.actualizarSiExpiro(raffleEntity)) {
                raffleRepository.save(raffleEntity);
            }
        }

        List<Raffle> raffleList = raffleEntities
                .stream()
                .map(raffleEntityMapper::mapToRaffle)
                .toList();

        return new GetAllRaffleResponse(raffleList);
    }

    @Override
    public Class<GetAllRaffleRequest> getRequestType() {
        return GetAllRaffleRequest.class;
    }
}
