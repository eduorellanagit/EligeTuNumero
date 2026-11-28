package com.eligetunumero.web.user.application.command.desactivar;

import com.eligetunumero.web.common.enums.RaffleStatus;
import com.eligetunumero.web.common.enums.ReservationStatus;
import com.eligetunumero.web.common.enums.UserStatus;
import com.eligetunumero.web.common.mediator.RequestHandler;
import com.eligetunumero.web.raffle.domain.port.RaffleRepository;
import com.eligetunumero.web.raffle.infrastructure.database.entity.RaffleEntity;
import com.eligetunumero.web.reservation.domain.exception.PendingReservationsExist;
import com.eligetunumero.web.reservation.domain.port.ReservationRepository;
import com.eligetunumero.web.reservation.infrastructure.database.entity.ReservationEntity;
import com.eligetunumero.web.user.domain.exception.UserAlreadyDeactivated;
import com.eligetunumero.web.user.domain.port.UserRepository;
import com.eligetunumero.web.user.domain.service.UserService;
import com.eligetunumero.web.user.infrastructure.database.entity.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DesactivarHandler implements RequestHandler<DesactivarRequest, Void> {

    private final UserService userService;
    private final UserRepository userRepository;
    private final RaffleRepository raffleRepository;
    private final ReservationRepository reservationRepository;

    @Transactional
    @Override
    public Void handle(DesactivarRequest request) {

        UserEntity userEntity = userService.findUserByToken(request.getToken());

        if (!userEntity.getEstado().equals(UserStatus.ACTIVO)) {
            throw new UserAlreadyDeactivated(userEntity.getId(), userEntity.getEstado());
        }

        List<ReservationEntity> reservationEntityList = reservationRepository
                .findByRaffle_OwnerAndEstado(userEntity, ReservationStatus.PENDIENTE);

        if (!reservationEntityList.isEmpty()) {
            throw new PendingReservationsExist(userEntity.getId(), reservationEntityList.size());
        }

        List<RaffleEntity> raffleEntityList = raffleRepository
                .findByOwnerOrderByCreadoEnDesc(userEntity)
                .stream()
                .filter(r -> r.getEstado().equals(RaffleStatus.ACTIVA))
                .toList();

        for (RaffleEntity raffleEntity : raffleEntityList) {
            raffleEntity.setEstado(RaffleStatus.CERRADA);
        }

        userEntity.setEstado(UserStatus.DESACTIVADO);
        userRepository.save(userEntity);

        return null;
    }

    @Override
    public Class<DesactivarRequest> getRequestType() {
        return DesactivarRequest.class;
    }
}
