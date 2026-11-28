package com.eligetunumero.web.user.application.query.getDataUser;

import com.eligetunumero.web.common.mediator.RequestHandler;
import com.eligetunumero.web.creditpurchase.domain.port.CreditPurchaseRepository;
import com.eligetunumero.web.creditpurchase.infrastructure.database.entity.CreditPurchaseEntity;
import com.eligetunumero.web.raffle.domain.port.RaffleRepository;
import com.eligetunumero.web.raffle.infrastructure.database.entity.RaffleEntity;
import com.eligetunumero.web.requests.domain.entity.Requests;
import com.eligetunumero.web.requests.domain.repository.RequestsRepository;
import com.eligetunumero.web.requests.infrastructure.database.mapper.RequestsEntityMapper;
import com.eligetunumero.web.reservation.domain.port.ReservationRepository;
import com.eligetunumero.web.user.domain.service.UserService;
import com.eligetunumero.web.user.infrastructure.api.dto.DataUserDto;
import com.eligetunumero.web.user.infrastructure.api.dto.DataUserDto.*;
import com.eligetunumero.web.user.infrastructure.database.entity.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class GetDataUserHandler implements RequestHandler<GetDataUserRequest, GetDataUserResponse> {

    private final UserService userService;
    private final RaffleRepository raffleRepository;
    private final CreditPurchaseRepository creditPurchaseRepository;
    private final ReservationRepository reservationRepository;
    private final RequestsRepository requestsRepository;
    private final RequestsEntityMapper requestsEntityMapper;

    @Override
    public GetDataUserResponse handle(GetDataUserRequest request) {

        UserEntity userEntity = userService.findUserByToken(request.getToken());
        List<RaffleEntity> raffleEntityList = raffleRepository.findByOwnerOrderByCreadoEnDesc(userEntity);
        List<CreditPurchaseEntity> creditEntitiesList = creditPurchaseRepository.findAllByUsuarioOrderByCreadoEnDesc(userEntity);

        List<RaffleCreate> raffleCreateList = new ArrayList<>();
        List<CompraCredito> compraCreditoList = new ArrayList<>();
        List<Solicitud> solicitudList = new ArrayList<>();

        for (RaffleEntity raffleEntity : raffleEntityList) {

            RaffleCreate raffleCreate = new RaffleCreate(
                    raffleEntity.getId(),
                    raffleEntity.getTitulo(),
                    raffleEntity.getEstado(),
                    raffleEntity.getCreadoEn(),
                    raffleEntity.getPrecioPorNumero(),
                    raffleEntity.getTotalNumeros(),
                    reservationRepository.countByRaffle(raffleEntity)
            );

            raffleCreateList.add(raffleCreate);
        }

        for (CreditPurchaseEntity creditPurchaseEntity : creditEntitiesList) {

            CompraCredito compraCredito = new CompraCredito(
                    creditPurchaseEntity.getId(),
                    creditPurchaseEntity.getPlan(),
                    creditPurchaseEntity.getMonto(),
                    creditPurchaseEntity.getEstado(),
                    creditPurchaseEntity.getCreadoEn(),
                    creditPurchaseEntity.getConfirmadoEn()
            );

            compraCreditoList.add(compraCredito);

        }

        requestsRepository.findAllByUserIdOrderByIdDesc(userEntity.getId()).forEach(requestsEntity -> {

            Requests requests = requestsEntityMapper.mapToRequests(requestsEntity);

            solicitudList.add(new Solicitud(
                    requests.getCodigo(),
                    requests.getRequestsType(),
                    requests.getRequestsStatus(),
                    requests.getDescription(),
                    requests.getCreadoEn(),
                    requests.getActualizadoEn()
            ));
        });

        DataUserDto dataUserDto = new DataUserDto(

                userEntity.getNombre(),
                userEntity.getDni(),
                userEntity.getWhatsapp(),
                userEntity.getEmail(),
                userEntity.getAuthProvider(),
                userEntity.getSlug(),
                userEntity.getAlias(),
                userEntity.getCbu(),
                userEntity.getTitularCuenta(),
                userEntity.getNombreBanco(),
                userEntity.getCreadoEn(),
                userEntity.getCreditos(),

                raffleCreateList,
                compraCreditoList,
                solicitudList

        );

        return new GetDataUserResponse(dataUserDto);
    }

    @Override
    public Class<GetDataUserRequest> getRequestType() {
        return GetDataUserRequest.class;
    }
}
