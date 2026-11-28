package com.eligetunumero.web.user.domain.exception;

public class InsufficientCredits extends RuntimeException {

    public InsufficientCredits(Long id) {
        super("El usuario con id " + id + " no tiene suficientes créditos");
    }
}
