package com.eligetunumero.web.requests.application.command.updateRequests;

import com.eligetunumero.web.common.mediator.Request;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UpdateRequestsRequest implements Request<Void> {

    private String token;
    private Long id;

}
