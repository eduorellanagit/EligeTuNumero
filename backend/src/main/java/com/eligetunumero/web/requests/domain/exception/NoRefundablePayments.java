package com.eligetunumero.web.requests.domain.exception;

public class NoRefundablePayments extends RuntimeException {

    public NoRefundablePayments() {
        super("No hay pagos aprobados en los últimos 10 días");
    }
}
