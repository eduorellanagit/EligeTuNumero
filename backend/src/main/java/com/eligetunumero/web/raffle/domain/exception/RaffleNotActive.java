package com.eligetunumero.web.raffle.domain.exception;

public class RaffleNotActive extends RuntimeException {

    public RaffleNotActive(Long id) {
        super("El sorteo con id: " + id + " no está activo");
    }
}
