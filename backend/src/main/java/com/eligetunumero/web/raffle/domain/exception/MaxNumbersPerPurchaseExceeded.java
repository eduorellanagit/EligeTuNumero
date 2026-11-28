package com.eligetunumero.web.raffle.domain.exception;

public class MaxNumbersPerPurchaseExceeded extends RuntimeException {

    public MaxNumbersPerPurchaseExceeded(int max) {
        super("La compra supera el máximo de números: " + max);
    }
}
