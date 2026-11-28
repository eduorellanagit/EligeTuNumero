package com.eligetunumero.web.requests.application.query.getAllRequests;

import com.eligetunumero.web.requests.domain.entity.Requests;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
public class GetAllRequestsResponse {

    private List<Requests> requests;
    private Map<Long, String> emailsByUserId;

}
