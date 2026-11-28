package com.eligetunumero.web.requests.infrastructure.api;

import com.eligetunumero.web.common.enums.RequestsStatus;
import com.eligetunumero.web.common.mediator.Mediator;
import com.eligetunumero.web.requests.application.command.createRequests.CreateRequestsRequest;
import com.eligetunumero.web.requests.application.command.createRequests.CreateRequestsResponse;
import com.eligetunumero.web.requests.application.command.devolucionRequests.DevolucionRequest;
import com.eligetunumero.web.requests.application.command.devolucionRequests.DevolucionResponse;
import com.eligetunumero.web.requests.application.command.updateRequests.UpdateRequestsRequest;
import com.eligetunumero.web.requests.application.query.getAllRequests.GetAllRequestsRequest;
import com.eligetunumero.web.requests.application.query.getAllRequests.GetAllRequestsResponse;
import com.eligetunumero.web.requests.application.query.getRequestsByStatus.GetRequestsByStatusRequest;
import com.eligetunumero.web.requests.application.query.getRequestsByStatus.GetRequestsByStatusResponse;
import com.eligetunumero.web.requests.infrastructure.api.dto.CreateRequestsDto;
import com.eligetunumero.web.requests.infrastructure.api.dto.CreateResponseDto;
import com.eligetunumero.web.requests.infrastructure.api.dto.DevolucionResponseDto;
import com.eligetunumero.web.requests.infrastructure.api.dto.RequestsDto;
import com.eligetunumero.web.requests.infrastructure.api.mapper.RequestsMapper;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/requests")
@RequiredArgsConstructor
@Slf4j
public class RequestsController implements RequestsApi {

    private final Mediator mediator;
    private final RequestsMapper requestsMapper;

    @PostMapping("/request")
    public ResponseEntity<CreateResponseDto> createRequests (
            @RequestHeader("authorization") String authorization,
            @RequestBody @Valid CreateRequestsDto createRequestsDto
    ){

        log.info("Creating requests for user");

        CreateRequestsRequest requestsRequest = requestsMapper.mapToCreateRequestsRequest(authorization, createRequestsDto);
        CreateRequestsResponse response = mediator.dispatch(requestsRequest);
        CreateResponseDto responseDto = requestsMapper.mapToCreateResponseDto(response);

        log.info("Created requests for user");

        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

    @GetMapping("/request/{status}")
    public ResponseEntity<List<RequestsDto>> getRequestsByStatus (
            @RequestHeader("authorization") String authorization,
            @PathVariable("status") RequestsStatus status
    ){

        log.info("Get requests for all user");

        GetRequestsByStatusResponse response = mediator.dispatch(new GetRequestsByStatusRequest(authorization, status));
        List<RequestsDto> requestsDtoList = requestsMapper.mapToRequestsDtoListStatus(response);

        log.info("Requests by status for all user");

        return ResponseEntity.ok(requestsDtoList);
    }

    @GetMapping("/all")
    public ResponseEntity<List<RequestsDto>> getAllRequests (
            @RequestHeader("authorization") String authorization
    ){

        log.info("Obteniendo todas las solicitudes");

        GetAllRequestsResponse response = mediator.dispatch(new GetAllRequestsRequest(authorization));
        List<RequestsDto> requestsDtoList = requestsMapper.mapToRequestsDtoList(response);

        log.info("Obtuvo todas las solicitudes");

        return ResponseEntity.ok(requestsDtoList);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Void> updateStatusRequest (
            @RequestHeader("authorization") String authorization,
            @PathVariable("id") Long id
    ){

        log.info("Actualizando request con el id: {}", id);

        mediator.dispatch(new UpdateRequestsRequest(authorization, id));

        log.info("Actualizado request con el id: {}", id);

        return ResponseEntity.ok().build();
    }

    @PostMapping("/devolucion")
    public ResponseEntity<DevolucionResponseDto> solicitarDevolucion (
            @RequestHeader("authorization") String authorization
    ){

        log.info("Solicitando devolucion de los ultimos 10 dias");

        DevolucionResponse response = mediator.dispatch(new DevolucionRequest(authorization));
        DevolucionResponseDto responseDto = requestsMapper.mapToDevolucionResponseDto(response);

        log.info("Solicitado devolucion de los ultimos 10 dias");

        return ResponseEntity.status(HttpStatus.CREATED).body(responseDto);
    }

}
