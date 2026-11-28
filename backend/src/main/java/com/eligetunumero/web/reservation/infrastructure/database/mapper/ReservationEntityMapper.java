package com.eligetunumero.web.reservation.infrastructure.database.mapper;

import com.eligetunumero.web.reservation.domain.entity.Reservation;
import com.eligetunumero.web.reservation.infrastructure.database.entity.ReservationEntity;
import com.eligetunumero.web.raffle.infrastructure.database.mapper.RaffleEntityMapper;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = MappingConstants.ComponentModel.SPRING,
        unmappedTargetPolicy = ReportingPolicy.ERROR,
        uses = RaffleEntityMapper.class
)
public interface ReservationEntityMapper {

    ReservationEntity mapToReservationEntity(Reservation reservation);
    Reservation mapToReservation(ReservationEntity reservationEntity);

}
