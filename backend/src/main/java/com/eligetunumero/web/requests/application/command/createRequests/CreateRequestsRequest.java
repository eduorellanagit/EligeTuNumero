package com.eligetunumero.web.requests.application.command.createRequests;

import com.eligetunumero.web.common.enums.RequestsType;
import com.eligetunumero.web.common.mediator.Request;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
public class CreateRequestsRequest implements Request<CreateRequestsResponse> {

    private String token;
    private RequestsType requestsType;
    private String description;

}
