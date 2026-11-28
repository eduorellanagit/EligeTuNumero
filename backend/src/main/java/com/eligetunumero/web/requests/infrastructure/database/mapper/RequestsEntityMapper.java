package com.eligetunumero.web.requests.infrastructure.database.mapper;

import com.eligetunumero.web.requests.domain.entity.Requests;
import com.eligetunumero.web.requests.infrastructure.database.entity.RequestsEntity;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING, unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface RequestsEntityMapper {

    RequestsEntity mapToRequestsEntity (Requests requests);
    Requests mapToRequests (RequestsEntity requestEntity);

}
