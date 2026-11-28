package com.eligetunumero.web.raffle.domain.exception;

public class RaffleNotOwnedByUser extends RuntimeException {

    public RaffleNotOwnedByUser(Long raffleId, Long userId) {
        super("El sorteo con id: " + raffleId + " no pertenece al usuario con id: " + userId);
    }
}
