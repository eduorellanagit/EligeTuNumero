package com.eligetunumero.web.creditpurchase.infrastructure.api.dto;

import com.eligetunumero.web.common.enums.CreditPlan;
import com.eligetunumero.web.common.enums.CreditPurchaseStatus;

import java.math.BigDecimal;
import java.util.UUID;

public record CompraCreditosResponseDto (

        UUID id,
        CreditPlan plan,
        BigDecimal monto,
        CreditPurchaseStatus estado,
        String checkoutUrl

) {}
