package com.eligetunumero.web.requests.application.query.getRequestsByStatus;

import com.eligetunumero.web.requests.domain.entity.Requests;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.List;
import java.util.Map;

@Data
@AllArgsConstructor
public class GetRequestsByStatusResponse {

    private List<Requests> requestsDtos;
    private Map<Long, String> emailsByUserId;

}
