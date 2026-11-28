package com.eligetunumero.web.raffle.domain.exception;

public class RaffleNumberNotAvailable extends RuntimeException {

    public RaffleNumberNotAvailable(int numero) {
        super("El número " + numero + " no está disponible");
    }
}
