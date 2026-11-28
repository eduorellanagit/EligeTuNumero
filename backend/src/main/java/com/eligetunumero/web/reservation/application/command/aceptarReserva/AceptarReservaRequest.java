package com.eligetunumero.web.reservation.application.command.aceptarReserva;

import com.eligetunumero.web.common.mediator.Request;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class AceptarReservaRequest implements Request<Void> {
    private String token;
    private UUID idReserva;
}
