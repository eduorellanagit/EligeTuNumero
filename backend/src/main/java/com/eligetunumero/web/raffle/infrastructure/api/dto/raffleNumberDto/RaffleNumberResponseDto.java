package com.eligetunumero.web.raffle.infrastructure.api.dto.raffleNumberDto;

import com.eligetunumero.web.common.enums.NumberStatus;

import java.util.UUID;

public record RaffleNumberResponseDto(

        UUID id,
        int numero,
        NumberStatus estado

) {}
