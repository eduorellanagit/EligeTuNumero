package com.eligetunumero.web.requests.application.command.devolucionRequests;

import com.eligetunumero.web.common.mediator.Request;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class DevolucionRequest implements Request<DevolucionResponse> {
    private String token;
}
