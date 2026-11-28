package com.eligetunumero.web.reservation.domain.port;

import com.eligetunumero.web.common.enums.ReservationStatus;
import com.eligetunumero.web.raffle.infrastructure.database.entity.RaffleEntity;
import com.eligetunumero.web.reservation.infrastructure.database.entity.ReservationEntity;
import com.eligetunumero.web.user.infrastructure.database.entity.UserEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ReservationRepository extends JpaRepository<ReservationEntity, UUID> {

    List<ReservationEntity> findByRaffle_OwnerAndEstado(UserEntity owner, ReservationStatus estado);
    long countByRaffle(RaffleEntity raffle);

    long countByRaffle_IdAndCompradorDniAndEstado(Long rifaId, String dni, ReservationStatus estado);

}
