package com.eligetunumero.web.requests.application.query.getRequestsByStatus;

import com.eligetunumero.web.common.enums.RequestsStatus;
import com.eligetunumero.web.common.mediator.Request;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetRequestsByStatusRequest implements Request<GetRequestsByStatusResponse> {
    private String token;
    private RequestsStatus status;
}
