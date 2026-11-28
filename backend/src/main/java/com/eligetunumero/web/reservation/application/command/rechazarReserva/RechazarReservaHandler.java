package com.eligetunumero.web.reservation.application.command.rechazarReserva;

import com.eligetunumero.web.common.enums.NumberStatus;
import com.eligetunumero.web.common.enums.ReservationStatus;
import com.eligetunumero.web.common.exception.exceptions.EntityNotFound;
import com.eligetunumero.web.common.mediator.RequestHandler;
import com.eligetunumero.web.raffle.domain.exception.RaffleNotOwnedByUser;
import com.eligetunumero.web.raffle.domain.port.RaffleNumberRepository;
import com.eligetunumero.web.raffle.domain.service.RaffleExpirationService;
import com.eligetunumero.web.raffle.infrastructure.database.entity.RaffleEntity;
import com.eligetunumero.web.raffle.infrastructure.database.entity.RaffleNumberEntity;
import com.eligetunumero.web.reservation.domain.exception.ReservationNotPending;
import com.eligetunumero.web.reservation.domain.port.ReservationRepository;
import com.eligetunumero.web.reservation.infrastructure.database.entity.ReservationEntity;
import com.eligetunumero.web.user.domain.service.UserService;
import com.eligetunumero.web.user.infrastructure.database.entity.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RechazarReservaHandler implements RequestHandler<RechazarReservaRequest, Void> {

    private final UserService userService;
    private final ReservationRepository reservationRepository;
    private final RaffleNumberRepository raffleNumberRepository;
    private final RaffleExpirationService raffleExpirationService;

    @Transactional
    @Override
    public Void handle(RechazarReservaRequest request) {

        UserEntity userEntity = userService.findUserByToken(request.getToken());

        ReservationEntity reservationEntity = reservationRepository.findById(request.getIdReserva())
                .orElseThrow(() -> new EntityNotFound("Reservation", request.getIdReserva()));

        RaffleEntity raffleEntity = reservationEntity.getRaffle();
        raffleExpirationService.actualizarSiExpiro(raffleEntity);

        if (!reservationEntity.getRaffle().getOwner().getId().equals(userEntity.getId())) {
            throw new RaffleNotOwnedByUser(raffleEntity.getId(), userEntity.getId());
        }

        if (reservationEntity.getEstado() != ReservationStatus.PENDIENTE) {
            throw new ReservationNotPending(reservationEntity.getId());
        }

        reservationEntity.setEstado(ReservationStatus.RECHAZADA);
        reservationEntity.setRevisadoEn(Instant.now());

        List<RaffleNumberEntity> raffleNumberEntityList = reservationEntity.getNumeros();

        List<RaffleNumberEntity> numbersDisponible = new ArrayList<>();

        for (RaffleNumberEntity raffleNumberEntity : raffleNumberEntityList) {
            raffleNumberEntity.setEstado(NumberStatus.DISPONIBLE);
            raffleNumberEntity.setReservation(null);
            numbersDisponible.add(raffleNumberEntity);
        }

        raffleNumberRepository.saveAll(numbersDisponible);
        reservationRepository.save(reservationEntity);

        return null;
    }

    @Override
    public Class<RechazarReservaRequest> getRequestType() {
        return RechazarReservaRequest.class;
    }
}
