package com.eligetunumero.web.creditpurchase.domain.exception;

public class InvalidCreditPlan extends RuntimeException {

    public InvalidCreditPlan(String planId) {
        super("El plan de crédito no es válido: " + planId);
    }
}
