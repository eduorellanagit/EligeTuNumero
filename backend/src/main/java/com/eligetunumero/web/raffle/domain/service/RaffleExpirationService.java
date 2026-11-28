package com.eligetunumero.web.raffle.domain.service;

import com.eligetunumero.web.common.enums.RaffleStatus;
import com.eligetunumero.web.raffle.infrastructure.database.entity.RaffleEntity;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class RaffleExpirationService {

    public boolean actualizarSiExpiro (RaffleEntity raffle) {
        if (raffle.getEstado() == RaffleStatus.ACTIVA && Instant.now().isAfter(raffle.getExpiraEn())) {
            raffle.setEstado(RaffleStatus.EXPIRADA);
            return true;
        }
        return false;
    }
}
