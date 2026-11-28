package com.eligetunumero.web.raffle.application.query.getByOwnerSlugAndSlug;

import com.eligetunumero.web.common.mediator.RequestHandler;
import com.eligetunumero.web.common.enums.UserStatus;
import com.eligetunumero.web.common.exception.exceptions.EntityNotFound;
import com.eligetunumero.web.raffle.domain.entity.Raffle;
import com.eligetunumero.web.raffle.domain.port.RaffleRepository;
import com.eligetunumero.web.raffle.domain.service.RaffleExpirationService;
import com.eligetunumero.web.raffle.infrastructure.api.dto.raffleDto.RifaPublicaDto;
import com.eligetunumero.web.raffle.infrastructure.api.dto.raffleDto.RifaPublicaDto.*;
import com.eligetunumero.web.raffle.infrastructure.api.mapper.RaffleMapper;
import com.eligetunumero.web.raffle.infrastructure.database.entity.RaffleEntity;
import com.eligetunumero.web.raffle.infrastructure.database.mapper.RaffleEntityMapper;
import com.eligetunumero.web.user.domain.entity.User;
import com.eligetunumero.web.user.domain.port.UserRepository;
import com.eligetunumero.web.user.infrastructure.database.mapper.UserEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetByOwnerSlugEtcHandler implements RequestHandler<GetByOwnerSlugEtcRequest, GetByOwnerSlugEtcResponse> {

    private final RaffleRepository raffleRepository;
    private final UserRepository userRepository;
    private final UserEntityMapper userEntityMapper;
    private final RaffleEntityMapper raffleEntityMapper;
    private final RaffleMapper raffleMapper;
    private final RaffleExpirationService raffleExpirationService;

    @Override
    public GetByOwnerSlugEtcResponse handle(GetByOwnerSlugEtcRequest request) {

        RaffleEntity raffleEntity = raffleRepository
                .findByOwner_SlugAndId(request.getOwnerSlug(), request.getRifaId())
                .orElseThrow(() -> new EntityNotFound("Raffle", request.getOwnerSlug() + "/" + request.getRifaId()));

        if (raffleExpirationService.actualizarSiExpiro(raffleEntity)) {
            raffleRepository.save(raffleEntity);
        }

        Raffle raffle = raffleEntityMapper.mapToRaffle(raffleEntity);

        User user = userRepository.findBySlug(request.getOwnerSlug())
                .map(userEntityMapper::mapToUser)
                .filter(owner -> owner.getEstado() == UserStatus.ACTIVO)
                .orElseThrow(() -> new EntityNotFound("User", request.getOwnerSlug()));

        OrganizadorPublicoResponse organizadorPublicoResponse = new OrganizadorPublicoResponse(

                user.getId(),
                user.getNombre(),
                user.getDni(),
                user.getWhatsapp()

        );

        DatosBancariosResponse datosBancariosResponse = new DatosBancariosResponse(

                user.getNombreBanco(),
                user.getTitularCuenta(),
                user.getCbu(),
                user.getAlias()

        );

        RifaPublicaDto ripaPublicaDto = new RifaPublicaDto(

                raffle.getId(),
                raffle.getTitulo(),
                raffle.getDescripcion(),
                raffle.getReglas(),

                organizadorPublicoResponse,
                datosBancariosResponse,

                raffle.getTotalNumeros(),
                raffle.getPrecioPorNumero(),
                raffle.getMaximoPorCompra(),
                raffle.diasRestantes(),

                raffle.getEstado(),

                raffleMapper.mapToListPrizeResponseDto(raffle.getPremios()),
                raffleMapper.mapToListRaffleNumberDto(raffle.getNumeros())

        );

        return new GetByOwnerSlugEtcResponse(ripaPublicaDto);
    }

    @Override
    public Class<GetByOwnerSlugEtcRequest> getRequestType() {
        return GetByOwnerSlugEtcRequest.class;
    }
}
