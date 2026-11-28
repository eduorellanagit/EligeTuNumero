package com.eligetunumero.web.raffle.infrastructure.api.dto.prizeDto;

import java.util.UUID;

public record PrizeResponseDto(

        UUID id,

        String titulo,
        String descripcion,
        String imagenUrl

) {}
