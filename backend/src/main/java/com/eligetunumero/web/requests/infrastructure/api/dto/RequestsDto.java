package com.eligetunumero.web.requests.infrastructure.api.dto;

import com.eligetunumero.web.common.enums.RequestsStatus;
import com.eligetunumero.web.common.enums.RequestsType;

import java.time.Instant;

public record RequestsDto(

        Long id,
        String codigo,

        Long userId,
        String email,

        RequestsType requestsType,
        RequestsStatus requestsStatus,

        String description,
        Instant creadoEn,
        Instant actualizadoEn

) {}
