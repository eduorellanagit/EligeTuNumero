package com.eligetunumero.web.reservation.infrastructure.api;

import com.eligetunumero.web.common.enums.ReservationStatus;
import com.eligetunumero.web.reservation.infrastructure.api.dto.CrearReservaDto;
import com.eligetunumero.web.reservation.infrastructure.api.dto.ReservaResponseDto;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

public interface ReservaApi {

    ResponseEntity<Void> reservar (Long idRifa, CrearReservaDto body, MultipartFile comprobante);

    // --- Este es el unico que deberia devolver algo

    ResponseEntity<List<ReservaResponseDto>> reservaList (String token, ReservationStatus status);

    // --- Al volver a pedir las solicitud se actualiza lo demas

    ResponseEntity<Void> aceptarReserva (String token, UUID idReserva);
    ResponseEntity<Void> rechazarReserva (String token, UUID idReserva);

}
