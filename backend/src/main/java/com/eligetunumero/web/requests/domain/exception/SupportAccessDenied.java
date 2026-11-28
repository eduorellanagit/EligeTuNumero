package com.eligetunumero.web.requests.domain.exception;

public class SupportAccessDenied extends RuntimeException {

    public SupportAccessDenied() {
        super("Sólo la cuenta de soporte puede acceder a este recurso");
    }
}
