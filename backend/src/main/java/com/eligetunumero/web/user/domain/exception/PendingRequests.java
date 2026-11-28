package com.eligetunumero.web.user.domain.exception;

public class PendingRequests extends RuntimeException {

    public PendingRequests() {
        super("Todavia hay solicitudes pendientes");
    }

}
