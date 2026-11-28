package com.eligetunumero.web.reservation.domain.exception;

import java.util.UUID;

public class ReservationNotPending extends RuntimeException {

    public ReservationNotPending(UUID id) {
        super("La reserva con id " + id + " no está pendiente");
    }
}
