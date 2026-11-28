package com.eligetunumero.web.reservation.domain.exception;

public class ReceiptRequired extends RuntimeException {

    public ReceiptRequired() {
        super("Se requiere recibo");
    }
}
