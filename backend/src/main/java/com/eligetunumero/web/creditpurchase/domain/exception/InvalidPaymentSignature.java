package com.eligetunumero.web.creditpurchase.domain.exception;

public class InvalidPaymentSignature extends RuntimeException {

    public InvalidPaymentSignature() {
        super("La firma de pago no es válida");
    }
}
