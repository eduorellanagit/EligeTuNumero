package com.eligetunumero.web.raffle.domain.exception;

public class RaffleNumbersNotFound extends RuntimeException {

    public RaffleNumbersNotFound(Long raffleId) {
        super("Algunos de los números no existen en el sorteo con id: " + raffleId);
    }
}
