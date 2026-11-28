package com.eligetunumero.web.requests.infrastructure.api.mapper;

import com.eligetunumero.web.common.enums.RequestsStatus;
import com.eligetunumero.web.requests.application.command.createRequests.CreateRequestsRequest;
import com.eligetunumero.web.requests.application.command.createRequests.CreateRequestsResponse;
import com.eligetunumero.web.requests.application.command.devolucionRequests.DevolucionResponse;
import com.eligetunumero.web.requests.application.query.getAllRequests.GetAllRequestsResponse;
import com.eligetunumero.web.requests.application.query.getRequestsByStatus.GetRequestsByStatusResponse;
import com.eligetunumero.web.requests.infrastructure.api.dto.CreateRequestsDto;
import com.eligetunumero.web.requests.infrastructure.api.dto.CreateResponseDto;
import com.eligetunumero.web.requests.infrastructure.api.dto.DevolucionResponseDto;
import com.eligetunumero.web.requests.infrastructure.api.dto.RequestsDto;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface RequestsMapper {

    default CreateResponseDto mapToCreateResponseDto (CreateRequestsResponse requestsResponse) {
        Long id = requestsResponse.getRequests().getId();
        String codigo = requestsResponse.getRequests().getCodigo();
        RequestsStatus status = requestsResponse.getRequests().getRequestsStatus();
        Instant creadoEn = requestsResponse.getRequests().getCreadoEn();
        return new  CreateResponseDto(id, codigo, status, creadoEn);
    }

    default List<RequestsDto> mapToRequestsDtoListStatus (GetRequestsByStatusResponse response) {
        return response.getRequestsDtos()
                .stream().map(requests -> new RequestsDto(
                        requests.getId(),
                        requests.getCodigo(),
                        requests.getUserId(),
                        response.getEmailsByUserId().get(requests.getUserId()),
                        requests.getRequestsType(),
                        requests.getRequestsStatus(),
                        requests.getDescription(),
                        requests.getCreadoEn(),
                        requests.getActualizadoEn()
                        )
                )
                .toList();
    }

    default List<RequestsDto> mapToRequestsDtoList (GetAllRequestsResponse response) {
        return response.getRequests()
                .stream()
                .map(requests -> new RequestsDto(requests.getId(), requests.getCodigo(),
                        requests.getUserId(), response.getEmailsByUserId().get(requests.getUserId()),
                        requests.getRequestsType(), requests.getRequestsStatus(),
                        requests.getDescription(), requests.getCreadoEn(), requests.getActualizadoEn()
                ))
                .toList();
    }

    default DevolucionResponseDto mapToDevolucionResponseDto (DevolucionResponse response) {
        String codigo = response.getDevolucion().codigo();
        int creditosDevueltos = response.getDevolucion().creditosDevueltos();
        BigDecimal montoReintegro = response.getDevolucion().montoReintegro();
        RequestsStatus estado = response.getDevolucion().estado();
        Instant creadoEn = response.getDevolucion().creadoEn();

        return new DevolucionResponseDto(codigo, creditosDevueltos, montoReintegro, estado, creadoEn);
    }

    CreateRequestsRequest mapToCreateRequestsRequest (String token, CreateRequestsDto createRequestsDto);
}
