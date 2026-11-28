package com.eligetunumero.web.requests.infrastructure.api.dto;

import com.eligetunumero.web.common.enums.RequestsStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record DevolucionResponseDto (

        String codigo,
        int creditosDevueltos,
        BigDecimal montoReintegro,
        RequestsStatus estado,
        Instant creadoEn

) {}
