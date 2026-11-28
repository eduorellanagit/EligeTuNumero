package com.eligetunumero.web.common.enums;

import lombok.Getter;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Getter
public enum CreditPlan {

    BASICO(3, new BigDecimal("4.99")),
    ESTANDAR(10, new BigDecimal("9.99")),
    PRO(20, new BigDecimal("14.99"));

    private final int rifasIncluidas;
    private final BigDecimal precio;

    CreditPlan (int rifasIncluidas, BigDecimal precio) {
        this.rifasIncluidas = rifasIncluidas;
        this.precio = precio;
    }

    public BigDecimal precioPorRifa() {
        return precio.divide(BigDecimal.valueOf(rifasIncluidas), 2, RoundingMode.HALF_UP);
    }
}
