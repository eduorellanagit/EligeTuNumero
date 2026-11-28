package com.eligetunumero.web.requests.application.command.createRequests;

import com.eligetunumero.web.requests.domain.entity.Requests;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CreateRequestsResponse {
    private Requests requests;
}
