package com.eligetunumero.web.raffle.infrastructure.api.dto.raffleDto;

import com.eligetunumero.web.common.enums.RaffleStatus;

public record RifaResumenDto (

        Long id,

        String titulo,
        RaffleStatus estado,
        int totalNumeros,
        int numerosVendidos,
        long diasRestantes

) {}
