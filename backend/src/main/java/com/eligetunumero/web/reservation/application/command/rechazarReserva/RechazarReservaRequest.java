package com.eligetunumero.web.reservation.application.command.rechazarReserva;

import com.eligetunumero.web.common.mediator.Request;
import lombok.Data;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@Data
@RequiredArgsConstructor
public class RechazarReservaRequest implements Request<Void> {
    private String token;
    private UUID idReserva;
}
