package com.eligetunumero.web.reservation.domain.entity;

import com.eligetunumero.web.common.enums.ReservationStatus;
import com.eligetunumero.web.raffle.domain.entity.Raffle;
import com.eligetunumero.web.raffle.domain.entity.RaffleNumber;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * La solicitud de compra de uno o más números ("boleto"): datos del
 * comprador (que nunca crea cuenta), comprobante subido y el resultado de
 * la validación manual del organizador. Es la fila que aparece en las 3
 * bandejas de "Validar pagos" (pendientes / aceptados / rechazados).
 */

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Reservation {

    private UUID id;
    private Raffle raffle;

    @Builder.Default
    private List<RaffleNumber> numeros = new ArrayList<>();

    @Builder.Default
    private List<Integer> numerosSolicitados = new ArrayList<>();

    private String compradorNombre;
    private String compradorApellido;
    private String compradorDni;
    private String compradorWhatsapp;
    private String compradorDireccion;
    private String comprobanteUrl;
    private BigDecimal monto;

    @Builder.Default
    private ReservationStatus estado = ReservationStatus.PENDIENTE;
    private Instant creadoEn;

    private Instant revisadoEn;

}
