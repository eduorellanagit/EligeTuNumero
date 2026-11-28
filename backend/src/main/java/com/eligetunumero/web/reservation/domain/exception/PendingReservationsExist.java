package com.eligetunumero.web.reservation.domain.exception;

public class PendingReservationsExist extends RuntimeException {

    public PendingReservationsExist(Long userId, int count) {
        super("El usuario con id " + userId + " todavía tiene " + count + " reservas pendientes para revisar");
    }

}
