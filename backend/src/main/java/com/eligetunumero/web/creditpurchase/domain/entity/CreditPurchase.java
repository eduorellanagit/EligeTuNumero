package com.eligetunumero.web.creditpurchase.domain.entity;

import com.eligetunumero.web.common.enums.CreditPlan;
import com.eligetunumero.web.common.enums.CreditPurchaseStatus;
import com.eligetunumero.web.user.domain.entity.User;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditPurchase {

    private UUID id;
    private User usuario;
    private CreditPlan plan;
    private BigDecimal monto;
    @Builder.Default
    private CreditPurchaseStatus estado = CreditPurchaseStatus.PENDIENTE;

    private String referenciaPago;
    private Instant creadoEn;
    private Instant confirmadoEn;

}
