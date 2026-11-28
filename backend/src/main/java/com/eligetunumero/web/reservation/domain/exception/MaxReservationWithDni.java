package com.eligetunumero.web.reservation.domain.exception;

public class MaxReservationWithDni extends RuntimeException {

    public MaxReservationWithDni(String dni) {
        super("Ya alcanzaste el maximo permitido con este DNI: " + dni);
    }

}
