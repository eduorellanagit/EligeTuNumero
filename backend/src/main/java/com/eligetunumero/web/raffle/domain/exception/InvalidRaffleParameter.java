package com.eligetunumero.web.raffle.domain.exception;

public class InvalidRaffleParameter extends RuntimeException {

    public InvalidRaffleParameter(int tipo, String valor) {
        super("El parametro " + tipo + " debe de ser: " + valor);
    }

}
