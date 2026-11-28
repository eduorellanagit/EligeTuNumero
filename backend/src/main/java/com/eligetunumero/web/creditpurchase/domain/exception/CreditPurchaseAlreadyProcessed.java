package com.eligetunumero.web.creditpurchase.domain.exception;

import java.util.UUID;

public class CreditPurchaseAlreadyProcessed extends RuntimeException {

    public CreditPurchaseAlreadyProcessed(UUID id) {
        super("La compra de crédito con id: " + id + " ya fue procesada");
    }
}
