package com.eligetunumero.web.reservation.infrastructure.api;

import com.eligetunumero.web.common.enums.ReservationStatus;
import com.eligetunumero.web.common.mediator.Mediator;
import com.eligetunumero.web.reservation.application.command.aceptarReserva.AceptarReservaRequest;
import com.eligetunumero.web.reservation.application.command.crearReserva.CrearReservaRequest;
import com.eligetunumero.web.reservation.application.command.rechazarReserva.RechazarReservaRequest;
import com.eligetunumero.web.reservation.application.query.GetValidarByEstadoRequest;
import com.eligetunumero.web.reservation.application.query.GetValidarByEstadoResponse;
import com.eligetunumero.web.reservation.infrastructure.api.dto.CrearReservaDto;
import com.eligetunumero.web.reservation.infrastructure.api.dto.ReservaResponseDto;
import com.eligetunumero.web.reservation.infrastructure.api.mapper.ReservationMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Slf4j
public class ReservaController implements ReservaApi {

    private final Mediator mediator;
    private final ReservationMapper reservationMapper;


    @PostMapping(value = "/rifas/{rifaId}/reservar", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Void> reservar(
            @PathVariable("rifaId") Long idRifa,
            @RequestPart("datos") @Valid CrearReservaDto body,
            @RequestPart("comprobante") MultipartFile comprobante
            ) {

        log.info("Reservando con rifa id: {}", idRifa);

        CrearReservaRequest reservaRequest = reservationMapper.mapToCrearReserva(idRifa, body, comprobante);
        mediator.dispatch(reservaRequest);

        log.info("Reservado con rifa id: {}", idRifa);

        return ResponseEntity.status(HttpStatus.CREATED).build();
    }


    @GetMapping("/reservas")
    public ResponseEntity<List<ReservaResponseDto>> reservaList(
            @RequestHeader("Authorization") String authorization,
            @RequestParam ReservationStatus estado
    ) {

        log.info("Obteniendo lista de reservas por estado: {}", estado);

        GetValidarByEstadoRequest request = reservationMapper.mapToGetValidarByEstado(authorization, estado);
        GetValidarByEstadoResponse response = mediator.dispatch(request);
        List<ReservaResponseDto> responseDtoList = reservationMapper.mapToReservaResponseDto(response);

        log.info("Obtenido lista de reservas por estado: {}", responseDtoList);

        return ResponseEntity.ok(responseDtoList);
    }


    @PostMapping("/reservas/{id}/aceptar")
    public ResponseEntity<Void> aceptarReserva (
            @RequestHeader("Authorization") String authorization,
            @PathVariable("id") UUID idReserva) {

        log.info("Aceptando reservacion con id: {}", idReserva);

        AceptarReservaRequest request = reservationMapper.mapToAceptarReserva(authorization, idReserva);
        mediator.dispatch(request);

        log.info("Aceptado reservacion con id: {}", idReserva);

        return ResponseEntity.ok().build();
    }


    @PostMapping("/reservas/{id}/rechazar")
    public ResponseEntity<Void> rechazarReserva (
            @RequestHeader("Authorization") String authorization,
            @PathVariable("id") UUID idReserva) {

        log.info("Rechazando reservacion con id: {}", idReserva);

        RechazarReservaRequest request = reservationMapper.mapToRechazarReserva(authorization, idReserva);
        mediator.dispatch(request);

        log.info("Rechazado reservacion con id: {}", idReserva);

        return ResponseEntity.ok().build();
    }

}
