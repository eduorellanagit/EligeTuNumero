package com.eligetunumero.web.reservation.infrastructure.api.mapper;

import com.eligetunumero.web.common.enums.ReservationStatus;
import com.eligetunumero.web.reservation.application.command.aceptarReserva.AceptarReservaRequest;
import com.eligetunumero.web.reservation.application.command.crearReserva.CrearReservaRequest;
import com.eligetunumero.web.reservation.application.command.rechazarReserva.RechazarReservaRequest;
import com.eligetunumero.web.reservation.application.query.GetValidarByEstadoRequest;
import com.eligetunumero.web.reservation.application.query.GetValidarByEstadoResponse;
import com.eligetunumero.web.reservation.domain.entity.Reservation;
import com.eligetunumero.web.reservation.infrastructure.api.dto.CrearReservaDto;
import com.eligetunumero.web.reservation.infrastructure.api.dto.ReservaResponseDto;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.UUID;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ReservationMapper {

    CrearReservaRequest mapToCrearReserva (Long idRifa, CrearReservaDto crearReservaDto, MultipartFile comprobante);

//    @Mapping(source = "token", target = "tokenCrudo") // Puse en ambos token y quite el tokenCrudo
    GetValidarByEstadoRequest mapToGetValidarByEstado (String token, ReservationStatus status);

    default List<ReservaResponseDto> mapToReservaResponseDto (GetValidarByEstadoResponse getValidarByEstadoResponse) {
        return getValidarByEstadoResponse.getReservaList()
                .stream()
                .map(this::toReservaResponseDto)
                .toList();
    }

    // CAMBIO (nuevo): una reserva del dominio -> su DTO. rifaId y rifaTitulo salen de la rifa; los números se aplanan a enteros.
    @Mapping(target = "rifaId", source = "raffle.id")
    @Mapping(target = "rifaTitulo", source = "raffle.titulo")
    @Mapping(target = "numeros", source = "numerosSolicitados")
    ReservaResponseDto toReservaResponseDto (Reservation reservation);

    // CAMBIO: igual que arriba, token -> tokenCrudo. // Lo mismo que arriba

//    @Mapping(source = "token", target = "tokenCrudo")
    AceptarReservaRequest mapToAceptarReserva (String token, UUID idReserva);

//    @Mapping(source = "token", target = "tokenCrudo")
    RechazarReservaRequest mapToRechazarReserva (String token, UUID idReserva);

}
