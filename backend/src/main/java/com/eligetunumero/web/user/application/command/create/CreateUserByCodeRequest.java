package com.eligetunumero.web.user.application.command.create;

import com.eligetunumero.web.common.mediator.Request;
import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class CreateUserByCodeRequest implements Request<CreateUserByCodeResponse> {
    private String code;
}
