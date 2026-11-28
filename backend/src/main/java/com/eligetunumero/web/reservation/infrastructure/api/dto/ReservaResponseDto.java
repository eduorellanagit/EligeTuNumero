package com.eligetunumero.web.reservation.infrastructure.api.dto;

import com.eligetunumero.web.common.enums.ReservationStatus;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record ReservaResponseDto(

        UUID id,
        Long rifaId,
        String rifaTitulo,

        List<Integer> numeros,

        String compradorNombre,
        String compradorApellido,
        String compradorDni,
        String compradorWhatsapp,
        String compradorDireccion,
        String comprobanteUrl,
        BigDecimal monto,

        ReservationStatus estado,

        Instant creadoEn

) {}
