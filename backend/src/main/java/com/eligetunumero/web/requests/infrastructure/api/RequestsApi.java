package com.eligetunumero.web.requests.infrastructure.api;

import com.eligetunumero.web.common.enums.RequestsStatus;
import com.eligetunumero.web.requests.infrastructure.api.dto.CreateRequestsDto;
import com.eligetunumero.web.requests.infrastructure.api.dto.CreateResponseDto;
import com.eligetunumero.web.requests.infrastructure.api.dto.DevolucionResponseDto;
import com.eligetunumero.web.requests.infrastructure.api.dto.RequestsDto;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface RequestsApi {

    ResponseEntity<CreateResponseDto> createRequests (String authorization, CreateRequestsDto createRequestsDto);
    ResponseEntity<List<RequestsDto>> getRequestsByStatus (String authorization, RequestsStatus status);
    ResponseEntity<List<RequestsDto>> getAllRequests (String authorization);
    ResponseEntity<Void> updateStatusRequest (String authorization, Long id);

    ResponseEntity<DevolucionResponseDto> solicitarDevolucion (String authorization);

}
