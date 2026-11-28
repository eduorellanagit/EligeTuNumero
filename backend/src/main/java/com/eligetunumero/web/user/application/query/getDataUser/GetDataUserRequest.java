package com.eligetunumero.web.user.application.query.getDataUser;

import com.eligetunumero.web.common.mediator.Request;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class GetDataUserRequest implements Request<GetDataUserResponse> {
    private String token;
}
