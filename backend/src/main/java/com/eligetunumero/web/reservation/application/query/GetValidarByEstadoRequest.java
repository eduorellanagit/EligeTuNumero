package com.eligetunumero.web.reservation.application.query;

import com.eligetunumero.web.common.enums.ReservationStatus;
import com.eligetunumero.web.common.mediator.Request;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetValidarByEstadoRequest implements Request<GetValidarByEstadoResponse> {
    private String token;
    private ReservationStatus status;
}
