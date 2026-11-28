package com.eligetunumero.web.reservation.application.query;

import com.eligetunumero.web.common.mediator.RequestHandler;
import com.eligetunumero.web.reservation.domain.entity.Reservation;
import com.eligetunumero.web.reservation.domain.port.ReservationRepository;
import com.eligetunumero.web.reservation.infrastructure.database.entity.ReservationEntity;
import com.eligetunumero.web.reservation.infrastructure.database.mapper.ReservationEntityMapper;
import com.eligetunumero.web.user.domain.service.UserService;
import com.eligetunumero.web.user.infrastructure.database.entity.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class GetValidarByEstadoHandler implements RequestHandler<GetValidarByEstadoRequest, GetValidarByEstadoResponse> {

    private final ReservationRepository reservationRepository;
    private final UserService userService;
    private final ReservationEntityMapper reservationEntityMapper;

    @Transactional(readOnly = true)
    @Override
    public GetValidarByEstadoResponse handle(GetValidarByEstadoRequest request) {

        UserEntity userEntity = userService.findUserByToken(request.getToken());

        List<ReservationEntity> reservationEntityList = reservationRepository
                .findByRaffle_OwnerAndEstado(userEntity, request.getStatus());

        List<Reservation> reservationList = reservationEntityList
                .stream()
                .map(reservationEntityMapper::mapToReservation)
                .toList();

        return new GetValidarByEstadoResponse(reservationList);
    }

    @Override
    public Class<GetValidarByEstadoRequest> getRequestType() {
        return GetValidarByEstadoRequest.class;
    }
}
