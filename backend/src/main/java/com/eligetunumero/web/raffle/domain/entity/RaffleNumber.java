package com.eligetunumero.web.raffle.domain.entity;

import com.eligetunumero.web.common.enums.NumberStatus;
import com.eligetunumero.web.reservation.domain.entity.Reservation;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RaffleNumber {

    private UUID id;
    @Setter
    private Raffle raffle;
    @Setter
    private int numero;
    @Builder.Default
    private NumberStatus estado = NumberStatus.DISPONIBLE;
    @Setter
    private Reservation reservation;

}
