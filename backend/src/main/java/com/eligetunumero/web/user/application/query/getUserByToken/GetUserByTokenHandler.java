package com.eligetunumero.web.user.application.query.getUserByToken;

import com.eligetunumero.web.common.mediator.RequestHandler;
import com.eligetunumero.web.user.domain.service.UserService;
import com.eligetunumero.web.user.infrastructure.database.entity.UserEntity;
import com.eligetunumero.web.user.infrastructure.database.mapper.UserEntityMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class GetUserByTokenHandler implements RequestHandler<GetUserByTokenRequest, GetUserByTokenResponse> {

    private final UserEntityMapper userEntityMapper;
    private final UserService userService;

    @Override
    public GetUserByTokenResponse handle(GetUserByTokenRequest request) {

        UserEntity userEntity = userService.findUserByToken(request.getToken());
        return new GetUserByTokenResponse(userEntityMapper.mapToUser(userEntity));

    }

    @Override
    public Class<GetUserByTokenRequest> getRequestType() {
        return GetUserByTokenRequest.class;
    }
}
