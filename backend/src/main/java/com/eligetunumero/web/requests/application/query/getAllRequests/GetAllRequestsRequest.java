package com.eligetunumero.web.requests.application.query.getAllRequests;

import com.eligetunumero.web.common.mediator.Request;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetAllRequestsRequest implements Request<GetAllRequestsResponse> {
    private String token;
}
