package com.eligetunumero.web.user.infrastructure.api.dto;

import com.eligetunumero.web.common.enums.AuthProvider;
import com.eligetunumero.web.common.enums.CreditPlan;
import com.eligetunumero.web.common.enums.CreditPurchaseStatus;
import com.eligetunumero.web.common.enums.RaffleStatus;
import com.eligetunumero.web.common.enums.RequestsStatus;
import com.eligetunumero.web.common.enums.RequestsType;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record DataUserDto(

        String nombre,
        String dni,
        String whatsapp,
        String email,
        AuthProvider provider,
        String slug,
        String alias,
        String cbu,
        String titularCuenta,
        String nombreBanco,
        Instant creadoEn,
        Integer creditosDisponibles,

        List<RaffleCreate> listRaffle,
        List<CompraCredito> listCompraCredito,
        List<Solicitud> listSolicitud
) {
    public record RaffleCreate (
            Long rifaId,
            String titulo,
            RaffleStatus raffleStatus,
            Instant creadoEn,
            BigDecimal precioNumero,
            int totalNumeros,
            long reservasRecibidas

    ) {}

    public record CompraCredito (

            UUID id,
            CreditPlan creditPlan,
            BigDecimal monto,
            CreditPurchaseStatus planStatus,
            Instant creadoEn,
            Instant confirmadoEn

    ) {}

    public record Solicitud (

            String codigo,
            RequestsType tipo,
            RequestsStatus estado,
            String descripcion,
            Instant creadoEn,
            Instant actualizadoEn

    ) {}
}
