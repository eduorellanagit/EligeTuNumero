package com.eligetunumero.web.requests.domain.exception;

public class RequestAlreadyResolved extends RuntimeException {

    public RequestAlreadyResolved(Long id) {
        super("La solicitud con id " + id + " ya está resuelta");
    }
}
