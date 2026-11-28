package com.eligetunumero.web.requests.infrastructure.api.dto;

import com.eligetunumero.web.common.enums.RequestsStatus;

import java.time.Instant;

public record CreateResponseDto (

        Long id,
        String codigo,
        RequestsStatus status,
        Instant creadoEn

) {}
