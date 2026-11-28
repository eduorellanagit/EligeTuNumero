package com.eligetunumero.web.requests.application.command.updateRequests;

import com.eligetunumero.web.common.enums.RequestsStatus;
import com.eligetunumero.web.common.exception.exceptions.EntityNotFound;
import com.eligetunumero.web.common.mediator.RequestHandler;
import com.eligetunumero.web.requests.domain.exception.RequestAlreadyResolved;
import com.eligetunumero.web.requests.domain.exception.SupportAccessDenied;
import com.eligetunumero.web.requests.domain.repository.RequestsRepository;
import com.eligetunumero.web.requests.infrastructure.database.entity.RequestsEntity;
import com.eligetunumero.web.user.domain.service.UserService;
import com.eligetunumero.web.user.infrastructure.database.entity.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class UpdateRequestsHandler implements RequestHandler<UpdateRequestsRequest, Void> {

    private final UserService userService;
    private final RequestsRepository requestsRepository;

    @Transactional
    @Override
    public Void handle(UpdateRequestsRequest request) {

        UserEntity userEntity = userService.findUserByToken(request.getToken());

        if (userService.noEsSoporte(userEntity)) {
            throw new SupportAccessDenied();
        }

        RequestsEntity requestsEntity = requestsRepository.findById(request.getId())
                .orElseThrow(() -> new EntityNotFound("Request", request.getId()));

        if (requestsEntity.getRequestsStatus() != RequestsStatus.RECIBIDA) {
            throw new RequestAlreadyResolved(requestsEntity.getId());
        }

        requestsEntity.setRequestsStatus(RequestsStatus.RESUELTA);
        requestsEntity.setActualizadoEn(Instant.now());

        return null;
    }

    @Override
    public Class<UpdateRequestsRequest> getRequestType() {
        return UpdateRequestsRequest.class;
    }
}
