package com.eligetunumero.web.requests.application.query.getRequestsByStatus;

import com.eligetunumero.web.common.mediator.RequestHandler;
import com.eligetunumero.web.requests.domain.entity.Requests;
import com.eligetunumero.web.requests.domain.exception.SupportAccessDenied;
import com.eligetunumero.web.requests.domain.repository.RequestsRepository;
import com.eligetunumero.web.requests.infrastructure.database.entity.RequestsEntity;
import com.eligetunumero.web.requests.infrastructure.database.mapper.RequestsEntityMapper;
import com.eligetunumero.web.user.domain.port.UserRepository;
import com.eligetunumero.web.user.domain.service.UserService;
import com.eligetunumero.web.user.infrastructure.database.entity.UserEntity;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class GetRequestsByStatusHandler implements RequestHandler<GetRequestsByStatusRequest, GetRequestsByStatusResponse> {

    private final UserService userService;
    private final UserRepository userRepository;
    private final RequestsRepository requestsRepository;
    private final RequestsEntityMapper requestsEntityMapper;

    @Override
    public GetRequestsByStatusResponse handle(GetRequestsByStatusRequest request) {

        UserEntity userEntity = userService.findUserByToken(request.getToken());

        if (userService.noEsSoporte(userEntity)) {
            throw new SupportAccessDenied();
        }

        List<RequestsEntity> requestsEntityList = requestsRepository.findAllByOrderByIdDesc();

        List<Requests> requestsList = requestsEntityList.stream()
                .filter(r -> r.getRequestsStatus().equals(request.getStatus()))
                .map(requestsEntityMapper::mapToRequests)
                .toList();

        Set<Long> userIds = requestsList.stream().map(Requests::getUserId).collect(Collectors.toSet());
        Map<Long, String> emailsByUserId = new HashMap<>();

        userRepository.findAllById(userIds)
                .forEach(user -> emailsByUserId.put(user.getId(), user.getEmail()));

        return new GetRequestsByStatusResponse(requestsList, emailsByUserId);
    }

    @Override
    public Class<GetRequestsByStatusRequest> getRequestType() {
        return GetRequestsByStatusRequest.class;
    }
}
