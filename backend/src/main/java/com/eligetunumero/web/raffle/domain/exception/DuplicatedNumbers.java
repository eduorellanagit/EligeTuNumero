package com.eligetunumero.web.raffle.domain.exception;

public class DuplicatedNumbers extends RuntimeException {

    public DuplicatedNumbers() {
        super("La solicitud tiene números repetidos");
    }
}
