package com.eligetunumero.web.reservation.application.query;

import com.eligetunumero.web.reservation.domain.entity.Reservation;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;

@Data
@AllArgsConstructor
public class GetValidarByEstadoResponse {
    private List<Reservation> reservaList;
}
