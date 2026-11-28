package com.eligetunumero.web.user.application.query.getUserByToken;

import com.eligetunumero.web.common.mediator.Request;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetUserByTokenRequest implements Request<GetUserByTokenResponse> {
    private String token;
}
