package com.eligetunumero.web.requests.application.command.createRequests;

import com.eligetunumero.web.common.enums.RequestsStatus;
import com.eligetunumero.web.common.enums.RequestsType;
import com.eligetunumero.web.common.mediator.RequestHandler;
import com.eligetunumero.web.requests.domain.entity.Requests;
import com.eligetunumero.web.requests.domain.exception.InvalidRequestType;
import com.eligetunumero.web.requests.domain.repository.RequestsRepository;
import com.eligetunumero.web.requests.infrastructure.database.entity.RequestsEntity;
import com.eligetunumero.web.requests.infrastructure.database.mapper.RequestsEntityMapper;
import com.eligetunumero.web.user.domain.service.UserService;
import com.eligetunumero.web.user.infrastructure.database.entity.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class CreateRequestsHandler implements RequestHandler<CreateRequestsRequest, CreateRequestsResponse> {

    private final UserService userService;
    private final RequestsRepository requestsRepository;
    private final RequestsEntityMapper requestsEntityMapper;

    @Override
    public CreateRequestsResponse handle(CreateRequestsRequest request) {

        if (request.getRequestsType() == RequestsType.DEVOLUCION) {
            throw new InvalidRequestType(request.getRequestsType());
        }

        UserEntity userEntity = userService.findUserByToken(request.getToken());

        RequestsEntity requestsEntity = new RequestsEntity();
        requestsEntity.setUserId(userEntity.getId());
        requestsEntity.setRequestsType(request.getRequestsType());
        requestsEntity.setDescription(request.getDescription());
        requestsEntity.setRequestsStatus(RequestsStatus.RECIBIDA);
        requestsEntity.setCreadoEn(Instant.now());

        requestsRepository.save(requestsEntity);

        Requests requests = requestsEntityMapper.mapToRequests(requestsEntity);

        return new CreateRequestsResponse(requests);
    }

    @Override
    public Class<CreateRequestsRequest> getRequestType() {
        return CreateRequestsRequest.class;
    }
}
