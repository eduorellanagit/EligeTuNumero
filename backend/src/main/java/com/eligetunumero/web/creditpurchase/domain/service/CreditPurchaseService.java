package com.eligetunumero.web.creditpurchase.domain.service;

import com.eligetunumero.web.common.enums.CreditPlan;
import com.eligetunumero.web.common.enums.CreditPurchaseStatus;
import com.eligetunumero.web.creditpurchase.domain.exception.CreditPurchaseAlreadyProcessed;
import com.eligetunumero.web.creditpurchase.infrastructure.database.entity.CreditPurchaseEntity;
import com.eligetunumero.web.user.domain.service.UserService;
import com.eligetunumero.web.user.infrastructure.database.entity.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
@RequiredArgsConstructor
public class CreditPurchaseService {

    private final UserService userService;

    public CreditPurchaseEntity crearCreditPurchaseEntity (UserEntity usuarioEntity, CreditPlan plan, String referenciaPago) {

        CreditPurchaseEntity creditPurchaseEntity = new CreditPurchaseEntity();

        creditPurchaseEntity.setUsuario(usuarioEntity);
        creditPurchaseEntity.setPlan(plan);
        creditPurchaseEntity.setMonto(plan.getPrecio());
        creditPurchaseEntity.setReferenciaPago(referenciaPago);

        return creditPurchaseEntity;
    }


    public void aprobarPago (CreditPurchaseEntity compra) {

        if (compra.getEstado() != CreditPurchaseStatus.PENDIENTE) {
            throw new CreditPurchaseAlreadyProcessed(compra.getId());
        }

        userService.acreditarPlan(compra.getUsuario(), compra.getPlan().getRifasIncluidas());
        compra.setEstado(CreditPurchaseStatus.APROBADA);
        compra.setConfirmadoEn(Instant.now());

    }


    public void rechazarPago (CreditPurchaseEntity compra) {

        if (compra.getEstado() != CreditPurchaseStatus.PENDIENTE) {
            throw new CreditPurchaseAlreadyProcessed(compra.getId());
        }

        compra.setEstado(CreditPurchaseStatus.RECHAZADA);
        compra.setConfirmadoEn(Instant.now());

    }

}
