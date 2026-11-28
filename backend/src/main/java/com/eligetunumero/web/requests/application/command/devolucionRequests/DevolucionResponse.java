package com.eligetunumero.web.requests.application.command.devolucionRequests;

import com.eligetunumero.web.requests.infrastructure.api.dto.DevolucionResponseDto;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DevolucionResponse {
    private DevolucionResponseDto devolucion;
}
